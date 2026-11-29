package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.PersistenciaException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Clase base abstracta para repositorios JDBC que centraliza la gestión segura de
 * conexiones transaccionales/puntuales, conversión de tipos SQL y traducción de
 * {@link SQLException} a {@link PersistenciaException} (DRY + SRP).
 */
public abstract class BaseJdbcRepository {

    private final JdbcTransactionManager transactionManager;

    protected BaseJdbcRepository(JdbcTransactionManager transactionManager) {
        this.transactionManager = Objects.requireNonNull(
                transactionManager, "El gestor de transacciones JDBC es obligatorio.");
    }

    @FunctionalInterface
    protected interface SqlFunction<R> {
        R aplicar(Connection conexion) throws SQLException;
    }

    @FunctionalInterface
    protected interface SqlConsumer {
        void ejecutar(Connection conexion) throws SQLException;
    }

    protected final <R> R ejecutarConConexion(String contextoError, SqlFunction<R> operacion) {
        boolean enTransaccion = transactionManager.tieneTransaccionActiva();
        Connection conexion = null;
        Throwable falloPrincipal = null;

        try {
            conexion = transactionManager.obtenerConexionActiva();
            return operacion.aplicar(conexion);
        } catch (SQLException ex) {
            falloPrincipal = new PersistenciaException(contextoError + ": " + ex.getMessage(), ex);
            throw (PersistenciaException) falloPrincipal;
        } catch (RuntimeException | Error ex) {
            falloPrincipal = ex;
            throw ex;
        } finally {
            if (!enTransaccion && conexion != null) {
                cerrarConexionPuntual(conexion, contextoError, falloPrincipal);
            }
        }
    }

    protected final void ejecutarActualizacionConConexion(String contextoError, SqlConsumer operacion) {
        ejecutarConConexion(contextoError, conexion -> {
            operacion.ejecutar(conexion);
            return null;
        });
    }

    protected static int obtenerClaveGenerada(PreparedStatement ps, String nombreEntidad) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new PersistenciaException(
                "No se recibió la clave primaria autogenerada al persistir " + nombreEntidad + ".");
    }

    protected static LocalDate obtenerLocalDate(ResultSet rs, String columna) throws SQLException {
        Date fecha = rs.getDate(columna);
        return fecha != null ? fecha.toLocalDate() : null;
    }

    protected static LocalDateTime obtenerLocalDateTime(ResultSet rs, String columna) throws SQLException {
        Timestamp marcaTiempo = rs.getTimestamp(columna);
        return marcaTiempo != null ? marcaTiempo.toLocalDateTime() : null;
    }

    protected static Integer obtenerIntegerNullable(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    protected static void asignarDateNullable(PreparedStatement ps, int indice, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            ps.setNull(indice, Types.DATE);
        } else {
            ps.setDate(indice, Date.valueOf(fecha));
        }
    }

    protected static void asignarStringNullable(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, valor);
        }
    }

    protected static void asignarBigDecimalNullable(PreparedStatement ps, int indice, BigDecimal valor)
            throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.DECIMAL);
        } else {
            ps.setBigDecimal(indice, valor);
        }
    }

    private static void cerrarConexionPuntual(Connection conexion, String contextoError, Throwable falloPrincipal) {
        try {
            if (!conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException closeEx) {
            if (falloPrincipal != null) {
                falloPrincipal.addSuppressed(closeEx);
            } else {
                throw new PersistenciaException(
                        "Error al cerrar la conexión JDBC luego de " + contextoError + ": " + closeEx.getMessage(),
                        closeEx);
            }
        }
    }
}
