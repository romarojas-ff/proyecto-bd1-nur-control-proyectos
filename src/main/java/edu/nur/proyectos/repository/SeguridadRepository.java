package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.model.UsuarioSistema;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para autenticación segura de usuarios
 * y bitácora de accesos y consultas del sistema.
 */
public interface SeguridadRepository {

    Optional<UsuarioSistema> autenticar(String username, String passwordPlano);

    void registrarLog(LogAccesoConsulta log);

    List<LogAccesoConsulta> listarLogsRecientes(int limite);
}
