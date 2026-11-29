package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.dto.ResumenTrazabilidadDTO;
import edu.nur.proyectos.repository.ReporteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte de trazabilidad y auditoría de eventos del sistema.
 */
public class ReporteTrazabilidad extends AbstractGeneradorReporte {

    public static final int LIMITE_POR_DEFECTO = 50;

    private static final String TITULO = "Reporte de Trazabilidad y Auditoría";
    private static final String DESCRIPCION =
            "Historial reciente de eventos de auditoría registrados sobre los proyectos académicos.";
    private static final String[] COLUMNAS = {
            "ID Auditoría",
            "Código Proyecto",
            "Proyecto",
            "Estado Actual",
            "Tipo Evento",
            "Detalle",
            "Usuario BD",
            "Fecha Evento"
    };

    private final ReporteRepository reporteRepository;
    private final int limite;

    public ReporteTrazabilidad(ReporteRepository reporteRepository) {
        this(reporteRepository, LIMITE_POR_DEFECTO);
    }

    public ReporteTrazabilidad(ReporteRepository reporteRepository, int limite) {
        this.reporteRepository = Objects.requireNonNull(
                reporteRepository, "El repositorio de reportes es obligatorio.");
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros de trazabilidad debe ser mayor que cero.");
        }
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }

    @Override
    public String getTitulo() {
        return TITULO;
    }

    @Override
    public String getDescripcion() {
        return DESCRIPCION;
    }

    @Override
    public String[] getColumnas() {
        return COLUMNAS.clone();
    }

    @Override
    public List<Object[]> generarFilas() {
        List<ResumenTrazabilidadDTO> registros = reporteRepository.obtenerReporteTrazabilidad(limite);
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (ResumenTrazabilidadDTO dto : registros) {
            filas.add(new Object[]{
                    dto.idAuditoria(),
                    dto.codigoProyecto(),
                    dto.tituloProyecto(),
                    dto.estadoActual(),
                    dto.tipoEvento(),
                    dto.detalle(),
                    dto.usuarioBd(),
                    dto.fechaEvento()
            });
        }
        return filas;
    }
}
