package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.model.dto.ControlFechaEntregaDTO;
import edu.nur.proyectos.model.dto.ResumenCalificacionDTO;
import edu.nur.proyectos.model.dto.ResumenTrazabilidadDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Contrato de solo lectura para reportes gerenciales, indicadores y metadatos del motor de BD.
 */
public interface ReporteRepository {

    List<ResumenCalificacionDTO> obtenerReporteCalificaciones();

    List<CargaTutorDTO> obtenerReporteTutores();

    List<ControlFechaEntregaDTO> obtenerReporteFechasEntregas();

    List<ResumenTrazabilidadDTO> obtenerReporteTrazabilidad(int limite);

    String obtenerInfoSistemaBd();

    default Map<String, Integer> contarProyectosPorEstado() {
        return Map.of();
    }

    default Map<String, Integer> obtenerDistribucionNotasHistograma() {
        return Map.of();
    }

    default BigDecimal obtenerPromedioGeneralNotas() {
        return BigDecimal.ZERO;
    }
}
