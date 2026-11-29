package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.Persona;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EstudianteRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Servicio de negocio para la gestión de estudiantes, docentes y consultas polimórficas
 * de participantes del sistema.
 */
public class ParticipanteService {

    private final EstudianteRepository estudianteRepository;
    private final DocenteRepository docenteRepository;

    public ParticipanteService(EstudianteRepository estudianteRepository, DocenteRepository docenteRepository) {
        this.estudianteRepository = Objects.requireNonNull(
                estudianteRepository, "El repositorio de estudiantes es obligatorio.");
        this.docenteRepository = Objects.requireNonNull(
                docenteRepository, "El repositorio de docentes es obligatorio.");
    }

    public Estudiante registrarEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            throw new ReglaNegocioException("El estudiante a registrar es obligatorio.");
        }
        return estudianteRepository.guardar(estudiante);
    }

    public void actualizarEstudiante(Estudiante estudiante) {
        if (estudiante == null) {
            throw new ReglaNegocioException("El estudiante a actualizar es obligatorio.");
        }
        if (estudiante.getId() <= 0) {
            throw new ReglaNegocioException("El identificador del estudiante a actualizar debe ser mayor que cero.");
        }
        estudianteRepository.buscarPorId(estudiante.getId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Estudiante", estudiante.getId()));
        estudianteRepository.actualizar(estudiante);
    }

    public void desactivarEstudiante(int id) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador del estudiante a desactivar debe ser mayor que cero.");
        }
        estudianteRepository.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Estudiante", id));
        estudianteRepository.desactivar(id);
    }

    public Docente registrarDocente(Docente docente) {
        if (docente == null) {
            throw new ReglaNegocioException("El docente a registrar es obligatorio.");
        }
        return docenteRepository.guardar(docente);
    }

    public void actualizarDocente(Docente docente) {
        if (docente == null) {
            throw new ReglaNegocioException("El docente a actualizar es obligatorio.");
        }
        if (docente.getId() <= 0) {
            throw new ReglaNegocioException("El identificador del docente a actualizar debe ser mayor que cero.");
        }
        docenteRepository.buscarPorId(docente.getId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Docente", docente.getId()));
        docenteRepository.actualizar(docente);
    }

    public void desactivarDocente(int id) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador del docente a desactivar debe ser mayor que cero.");
        }
        docenteRepository.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("Docente", id));
        docenteRepository.desactivar(id);
    }

    public List<Estudiante> listarEstudiantes() {
        return estudianteRepository.listarTodos();
    }

    public PaginaResultadoDTO<Estudiante> listarEstudiantesPaginado(String filtro, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        return estudianteRepository.listarPaginado(filtro, paginaSegura, tamanoSeguro);
    }

    public List<Docente> listarDocentes() {
        return docenteRepository.listarTodos();
    }

    public PaginaResultadoDTO<Docente> listarDocentesPaginado(String filtro, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        return docenteRepository.listarPaginado(filtro, paginaSegura, tamanoSeguro);
    }

    public int contarTotalUsuarios() {
        return estudianteRepository.contarTotal() + docenteRepository.contarTotal();
    }

    public List<Persona> listarTodosParticipantes() {
        return combinarParticipantes(estudianteRepository.listarTodos(), docenteRepository.listarTodos());
    }

    public List<Persona> listarParticipantesDeProyecto(int idProyecto) {
        if (idProyecto <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto debe ser mayor que cero.");
        }
        return combinarParticipantes(
                estudianteRepository.listarPorProyecto(idProyecto),
                docenteRepository.listarPorProyecto(idProyecto));
    }

    private static List<Persona> combinarParticipantes(List<Estudiante> estudiantes, List<Docente> docentes) {
        List<Persona> participantes = new ArrayList<>(estudiantes.size() + docentes.size());
        participantes.addAll(estudiantes);
        participantes.addAll(docentes);
        return Collections.unmodifiableList(participantes);
    }
}
