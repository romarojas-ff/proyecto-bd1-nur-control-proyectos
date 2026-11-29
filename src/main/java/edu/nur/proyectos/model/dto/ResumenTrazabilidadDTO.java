package edu.nur.proyectos.model.dto;

import java.time.LocalDateTime;

/**
 * DTO inmutable para el reporte de trazabilidad y auditoría de eventos del sistema.
 */
public record ResumenTrazabilidadDTO(
        long idAuditoria,
        String codigoProyecto,
        String tituloProyecto,
        String estadoActual,
        String tipoEvento,
        String detalle,
        String usuarioBd,
        LocalDateTime fechaEvento
) {
}
