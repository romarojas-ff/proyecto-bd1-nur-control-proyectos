package edu.nur.proyectos.exception;

/**
 * Excepción lanzada cuando se incumple una invariante o regla de negocio del dominio.
 */
public class ReglaNegocioException extends SistemaProyectosException {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
