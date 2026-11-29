package edu.nur.proyectos.model.dto;

import java.math.BigDecimal;

/**
 * DTO inmutable con el consolidado contable de ingresos, cartera y egresos por modalidad y gestión.
 */
public record ResumenContableModalidadDTO(
        String modalidad,
        String gestion,
        int totalProyectos,
        BigDecimal totalAranceles,
        BigDecimal totalRecaudado,
        BigDecimal saldoPorCobrar,
        BigDecimal totalEgresosJurados,
        BigDecimal balanceNeto
) {
}
