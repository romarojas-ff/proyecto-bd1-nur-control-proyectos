package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.config.ConnectionProvider;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.repository.TransactionManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Implementación JDBC de {@link TransactionManager} basada en {@link ThreadLocal}.
 * Permite compartir una única conexión transaccional entre múltiples repositorios dentro
 * del mismo hilo de ejecución, con propagación segura si ya existe una transacción activa.
 */
public class JdbcTransactionManager implements TransactionManager {

    private final ConnectionProvider connectionProvider;
    private final ThreadLocal<Connection> conexionTransaccional = new ThreadLocal<>();

    public JdbcTransactionManager(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(
                connectionProvider, "El proveedor de conexiones JDBC es obligatorio.");
    }

    @Override
    public <T> T ejecutarEnTransaccion(Supplier<T> accion) {
        Objects.requireNonNull(accion, "La acción transaccional no puede ser nula.");

        if (tieneTransaccionActiva()) {
            return accion.get();
        }

        Connection conexion = abrirConexionTransaccional();
        conexionTransaccional.set(conexion);
        Throwable falloPrincipal = null;

        try {
            T resultado = accion.get();
            conexion.commit();
            return resultado;
        } catch (SQLException ex) {
            falloPrincipal = new PersistenciaException(
                    "Error al confirmar la transacción JDBC: " + ex.getMessage(), ex);
            revertirTransaccion(conexion, falloPrincipal);
            throw (PersistenciaException) falloPrincipal;
        } catch (RuntimeException | Error ex) {
            falloPrincipal = ex;
            revertirTransaccion(conexion, ex);
            throw ex;
        } finally {
            conexionTransaccional.remove();
            cerrarConexionTransaccional(conexion, falloPrincipal);
        }
    }

    @Override
    public void ejecutarEnTransaccion(Runnable accion) {
        Objects.requireNonNull(accion, "La acción transaccional no puede ser nula.");
        ejecutarEnTransaccion(() -> {
            accion.run();
            return null;
        });
    }

    /**
     * Indica si el hilo actual cuenta con una transacción JDBC activa.
     */
    public boolean tieneTransaccionActiva() {
        return conexionTransaccional.get() != null;
    }

    /**
     * Retorna la conexión asociada a la transacción activa del hilo actual, o abre una
     * nueva conexión mediante el {@link ConnectionProvider} si no hay transacción en curso.
     * Quien invoque este método fuera de transacción es responsable de cerrar la conexión.
     */
    public Connection obtenerConexionActiva() throws SQLException {
        Connection activa = conexionTransaccional.get();
        if (activa != null) {
            return activa;
        }
        return connectionProvider.obtenerConexion();
    }

    private Connection abrirConexionTransaccional() {
        Connection conexion = null;
        try {
            conexion = connectionProvider.obtenerConexion();
            conexion.setAutoCommit(false);
            return conexion;
        } catch (SQLException ex) {
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException closeEx) {
                    ex.addSuppressed(closeEx);
                }
            }
            throw new PersistenciaException(
                    "No se pudo iniciar la transacción JDBC: " + ex.getMessage(), ex);
        }
    }

    private static void revertirTransaccion(Connection conexion, Throwable causaPrincipal) {
        try {
            if (!conexion.isClosed()) {
                conexion.rollback();
            }
        } catch (SQLException rollbackEx) {
            causaPrincipal.addSuppressed(rollbackEx);
        }
    }

    private static void cerrarConexionTransaccional(Connection conexion, Throwable falloPrincipal) {
        try {
            if (!conexion.isClosed()) {
                try {
                    conexion.setAutoCommit(true);
                } finally {
                    conexion.close();
                }
            }
        } catch (SQLException closeEx) {
            if (falloPrincipal != null) {
                falloPrincipal.addSuppressed(closeEx);
            } else {
                throw new PersistenciaException(
                        "Error al cerrar la conexión de la transacción JDBC: " + closeEx.getMessage(), closeEx);
            }
        }
    }
}
