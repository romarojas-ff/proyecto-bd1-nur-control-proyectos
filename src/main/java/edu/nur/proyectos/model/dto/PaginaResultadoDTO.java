package edu.nur.proyectos.model.dto;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.util.List;

/**
 * Contenedor inmutable genérico para resultados paginados de consultas y tablas.
 */
public record PaginaResultadoDTO<T>(
        List<T> items,
        int paginaActual,
        int tamanoPagina,
        int totalRegistros
) {

    public PaginaResultadoDTO {
        if (paginaActual < 1) {
            throw new ReglaNegocioException("La página actual debe ser mayor o igual a 1.");
        }
        if (tamanoPagina < 1) {
            throw new ReglaNegocioException("El tamaño de página debe ser mayor o igual a 1.");
        }
        if (totalRegistros < 0) {
            throw new ReglaNegocioException("El total de registros no puede ser negativo.");
        }
        items = items == null ? List.of() : List.copyOf(items);
    }

    public int totalPaginas() {
        if (totalRegistros == 0) {
            return 1;
        }
        return (int) Math.ceil((double) totalRegistros / tamanoPagina);
    }

    public boolean tieneAnterior() {
        return paginaActual > 1;
    }

    public boolean tieneSiguiente() {
        return paginaActual < totalPaginas();
    }
}
