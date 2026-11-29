package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EstudianteRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.TransactionManager;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Servicio de negocio que orquesta el registro integral, consulta y ciclo de vida
 * de los proyectos académicos garantizando consistencia transaccional.
 */
public class ProyectoService {

    public static final int MAXIMO_ESTUDIANTES_POR_PROYECTO = 2;

    private final ProyectoRepository proyectoRepository;
    private final EstudianteRepository estudianteRepository;
    private final DocenteRepository docenteRepository;
    private final TransactionManager transactionManager;
    private final ContabilidadService contabilidadService;

    public ProyectoService(ProyectoRepository proyectoRepository,
                           EstudianteRepository estudianteRepository,
                           DocenteRepository docenteRepository,
                           TransactionManager transactionManager) {
        this(proyectoRepository, estudianteRepository, docenteRepository, transactionManager, null);
    }

    public ProyectoService(ProyectoRepository proyectoRepository,
                           EstudianteRepository estudianteRepository,
                           DocenteRepository docenteRepository,
                           TransactionManager transactionManager,
                           ContabilidadService contabilidadService) {
        this.proyectoRepository = Objects.requireNonNull(
                proyectoRepository, "El repositorio de proyectos es obligatorio.");
        this.estudianteRepository = Objects.requireNonNull(
                estudianteRepository, "El repositorio de estudiantes es obligatorio.");
        this.docenteRepository = Objects.requireNonNull(
                docenteRepository, "El repositorio de docentes es obligatorio.");
        this.transactionManager = Objects.requireNonNull(
                transactionManager, "El gestor de transacciones es obligatorio.");
        this.contabilidadService = contabilidadService;
    }

    public Proyecto registrarProyectoCompleto(Proyecto proyecto,
                                              List<Integer> idsEstudiantes,
                                              Map<Integer, RolAcademico> docentesPorRol) {
        validarDatosProyecto(proyecto);
        validarEstudiantesAsignados(idsEstudiantes);
        validarDocentesAsignados(docentesPorRol);
        validarCodigoUnico(proyecto.getCodigoProyecto());

        return transactionManager.ejecutarEnTransaccion(() -> {
            verificarExistenciaEstudiantes(idsEstudiantes);
            verificarExistenciaDocentes(docentesPorRol.keySet());

            Proyecto proyectoGuardado = proyectoRepository.guardar(proyecto);
            int idProyecto = proyectoGuardado.getId();

            for (Integer idEstudiante : idsEstudiantes) {
                proyectoRepository.asignarEstudiante(idProyecto, idEstudiante);
            }
            for (Map.Entry<Integer, RolAcademico> asignacion : docentesPorRol.entrySet()) {
                proyectoRepository.asignarDocenteConRol(idProyecto, asignacion.getKey(), asignacion.getValue());
            }
            if (contabilidadService != null) {
                int idEstudianteTitular = idsEstudiantes.get(0);
                contabilidadService.generarObligacionesDeTitulacion(
                        idProyecto,
                        idEstudianteTitular,
                        proyectoGuardado.getIdModalidad(),
                        proyectoGuardado.getFechaLimite());
            }
            return proyectoGuardado;
        });
    }

    public List<Proyecto> listarProyectos() {
        return proyectoRepository.listarTodos();
    }

    public PaginaResultadoDTO<Proyecto> listarProyectosPaginado(String filtro,
                                                                EstadoProyecto estado,
                                                                int pagina,
                                                                int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        return proyectoRepository.listarPaginado(filtro, estado, paginaSegura, tamanoSeguro);
    }

    public int contarTotalProyectos() {
        return proyectoRepository.contarTotal();
    }

    public Proyecto buscarPorId(int idProyecto) {
        return proyectoRepository.buscarPorId(idProyecto)
                .orElseThrow(() -> new EntidadNoEncontradaException("Proyecto", idProyecto));
    }

    public void cambiarEstado(int idProyecto, EstadoProyecto nuevoEstado) {
        if (nuevoEstado == null) {
            throw new ReglaNegocioException("El nuevo estado del proyecto es obligatorio.");
        }
        Proyecto proyecto = buscarPorId(idProyecto);
        if (proyecto.getEstado().esTerminal()) {
            throw new ReglaNegocioException(
                    "No se puede cambiar el estado de un proyecto en estado terminal (" + proyecto.getEstado() + ").");
        }
        if (contabilidadService != null && requiereSolvenciaFinanciera(nuevoEstado)) {
            contabilidadService.validarSolvenciaParaDefensa(idProyecto);
        }
        proyectoRepository.actualizarEstado(idProyecto, nuevoEstado);
    }

