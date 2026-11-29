package edu.nur.proyectos.service;

import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.repository.ContabilidadRepository;
import edu.nur.proyectos.repository.ReporteRepository;
import edu.nur.proyectos.service.reporte.GeneradorReporte;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Servicio coordinador del subsistema de reportes polimórficos (OCP + DIP),
 * diagnóstico del motor de base de datos y datos agregados para gráficos estadísticos.
 */
public class ReporteService {

    private final List<GeneradorReporte> generadores;
    private final ReporteRepository reporteRepository;
    private final ContabilidadRepository contabilidadRepository;

    public ReporteService(List<GeneradorReporte> generadores, ReporteRepository reporteRepository) {
        this(generadores, reporteRepository, null);
    }

    public ReporteService(List<GeneradorReporte> generadores,
                          ReporteRepository reporteRepository,
                          ContabilidadRepository contabilidadRepository) {
        Objects.requireNonNull(generadores, "La lista de generadores de reportes es obligatoria.");
        this.generadores = List.copyOf(generadores);
        this.reporteRepository = Objects.requireNonNull(
                reporteRepository, "El repositorio de reportes es obligatorio.");
        this.contabilidadRepository = contabilidadRepository;
    }

    public List<GeneradorReporte> listarGeneradores() {
        return generadores;
    }

    public String obtenerDiagnosticoSistemaBd() {
        return reporteRepository.obtenerInfoSistemaBd();
    }

    /**
     * Devuelve la cantidad de proyectos agrupados por estado (para gráfico de dona/torta).
     */
    public Map<String, Integer> obtenerProyectosPorEstado() {
        return reporteRepository.contarProyectosPorEstado();
    }

    /**
     * Devuelve la distribución de calificaciones finales en rangos ordenados para el histograma.
     */
    public Map<String, Integer> obtenerDistribucionNotasHistograma() {
        return reporteRepository.obtenerDistribucionNotasHistograma();
    }

    /**
     * Devuelve el promedio general de notas finales registradas en proyectos calificados.
     */
    public BigDecimal obtenerPromedioGeneralNotas() {
        return reporteRepository.obtenerPromedioGeneralNotas();
    }

    /**
     * Devuelve los docentes con mayor cantidad total de asignaciones (tutor + jurado).
     */
    public List<CargaTutorDTO> obtenerTopDocentesPorCarga(int limite) {
        if (limite <= 0) {
            return List.of();
        }
        List<CargaTutorDTO> todos = reporteRepository.obtenerReporteTutores();
        int hasta = Math.min(limite, todos.size());
        return List.copyOf(todos.subList(0, hasta));
    }

    /**
     * Consolida el resumen contable por modalidad (sumando gestiones) para el gráfico
     * de barras agrupadas Recaudado vs. Saldo por Cobrar.
     */
    public List<ResumenContableModalidadDTO> obtenerResumenContableAgrupadoPorModalidad() {
        if (contabilidadRepository == null) {
            return List.of();
        }
        List<ResumenContableModalidadDTO> filas = contabilidadRepository.obtenerResumenContablePorModalidad();
        Map<String, ResumenContableModalidadDTO> acumulado = new LinkedHashMap<>();
        for (ResumenContableModalidadDTO fila : filas) {
            acumulado.merge(fila.modalidad(), fila, (a, b) -> new ResumenContableModalidadDTO(
                    a.modalidad(),
                    "Todas",
                    a.totalProyectos() + b.totalProyectos(),
                    sumar(a.totalAranceles(), b.totalAranceles()),
                    sumar(a.totalRecaudado(), b.totalRecaudado()),
                    sumar(a.saldoPorCobrar(), b.saldoPorCobrar()),
                    sumar(a.totalEgresosJurados(), b.totalEgresosJurados()),
                    sumar(a.balanceNeto(), b.balanceNeto())
            ));
        }
        return new ArrayList<>(acumulado.values());
    }

    private static BigDecimal sumar(BigDecimal a, BigDecimal b) {
        BigDecimal v1 = a != null ? a : BigDecimal.ZERO;
        BigDecimal v2 = b != null ? b : BigDecimal.ZERO;
        return v1.add(v2);
    }
}
