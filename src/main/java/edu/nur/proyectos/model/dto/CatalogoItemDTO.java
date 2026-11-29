package edu.nur.proyectos.model.dto;

import java.util.Objects;

/**
 * Representación inmutable de un elemento de catálogo (carrera, modalidad, etc.)
 * utilizada en listas y controles JComboBox de la interfaz de escritorio.
 */
public record CatalogoItemDTO(int id, String codigo, String nombre) {

    public CatalogoItemDTO {
        if (id <= 0) {
            throw new IllegalArgumentException("El id del catálogo debe ser positivo.");
        }
        Objects.requireNonNull(codigo, "El código del catálogo es obligatorio.");
        Objects.requireNonNull(nombre, "El nombre del catálogo es obligatorio.");
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
