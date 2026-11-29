package edu.nur.proyectos.repository;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para la gestión de docentes.
 */
public interface DocenteRepository {

    Docente guardar(Docente docente);

    Optional<Docente> buscarPorId(int id);

    List<Docente> listarTodos();

    List<Docente> listarPorProyecto(int idProyecto);

    /**
     * Lista docentes paginados aplicando un filtro opcional de texto.
     * Implementación por defecto en memoria para mantener compatibilidad con repositorios de prueba.
     */
    default PaginaResultadoDTO<Docente> listarPaginado(String filtro, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        String termino = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);

        List<Docente> filtrados = listarTodos().stream()
                .filter(doc -> termino.isEmpty()
                        || doc.getCi().toLowerCase(Locale.ROOT).contains(termino)
                        || doc.getNombreCompleto().toLowerCase(Locale.ROOT).contains(termino)
                        || doc.getEmail().toLowerCase(Locale.ROOT).contains(termino)
                        || doc.getGradoAcademico().toLowerCase(Locale.ROOT).contains(termino)
                        || doc.getEspecialidadPrincipal().toLowerCase(Locale.ROOT).contains(termino))
                .toList();

        int desde = Math.min((paginaSegura - 1) * tamanoSeguro, filtrados.size());
        int hasta = Math.min(desde + tamanoSeguro, filtrados.size());
        return new PaginaResultadoDTO<>(filtrados.subList(desde, hasta), paginaSegura, tamanoSeguro, filtrados.size());
    }

    default int contarTotal() {
        return listarTodos().size();
    }

    default void actualizar(Docente docente) {
        Objects.requireNonNull(docente, "El docente a actualizar es obligatorio.");
        Docente existente = buscarPorId(docente.getId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Docente", docente.getId()));
        existente.setCi(docente.getCi());
        existente.setNombres(docente.getNombres());
        existente.setApellidos(docente.getApellidos());
        existente.setEmail(docente.getEmail());
        existente.setTelefono(docente.getTelefono());
        existente.setGradoAcademico(docente.getGradoAcademico());
        existente.setEspecialidadPrincipal(docente.getEspecialidadPrincipal());
        existente.setExterno(docente.isExterno());
        existente.setActivo(docente.isActivo());
    }

    default void desactivar(int idDocente) {
        Docente existente = buscarPorId(idDocente)
                .orElseThrow(() -> new EntidadNoEncontradaException("Docente", idDocente));
        existente.setActivo(false);
    }
}
