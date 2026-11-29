package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.model.dto.ControlFechaEntregaDTO;
import edu.nur.proyectos.repository.ReporteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte de control de fechas, puntualidad y documentación de entregas.
 */
public class ReporteFechasEntregas extends AbstractGeneradorReporte {

    private static final String TITULO = "Reporte de Control de Fechas y Entregas";
    private static final String DESCRIPCION =
            "Seguimiento de fechas programadas vs. reales, días de diferencia, puntualidad y cantidad de documentos adjuntos.";
    private static final String[] COLUMNAS = {
            "ID Entrega",
            "Código Proyecto",
            "Proyecto",
            "Fase",
            "Tipo Entrega",
            "Fecha Programada",
            "Fecha Real",
            "Días Dif.",
            "Estado",
            "Puntualidad",
            "Documentos"
    };

    private final ReporteRepository reporteRepository;

    public ReporteFechasEntregas(ReporteRepository reporteRepository) {
        this.reporteRepository = Objects.requireNonNull(
                reporteRepository, "El repositorio de reportes es obligatorio.");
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
        List<ControlFechaEntregaDTO> registros = reporteRepository.obtenerReporteFechasEntregas();
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (ControlFechaEntregaDTO dto : registros) {
            filas.add(new Object[]{
                    dto.idEntrega(),
                    dto.codigoProyecto(),
                    dto.tituloProyecto(),
                    dto.numeroFase(),
                    dto.tipoEntrega(),
                    dto.fechaProgramada(),
                    dto.fechaEntregaReal(),
                    dto.diasDiferencia(),
                    dto.estadoEntrega(),
                    dto.clasificacionPuntualidad(),
                    dto.cantidadDocumentos()
            });
        }
        return filas;
    }
}
