package edu.nur.proyectos.service.reporte;

import java.util.List;

/**
 * Contrato polimórfico (OCP + LSP) para generadores de reportes gerenciales y operativos
 * consumibles tanto por tablas visuales como por vistas de texto plano.
 */
public interface GeneradorReporte {

    String getTitulo();

    String getDescripcion();

    String[] getColumnas();

    List<Object[]> generarFilas();

    String generarTexto();
}
