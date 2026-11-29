package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;

import java.util.List;

/**
 * Contrato segregado (ISP) para consultar los catálogos académicos
 * (carreras, modalidades de graduación y jerarquía de áreas temáticas).
 */
public interface CatalogoRepository {

    List<CatalogoItemDTO> listarCarreras();

    List<CatalogoItemDTO> listarModalidades();

    List<AreaTematica> listarAreasTematicas();
}
