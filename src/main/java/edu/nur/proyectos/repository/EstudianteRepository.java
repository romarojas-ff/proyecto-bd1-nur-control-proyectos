package edu.nur.proyectos.repository;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para la gestión de estudiantes.
 */
public interface EstudianteRepository {

    Estudiante guardar(Estudiante estudiante);

    Optional<Estudiante> buscarPorId(int id);

    List<Estudiante> listarTodos();

    List<Estudiante> listarPorProyecto(int idProyecto);

    /**
     * Lista estudiantes paginados aplicando un filtro opcional de texto.
     * Implementación por defecto en memoria para mantener compatibilidad con repositorios de prueba.
     */
    default PaginaResultadoDTO<Estudiante> listarPaginado(String filtro, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        String termino = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);

        List<Estudiante> filtrados = listarTodos().stream()
                .filter(est -> termino.isEmpty()
                        || est.getCodigoRegistro().toLowerCase(Locale.ROOT).contains(termino)
                        || est.getCi().toLowerCase(Locale.ROOT).contains(termino)
                        || est.getNombreCompleto().toLowerCase(Locale.ROOT).contains(termino)
                        || est.getEmail().toLowerCase(Locale.ROOT).contains(termino))
                .toList();

        int desde = Math.min((paginaSegura - 1) * tamanoSeguro, filtrados.size());
        int hasta = Math.min(desde + tamanoSeguro, filtrados.size());
        return new PaginaResultadoDTO<>(filtrados.subList(desde, hasta), paginaSegura, tamanoSeguro, filtrados.size());
    }

    default int contarTotal() {
        return listarTodos().size();
    }

    default void actualizar(Estudiante estudiante) {
        Objects.requireNonNull(estudiante, "El estudiante a actualizar es obligatorio.");
        Estudiante existente = buscarPorId(estudiante.getId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Estudiante", estudiante.getId()));
        existente.setCi(estudiante.getCi());
        existente.setCodigoRegistro(estudiante.getCodigoRegistro());
        existente.setNombres(estudiante.getNombres());
        existente.setApellidos(estudiante.getApellidos());
        existente.setEmail(estudiante.getEmail());
        existente.setTelefono(estudiante.getTelefono());
        existente.setIdCarrera(estudiante.getIdCarrera());
        existente.setSemestreActual(estudiante.getSemestreActual());
        existente.setActivo(estudiante.isActivo());
    }

    default void desactivar(int idEstudiante) {
        Estudiante existente = buscarPorId(idEstudiante)
                .orElseThrow(() -> new EntidadNoEncontradaException("Estudiante", idEstudiante));
        existente.setActivo(false);
    }
}
