package edu.nur.proyectos.repository;

import java.util.function.Supplier;

/**
 * Abstracción para ejecutar unidades de trabajo atómicas sin acoplar la capa de negocio a JDBC.
 */
public interface TransactionManager {

    <T> T ejecutarEnTransaccion(Supplier<T> accion);

    void ejecutarEnTransaccion(Runnable accion);
}
