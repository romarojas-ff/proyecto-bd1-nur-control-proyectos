package edu.nur.proyectos.model.enums;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/**
 * Modalidades de graduación disponibles con su catálogo y nota mínima de aprobación.
 */
public enum ModalidadGraduacion {
    PROYECTO_DE_GRADO(1, "Proyecto de Grado", new BigDecimal("51.00")),
    TESIS_DE_GRADO(2, "Tesis de Grado", new BigDecimal("51.00")),
    TRABAJO_DIRIGIDO(3, "Trabajo Dirigido", new BigDecimal("51.00")),
    EXCELENCIA_ACADEMICA(4, "Excelencia Académica", new BigDecimal("85.00"));

    private final int idCatalogo;
    private final String nombreVisible;
    private final BigDecimal notaMinima;

    ModalidadGraduacion(int idCatalogo, String nombreVisible, BigDecimal notaMinima) {
        this.idCatalogo = idCatalogo;
        this.nombreVisible = nombreVisible;
        this.notaMinima = notaMinima;
    }

    public int getIdCatalogo() {
        return idCatalogo;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public BigDecimal getNotaMinima() {
        return notaMinima;
    }

    public static Optional<ModalidadGraduacion> buscarPorIdCatalogo(int idCatalogo) {
        return Arrays.stream(values())
                .filter(modalidad -> modalidad.idCatalogo == idCatalogo)
                .findFirst();
    }
}
