package edu.nur.proyectos.service;

import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;
import edu.nur.proyectos.repository.CatalogoRepository;

import java.util.List;
import java.util.Objects;

/**
 * Servicio de consulta de catálogos académicos de referencia
 * (carreras, modalidades de graduación y áreas temáticas).
 */
public class CatalogoService {

    private final CatalogoRepository catalogoRepository;

    public CatalogoService(CatalogoRepository catalogoRepository) {
        this.catalogoRepository = Objects.requireNonNull(
                catalogoRepository, "El repositorio de catálogos es obligatorio.");
    }

    public List<CatalogoItemDTO> listarCarreras() {
        return catalogoRepository.listarCarreras();
    }

    public List<CatalogoItemDTO> listarModalidades() {
        return catalogoRepository.listarModalidades();
    }

    public List<AreaTematica> listarAreasTematicas() {
        return catalogoRepository.listarAreasTematicas();
    }
}
