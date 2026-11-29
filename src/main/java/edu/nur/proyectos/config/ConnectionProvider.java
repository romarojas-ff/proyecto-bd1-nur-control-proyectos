package edu.nur.proyectos.config;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstracción para la obtención de conexiones JDBC (Principio de Inversión de Dependencias - DIP).
 */
@FunctionalInterface
public interface ConnectionProvider {

    Connection obtenerConexion() throws SQLException;
}
