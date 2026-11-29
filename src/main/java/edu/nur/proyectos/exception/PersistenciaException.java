package edu.nur.proyectos.exception;

/**
 * Excepción lanzada ante fallos en la capa de acceso a datos o persistencia.
 */
public class PersistenciaException extends SistemaProyectosException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
