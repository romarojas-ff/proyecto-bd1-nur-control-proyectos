package edu.nur.proyectos.exception;

/**
 * Excepción lanzada cuando una entidad solicitada no existe en el sistema.
 */
public class EntidadNoEncontradaException extends SistemaProyectosException {

    private static final long serialVersionUID = 1L;

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }

    public EntidadNoEncontradaException(String entidad, Object identificador) {
        super(entidad + " no encontrado(a) con identificador: " + identificador);
    }

    public EntidadNoEncontradaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
