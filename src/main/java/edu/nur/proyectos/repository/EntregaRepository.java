package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.Documento;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.enums.EstadoEntrega;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para entregas programadas y sus documentos versionados.
 */
public interface EntregaRepository {

    Entrega guardar(Entrega entrega);

    Optional<Entrega> buscarPorId(int id);

    List<Entrega> listarPorProyecto(int idProyecto);

    void registrarEntregaReal(int idEntrega, LocalDate fechaReal, EstadoEntrega estado, String observaciones);

    Documento guardarDocumento(Documento documento);

    List<Documento> listarDocumentosPorEntrega(int idEntrega);
}
