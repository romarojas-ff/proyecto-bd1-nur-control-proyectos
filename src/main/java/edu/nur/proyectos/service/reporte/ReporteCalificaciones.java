package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.model.dto.ResumenCalificacionDTO;
import edu.nur.proyectos.repository.ReporteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte consolidado de calificaciones y resultados por proyecto.
 */
public class ReporteCalificaciones extends AbstractGeneradorReporte {

    private static final String TITULO = "Reporte de Calificaciones por Proyecto";
    private static final String DESCRIPCION =
            "Resumen consolidado de evaluaciones, promedios, notas finales y resultado académico por proyecto.";
    private static final String[] COLUMNAS = {
            "Código",
            "Título",
            "Carrera",
            "Modalidad",
            "Área Temática",
            "Estudiantes",
            "Evaluaciones",
            "Promedio",
            "Nota Mín.",
            "Nota Máx.",
            "Nota Final",
            "Estado",
            "Resultado"
    };

    private final ReporteRepository reporteRepository;

    public ReporteCalificaciones(ReporteRepository reporteRepository) {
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
        List<ResumenCalificacionDTO> registros = reporteRepository.obtenerReporteCalificaciones();
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (ResumenCalificacionDTO dto : registros) {
            filas.add(new Object[]{
                    dto.codigoProyecto(),
                    dto.titulo(),
                    dto.carrera(),
                    dto.modalidad(),
                    dto.areaTematica(),
                    dto.estudiantes(),
                    dto.cantidadEvaluaciones(),
                    dto.promedioEvaluaciones(),
                    dto.notaMinima(),
                    dto.notaMaxima(),
                    dto.notaFinal(),
                    dto.estado(),
                    dto.resultadoAcademico()
            });
        }
        return filas;
    }
}
