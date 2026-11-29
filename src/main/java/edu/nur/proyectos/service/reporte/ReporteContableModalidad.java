package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.repository.ContabilidadRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte contable consolidado por modalidad y gestión académica
 * (respaldado por la vista {@code vw_resumen_contable_modalidad}).
 */
public class ReporteContableModalidad extends AbstractGeneradorReporte {

    private static final String TITULO = "Reporte Contable Consolidado por Modalidad";
    private static final String DESCRIPCION =
            "Resumen de proyectos, aranceles, recaudación, cartera por cobrar, egresos por jurados y balance neto por modalidad.";
    private static final String[] COLUMNAS = {
            "Modalidad",
            "Gestión",
            "Proyectos",
            "Aranceles Bs.",
            "Recaudado Bs.",
            "Por Cobrar Bs.",
            "Egresos Jurados Bs.",
            "Balance Neto Bs."
    };

    private final ContabilidadRepository contabilidadRepository;

    public ReporteContableModalidad(ContabilidadRepository contabilidadRepository) {
        this.contabilidadRepository = Objects.requireNonNull(
                contabilidadRepository, "El repositorio de contabilidad es obligatorio.");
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
        List<ResumenContableModalidadDTO> registros = contabilidadRepository.obtenerResumenContablePorModalidad();
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (ResumenContableModalidadDTO dto : registros) {
            filas.add(new Object[]{
                    dto.modalidad(),
                    dto.gestion(),
                    dto.totalProyectos(),
                    dto.totalAranceles(),
                    dto.totalRecaudado(),
                    dto.saldoPorCobrar(),
                    dto.totalEgresosJurados(),
                    dto.balanceNeto()
            });
        }
        return filas;
    }
}
