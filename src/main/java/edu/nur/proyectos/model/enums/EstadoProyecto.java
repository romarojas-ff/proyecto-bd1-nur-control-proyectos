package edu.nur.proyectos.model.enums;

/**
 * Estados del ciclo de vida de un proyecto académico.
 */
public enum EstadoProyecto {
    PROPUESTO,
    EN_DESARROLLO,
    EN_REVISION,
    DEFENSA_PROGRAMADA,
    APROBADO,
    REPROBADO,
    ANULADO;

    public boolean esTerminal() {
        return this == APROBADO || this == REPROBADO || this == ANULADO;
    }
}
