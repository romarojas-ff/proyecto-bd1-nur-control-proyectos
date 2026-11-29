package edu.nur.proyectos.model.dto;

import java.math.BigDecimal;

/**
 * DTO inmutable con el estado de cuenta y solvencia financiera de un proyecto académico.
 */
public record EstadoCuentaProyectoDTO(
        int idProyecto,
        String codigoProyecto,
        String tituloProyecto,
        String modalidad,
        BigDecimal arancelBase,
        String estudiantes,
        BigDecimal totalObligaciones,
        BigDecimal totalPagado,
        BigDecimal saldoPendiente,
        String estadoSolvencia
) {
}
