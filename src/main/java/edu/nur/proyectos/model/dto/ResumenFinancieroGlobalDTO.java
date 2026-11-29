package edu.nur.proyectos.model.dto;

import java.math.BigDecimal;

/**
 * DTO inmutable con los indicadores financieros globales del módulo de contabilidad.
 */
public record ResumenFinancieroGlobalDTO(
        BigDecimal totalRecaudado,
        BigDecimal saldoPorCobrar,
        BigDecimal totalEgresos,
        BigDecimal balanceNeto,
        int obligacionesPendientes
) {
}
