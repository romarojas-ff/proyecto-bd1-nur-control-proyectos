package edu.nur.proyectos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Proveedor de conexiones JDBC para MySQL basado en {@link DriverManager}.
 */
public final class MySqlConnectionProvider implements ConnectionProvider {

    private final DatabaseConfig config;

    public MySqlConnectionProvider(DatabaseConfig config) {
        this.config = Objects.requireNonNull(config, "La configuración de base de datos es obligatoria.");
    }

    @Override
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(config.getUrl(), config.getUser(), config.getPassword());
    }
}
