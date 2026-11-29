package edu.nur.proyectos.service.reporte;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.dto.EstadoCuentaProyectoDTO;
import edu.nur.proyectos.repository.ContabilidadRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Generador polimórfico del reporte de estado de cuenta y solvencia financiera por proyecto
 * (respaldado por la vista {@code vw_estado_cuenta_proyectos}).
 */
public class ReporteEstadoCuenta extends AbstractGeneradorReporte {

    public static final int LIMITE_POR_DEFECTO = 100;

    private static final String TITULO = "Reporte de Estado de Cuenta por Proyecto";
    private static final String DESCRIPCION =
            "Detalle financiero de aranceles, obligaciones emitidas, montos pagados, saldo pendiente y solvencia por proyecto.";
    private static final String[] COLUMNAS = {
            "Código",
            "Proyecto",
            "Modalidad",
            "Arancel Bs.",
            "Estudiantes",
            "Obligaciones Bs.",
            "Pagado Bs.",
            "Saldo Bs.",
            "Solvencia"
    };

    private final ContabilidadRepository contabilidadRepository;
    private final int limite;

    public ReporteEstadoCuenta(ContabilidadRepository contabilidadRepository) {
        this(contabilidadRepository, LIMITE_POR_DEFECTO);
    }

    public ReporteEstadoCuenta(ContabilidadRepository contabilidadRepository, int limite) {
        this.contabilidadRepository = Objects.requireNonNull(
                contabilidadRepository, "El repositorio de contabilidad es obligatorio.");
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros del estado de cuenta debe ser mayor que cero.");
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
        List<EstadoCuentaProyectoDTO> registros = contabilidadRepository.obtenerEstadoCuentaProyectos(limite);
        List<Object[]> filas = new ArrayList<>(registros.size());
        for (EstadoCuentaProyectoDTO dto : registros) {
            filas.add(new Object[]{
                    dto.codigoProyecto(),
                    dto.tituloProyecto(),
                    dto.modalidad(),
                    dto.arancelBase(),
                    dto.estudiantes(),
                    dto.totalObligaciones(),
                    dto.totalPagado(),
                    dto.saldoPendiente(),
                    dto.estadoSolvencia()
            });
        }
        return filas;
    }
}
