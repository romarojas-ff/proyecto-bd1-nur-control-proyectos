package edu.nur.proyectos.model.dto;

import java.math.BigDecimal;

/**
 * DTO inmutable para el reporte de carga académica y desempeño de docentes tutores y jurados.
 */
public record CargaTutorDTO(
        int idDocente,
        String nombreDocente,
        String gradoAcademico,
        String especialidadPrincipal,
        int proyectosComoTutor,
        int proyectosComoJurado,
        int totalAsignaciones,
        BigDecimal promedioNotasTutorados,
        String nivelCarga
) {
}
