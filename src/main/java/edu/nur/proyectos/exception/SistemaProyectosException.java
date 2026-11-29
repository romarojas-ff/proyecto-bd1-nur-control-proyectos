package edu.nur.proyectos.exception;

/**
 * Excepción base no verificada para todos los errores del dominio y la infraestructura
 * del Sistema de Control de Proyectos Académicos.
 */
public class SistemaProyectosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SistemaProyectosException(String mensaje) {
        super(mensaje);
    }

    public SistemaProyectosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
