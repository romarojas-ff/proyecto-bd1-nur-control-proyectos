package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Documento;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.repository.EntregaRepository;
import edu.nur.proyectos.repository.ProyectoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Servicio de negocio para la programación, recepción y gestión documental de entregas
 * asociadas a los proyectos académicos.
 */
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final ProyectoRepository proyectoRepository;

    public EntregaService(EntregaRepository entregaRepository, ProyectoRepository proyectoRepository) {
        this.entregaRepository = Objects.requireNonNull(
                entregaRepository, "El repositorio de entregas es obligatorio.");
        this.proyectoRepository = Objects.requireNonNull(
                proyectoRepository, "El repositorio de proyectos es obligatorio.");
    }

    public Entrega programarEntrega(Entrega entrega) {
        if (entrega == null) {
            throw new ReglaNegocioException("La entrega a programar es obligatoria.");
        }
        proyectoRepository.buscarPorId(entrega.getIdProyecto())
                .orElseThrow(() -> new EntidadNoEncontradaException("Proyecto", entrega.getIdProyecto()));
        return entregaRepository.guardar(entrega);
    }

    public List<Entrega> listarEntregasPorProyecto(int idProyecto) {
        if (idProyecto <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto debe ser mayor que cero.");
        }
        return entregaRepository.listarPorProyecto(idProyecto);
    }

    public void registrarPresentacionEntrega(int idEntrega,
                                             LocalDate fechaReal,
                                             EstadoEntrega estado,
                                             String observaciones) {
        if (fechaReal == null) {
            throw new ReglaNegocioException("La fecha real de presentación de la entrega es obligatoria.");
        }
        if (estado == null) {
            throw new ReglaNegocioException("El estado de la entrega es obligatorio.");
        }
        entregaRepository.buscarPorId(idEntrega)
                .orElseThrow(() -> new EntidadNoEncontradaException("Entrega", idEntrega));

        String observacionesLimpias = observaciones != null ? observaciones.trim() : null;
        entregaRepository.registrarEntregaReal(idEntrega, fechaReal, estado, observacionesLimpias);
    }

    public Documento adjuntarDocumento(Documento documento) {
        if (documento == null) {
            throw new ReglaNegocioException("El documento a adjuntar es obligatorio.");
        }
        entregaRepository.buscarPorId(documento.getIdEntrega())
                .orElseThrow(() -> new EntidadNoEncontradaException("Entrega", documento.getIdEntrega()));
        return entregaRepository.guardarDocumento(documento);
    }

    public List<Documento> listarDocumentosPorEntrega(int idEntrega) {
        if (idEntrega <= 0) {
            throw new ReglaNegocioException("El identificador de la entrega debe ser mayor que cero.");
        }
        return entregaRepository.listarDocumentosPorEntrega(idEntrega);
    }
}
