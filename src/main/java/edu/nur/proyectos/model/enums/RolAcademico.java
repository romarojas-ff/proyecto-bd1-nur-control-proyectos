package edu.nur.proyectos.model.enums;

import java.math.BigDecimal;

/**
 * Roles académicos que un docente puede desempeñar dentro de un proyecto.
 */
public enum RolAcademico {
    TUTOR(false, new BigDecimal("30.00")),
    CO_TUTOR(false, new BigDecimal("15.00")),
    PRESIDENTE_JURADO(true, new BigDecimal("25.00")),
    VOCAL_1(true, new BigDecimal("20.00")),
    VOCAL_2(true, new BigDecimal("20.00")),
    REVISOR(false, new BigDecimal("10.00"));

    private final boolean esJurado;
    private final BigDecimal pesoSugerido;

    RolAcademico(boolean esJurado, BigDecimal pesoSugerido) {
        this.esJurado = esJurado;
        this.pesoSugerido = pesoSugerido;
    }

    public boolean esJurado() {
        return esJurado;
    }

    public BigDecimal getPesoSugerido() {
        return pesoSugerido;
    }
}
