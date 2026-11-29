package edu.nur.proyectos.model.dto;

import java.time.LocalDate;

/**
 * DTO inmutable para el control de puntualidad, entregas y documentación asociada.
 */
public record ControlFechaEntregaDTO(
        int idEntrega,
        String codigoProyecto,
        String tituloProyecto,
        int numeroFase,
        String tipoEntrega,
        LocalDate fechaProgramada,
        LocalDate fechaEntregaReal,
        Integer diasDiferencia,
        String estadoEntrega,
        String clasificacionPuntualidad,
        int cantidadDocumentos
) {
}
