package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.repository.ReporteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte de carga académica de docentes tutores y jurados.
 */
public class ReporteTutores extends AbstractGeneradorReporte {

    private static final String TITULO = "Reporte de Carga Académica de Tutores y Jurados";
    private static final String DESCRIPCION =
            "Distribución de tutorías, participaciones como jurado, promedio de proyectos tutorados y nivel de carga docente.";
    private static final String[] COLUMNAS = {
            "ID Docente",
            "Docente",
            "Grado Académico",
            "Especialidad",
            "Tutorías",
            "Jurados",
            "Total Asignaciones",
            "Promedio Tutorados",
            "Nivel de Carga"
    };

    private final ReporteRepository reporteRepository;

    public ReporteTutores(ReporteRepository reporteRepository) {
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
        List<CargaTutorDTO> registros = reporteRepository.obtenerReporteTutores();
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (CargaTutorDTO dto : registros) {
            filas.add(new Object[]{
                    dto.idDocente(),
                    dto.nombreDocente(),
                    dto.gradoAcademico(),
                    dto.especialidadPrincipal(),
                    dto.proyectosComoTutor(),
                    dto.proyectosComoJurado(),
                    dto.totalAsignaciones(),
                    dto.promedioNotasTutorados(),
                    dto.nivelCarga()
            });
        }
        return filas;
    }
}
