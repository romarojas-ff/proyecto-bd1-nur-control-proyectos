package edu.nur.proyectos.service.reporte;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Clase base abstracta para generadores de reportes que centraliza (DRY) la renderización
 * tabular en texto plano y la representación legible para controles de selección.
 */
public abstract class AbstractGeneradorReporte implements GeneradorReporte {

    private static final String VALOR_NULO = "-";
    private static final String SEPARADOR_COLUMNA = " | ";
    private static final String SEPARADOR_CRUCE = "-+-";
    private static final String MENSAJE_SIN_DATOS = "No existen registros disponibles para este reporte.";
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generarTexto() {
        String titulo = getTitulo();
        String descripcion = getDescripcion();
        String[] columnas = getColumnas();
        List<Object[]> filas = generarFilas();

        StringBuilder salida = new StringBuilder();
        salida.append(titulo).append(System.lineSeparator());
        salida.append("=".repeat(titulo.length())).append(System.lineSeparator());
        salida.append(descripcion).append(System.lineSeparator()).append(System.lineSeparator());

        if (columnas.length == 0) {
            salida.append(MENSAJE_SIN_DATOS);
            return salida.toString();
        }

        int[] anchos = calcularAnchosColumnas(columnas, filas);
        salida.append(construirFilaAlineada(columnas, anchos)).append(System.lineSeparator());
        salida.append(construirSeparadorColumnas(anchos)).append(System.lineSeparator());

        if (filas.isEmpty()) {
            salida.append(MENSAJE_SIN_DATOS).append(System.lineSeparator());
        } else {
            for (Object[] fila : filas) {
                salida.append(construirFilaAlineada(fila, anchos)).append(System.lineSeparator());
            }
        }

        salida.append(System.lineSeparator())
                .append("Total de registros: ")
                .append(filas.size());
        return salida.toString();
    }

    @Override
    public String toString() {
        return getTitulo();
    }

    private int[] calcularAnchosColumnas(String[] columnas, List<Object[]> filas) {
        int[] anchos = new int[columnas.length];
        for (int i = 0; i < columnas.length; i++) {
            anchos[i] = formatearValor(columnas[i]).length();
        }
        for (Object[] fila : filas) {
            for (int i = 0; i < columnas.length; i++) {
                Object valor = i < fila.length ? fila[i] : null;
                int longitud = formatearValor(valor).length();
                if (longitud > anchos[i]) {
                    anchos[i] = longitud;
                }
            }
        }
        return anchos;
    }

    private String construirFilaAlineada(Object[] celdas, int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            if (i > 0) {
                linea.append(SEPARADOR_COLUMNA);
            }
            Object valor = i < celdas.length ? celdas[i] : null;
            String texto = formatearValor(valor);
            linea.append(texto).append(" ".repeat(anchos[i] - texto.length()));
        }
        return linea.toString();
    }

    private String construirSeparadorColumnas(int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            if (i > 0) {
                linea.append(SEPARADOR_CRUCE);
            }
            linea.append("-".repeat(anchos[i]));
        }
        return linea.toString();
    }

    protected String formatearValor(Object valor) {
        if (valor == null) {
            return VALOR_NULO;
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (valor instanceof LocalDateTime fechaHora) {
            return fechaHora.format(FORMATO_FECHA_HORA);
        }
        String texto = valor.toString();
        return texto.isBlank() ? VALOR_NULO : texto;
    }
}
