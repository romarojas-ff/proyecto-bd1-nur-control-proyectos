package edu.nur.proyectos.model.dto;

import java.math.BigDecimal;

/**
 * DTO inmutable para el reporte consolidado de calificaciones por proyecto académico.
 */
public record ResumenCalificacionDTO(
        int idProyecto,
        String codigoProyecto,
        String titulo,
        String carrera,
        String modalidad,
        String areaTematica,
        String estudiantes,
        int cantidadEvaluaciones,
        BigDecimal promedioEvaluaciones,
        BigDecimal notaMinima,
        BigDecimal notaMaxima,
        BigDecimal notaFinal,
        String estado,
        String resultadoAcademico
) {
}