    public void actualizarProyecto(Proyecto proyecto) {
        if (proyecto == null) {
            throw new ReglaNegocioException("El proyecto a actualizar es obligatorio.");
        }
        if (proyecto.getId() <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto a actualizar debe ser mayor que cero.");
        }
        Proyecto existente = buscarPorId(proyecto.getId());
        if (existente.getEstado().esTerminal()) {
            throw new ReglaNegocioException(
                    "No se puede actualizar un proyecto en estado terminal (" + existente.getEstado() + ").");
        }
        if (proyecto.getFechaLimite().isBefore(existente.getFechaInicio())) {
            throw new ReglaNegocioException(
                    "La fecha límite (" + proyecto.getFechaLimite()
                            + ") no puede ser anterior a la fecha de inicio (" + existente.getFechaInicio() + ").");
        }
        proyectoRepository.actualizar(proyecto);
    }

    private static boolean requiereSolvenciaFinanciera(EstadoProyecto nuevoEstado) {
        return nuevoEstado == EstadoProyecto.DEFENSA_PROGRAMADA
                || nuevoEstado == EstadoProyecto.APROBADO;
    }

    private void validarDatosProyecto(Proyecto proyecto) {
        if (proyecto == null) {
            throw new ReglaNegocioException("El proyecto a registrar es obligatorio.");
        }
    }

    private void validarEstudiantesAsignados(List<Integer> idsEstudiantes) {
        if (idsEstudiantes == null || idsEstudiantes.isEmpty()) {
            throw new ReglaNegocioException("El proyecto debe tener al menos un estudiante asignado.");
        }
        if (idsEstudiantes.size() > MAXIMO_ESTUDIANTES_POR_PROYECTO) {
            throw new ReglaNegocioException(
                    "Un proyecto puede tener como máximo " + MAXIMO_ESTUDIANTES_POR_PROYECTO + " estudiantes asignados.");
        }
        Set<Integer> unicos = new HashSet<>();
        for (Integer idEstudiante : idsEstudiantes) {
            if (idEstudiante == null || idEstudiante <= 0) {
                throw new ReglaNegocioException("Todos los identificadores de estudiantes deben ser mayores que cero.");
            }
            if (!unicos.add(idEstudiante)) {
                throw new ReglaNegocioException("No se puede asignar el mismo estudiante más de una vez: " + idEstudiante);
            }
        }
    }

    private void validarDocentesAsignados(Map<Integer, RolAcademico> docentesPorRol) {
        if (docentesPorRol == null || docentesPorRol.isEmpty()) {
            throw new ReglaNegocioException("El proyecto debe tener al menos un docente asignado.");
        }
        boolean tieneTutor = false;
        for (Map.Entry<Integer, RolAcademico> entry : docentesPorRol.entrySet()) {
            Integer idDocente = entry.getKey();
            RolAcademico rol = entry.getValue();
            if (idDocente == null || idDocente <= 0) {
                throw new ReglaNegocioException("Todos los identificadores de docentes deben ser mayores que cero.");
            }
            if (rol == null) {
                throw new ReglaNegocioException("El rol académico es obligatorio para el docente: " + idDocente);
            }
            if (rol == RolAcademico.TUTOR) {
                tieneTutor = true;
            }
        }
        if (!tieneTutor) {
            throw new ReglaNegocioException("El proyecto debe contar con al menos un docente con rol TUTOR.");
        }
    }

    private void validarCodigoUnico(String codigoProyecto) {
        if (proyectoRepository.buscarPorCodigo(codigoProyecto).isPresent()) {
            throw new ReglaNegocioException("Ya existe un proyecto registrado con el código: " + codigoProyecto);
        }
    }

    private void verificarExistenciaEstudiantes(List<Integer> idsEstudiantes) {
        for (Integer idEstudiante : idsEstudiantes) {
            estudianteRepository.buscarPorId(idEstudiante)
                    .orElseThrow(() -> new EntidadNoEncontradaException("Estudiante", idEstudiante));
        }
    }

    private void verificarExistenciaDocentes(Set<Integer> idsDocentes) {
        for (Integer idDocente : idsDocentes) {
            docenteRepository.buscarPorId(idDocente)
                    .orElseThrow(() -> new EntidadNoEncontradaException("Docente", idDocente));
        }
    }
}
