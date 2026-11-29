package edu.nur.proyectos.config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pool de conexiones JDBC sencillo y didáctico implementado en Java puro.
 * Reutiliza conexiones físicas mediante una cola bloqueante y un Proxy que
 * devuelve la conexión limpia al pool cuando los repositorios invocan {@code close()}.
 */
public final class SimpleConnectionPool implements ConnectionProvider, AutoCloseable {

    public static final int TAMANO_POR_DEFECTO = 10;
    private static final int TIMEOUT_VALIDACION_SEGUNDOS = 2;
    private static final long TIMEOUT_ESPERA_SEGUNDOS = 10L;

    private final ConnectionProvider fabricaConexiones;
    private final int tamanoMaximo;
    private final ArrayBlockingQueue<Connection> disponibles;
    private final AtomicInteger conexionesCreadas = new AtomicInteger(0);
    private volatile boolean cerrado = false;

    public SimpleConnectionPool(DatabaseConfig config) {
        this(new MySqlConnectionProvider(config), TAMANO_POR_DEFECTO);
    }

    public SimpleConnectionPool(DatabaseConfig config, int tamanoMaximo) {
        this(new MySqlConnectionProvider(config), tamanoMaximo);
    }

    public SimpleConnectionPool(ConnectionProvider fabricaConexiones) {
        this(fabricaConexiones, TAMANO_POR_DEFECTO);
    }

    public SimpleConnectionPool(ConnectionProvider fabricaConexiones, int tamanoMaximo) {
        this.fabricaConexiones = Objects.requireNonNull(
                fabricaConexiones, "La fábrica de conexiones JDBC es obligatoria.");
        if (tamanoMaximo <= 0) {
            throw new IllegalArgumentException("El tamaño máximo del pool debe ser mayor que cero.");
        }
        this.tamanoMaximo = tamanoMaximo;
        this.disponibles = new ArrayBlockingQueue<>(tamanoMaximo);
    }

    @Override
    public Connection obtenerConexion() throws SQLException {
        if (cerrado) {
            throw new SQLException("El pool de conexiones ya fue cerrado.");
        }

        while (!cerrado) {
            Connection fisica = disponibles.poll();
            if (fisica != null) {
                if (esConexionValida(fisica)) {
                    return envolverConexion(fisica);
                }
                descartarConexionFisica(fisica);
                continue;
            }

            if (intentarReservarCupo()) {
                return crearNuevaConexionEnvuelta();
            }

            fisica = esperarConexionDisponible();
            if (esConexionValida(fisica)) {
                return envolverConexion(fisica);
            }
            descartarConexionFisica(fisica);
        }

        throw new SQLException("El pool de conexiones se cerró mientras se obtenía una conexión.");
    }

    /**
     * Cierra todas las conexiones físicas actualmente disponibles en el pool
     * e impide entregar nuevas conexiones.
     */
    public void cerrarPool() {
        cerrado = true;
        Connection fisica;
        while ((fisica = disponibles.poll()) != null) {
            descartarConexionFisica(fisica);
        }
    }

    @Override
    public void close() {
        cerrarPool();
    }

    public int getTamanoMaximo() {
        return tamanoMaximo;
    }

    public int getConexionesDisponibles() {
        return disponibles.size();
    }

    private boolean intentarReservarCupo() {
        int actual = conexionesCreadas.get();
        return actual < tamanoMaximo && conexionesCreadas.compareAndSet(actual, actual + 1);
    }

    private Connection crearNuevaConexionEnvuelta() throws SQLException {
        try {
            Connection nueva = fabricaConexiones.obtenerConexion();
            return envolverConexion(nueva);
        } catch (SQLException | RuntimeException ex) {
            conexionesCreadas.decrementAndGet();
            throw ex;
        }
    }

    private Connection esperarConexionDisponible() throws SQLException {
        try {
            Connection fisica = disponibles.poll(TIMEOUT_ESPERA_SEGUNDOS, TimeUnit.SECONDS);
            if (fisica == null) {
                throw new SQLException("Tiempo de espera agotado: todas las conexiones del pool están ocupadas.");
            }
            return fisica;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SQLException("Hilo interrumpido al esperar una conexión del pool.", ex);
        }
    }

    private Connection envolverConexion(Connection fisica) {
        AtomicBoolean devuelta = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String nombre = method.getName();
                    if ("close".equals(nombre)) {
                        if (devuelta.compareAndSet(false, true)) {
                            devolverAlPool(fisica);
                        }
                        return null;
                    }
                    if ("isClosed".equals(nombre)) {
                        return devuelta.get() || fisica.isClosed();
                    }
                    if ("equals".equals(nombre) && args != null && args.length == 1) {
                        return proxy == args[0];
                    }
                    if ("hashCode".equals(nombre) && (args == null || args.length == 0)) {
                        return System.identityHashCode(proxy);
                    }
                    if ("toString".equals(nombre) && (args == null || args.length == 0)) {
                        return "PooledConnection[" + fisica + "]";
                    }
                    if (devuelta.get()) {
                        throw new SQLException("La conexión ya fue devuelta al pool.");
                    }
                    try {
                        return method.invoke(fisica, args);
                    } catch (InvocationTargetException ex) {
                        throw ex.getTargetException();
                    }
                }
        );
    }

    private void devolverAlPool(Connection fisica) {
        if (cerrado) {
            descartarConexionFisica(fisica);
            return;
        }
        try {
            if (fisica.isClosed()) {
                conexionesCreadas.decrementAndGet();
                return;
            }
            if (!fisica.getAutoCommit()) {
                fisica.setAutoCommit(true);
            }
            if (!disponibles.offer(fisica)) {
                descartarConexionFisica(fisica);
            }
        } catch (SQLException ex) {
            descartarConexionFisica(fisica);
        }
    }

    private void descartarConexionFisica(Connection fisica) {
        conexionesCreadas.updateAndGet(valor -> Math.max(0, valor - 1));
        try {
            if (!fisica.isClosed()) {
                fisica.close();
            }
        } catch (SQLException ignored) {
            // Al descartar una conexión inválida o durante el cierre del pool no se propaga el error.
        }
    }

    private static boolean esConexionValida(Connection conexion) {
        try {
            return !conexion.isClosed() && conexion.isValid(TIMEOUT_VALIDACION_SEGUNDOS);
        } catch (SQLException ex) {
            return false;
        }
    }
}
