package edu.nur.proyectos.repository;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.RolAcademico;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para proyectos académicos y sus asignaciones.
 */
public interface ProyectoRepository {

    Proyecto guardar(Proyecto proyecto);

    Optional<Proyecto> buscarPorId(int id);

    Optional<Proyecto> buscarPorCodigo(String codigo);

    List<Proyecto> listarTodos();

    void asignarEstudiante(int idProyecto, int idEstudiante);

    void asignarDocenteConRol(int idProyecto, int idDocente, RolAcademico rol);

    void actualizarEstado(int idProyecto, EstadoProyecto nuevoEstado);

    void actualizarNotaFinal(int idProyecto, BigDecimal notaFinal);

    /**
     * Lista proyectos paginados aplicando filtro opcional de texto y estado.
     * Implementación por defecto en memoria para mantener compatibilidad con repositorios de prueba.
     */
    default PaginaResultadoDTO<Proyecto> listarPaginado(
            String filtro, EstadoProyecto estado, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        String termino = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);

        List<Proyecto> filtrados = listarTodos().stream()
                .filter(proy -> estado == null || proy.getEstado() == estado)
                .filter(proy -> termino.isEmpty()
                        || proy.getCodigoProyecto().toLowerCase(Locale.ROOT).contains(termino)
                        || proy.getTitulo().toLowerCase(Locale.ROOT).contains(termino)
                        || proy.getGestion().toLowerCase(Locale.ROOT).contains(termino))
                .toList();

        int desde = Math.min((paginaSegura - 1) * tamanoSeguro, filtrados.size());
        int hasta = Math.min(desde + tamanoSeguro, filtrados.size());
        return new PaginaResultadoDTO<>(filtrados.subList(desde, hasta), paginaSegura, tamanoSeguro, filtrados.size());
    }

    default int contarTotal() {
        return listarTodos().size();
    }

    default void actualizar(Proyecto proyecto) {
        Objects.requireNonNull(proyecto, "El proyecto a actualizar es obligatorio.");
        Proyecto existente = buscarPorId(proyecto.getId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Proyecto", proyecto.getId()));
        existente.setTitulo(proyecto.getTitulo());
        existente.setDescripcion(proyecto.getDescripcion());
        existente.setGestion(proyecto.getGestion());
        existente.setFechaLimite(proyecto.getFechaLimite());
    }
}
