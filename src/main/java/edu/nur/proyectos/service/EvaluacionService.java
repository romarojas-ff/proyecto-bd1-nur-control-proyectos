package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.Evaluacion;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EntregaRepository;
import edu.nur.proyectos.repository.EvaluacionRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.TransactionManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Servicio de negocio encargado de registrar evaluaciones académicas y recalcular
 * de manera transaccional la nota final del proyecto correspondiente.
 */
public class EvaluacionService {

    private final EvaluacionRepository evaluacionRepository;
    private final EntregaRepository entregaRepository;
    private final DocenteRepository docenteRepository;
    private final ProyectoRepository proyectoRepository;
    private final TransactionManager transactionManager;

    public EvaluacionService(EvaluacionRepository evaluacionRepository,
                             EntregaRepository entregaRepository,
                             DocenteRepository docenteRepository,
                             ProyectoRepository proyectoRepository,
                             TransactionManager transactionManager) {
        this.evaluacionRepository = Objects.requireNonNull(
                evaluacionRepository, "El repositorio de evaluaciones es obligatorio.");
        this.entregaRepository = Objects.requireNonNull(
                entregaRepository, "El repositorio de entregas es obligatorio.");
        this.docenteRepository = Objects.requireNonNull(
                docenteRepository, "El repositorio de docentes es obligatorio.");
        this.proyectoRepository = Objects.requireNonNull(
                proyectoRepository, "El repositorio de proyectos es obligatorio.");
        this.transactionManager = Objects.requireNonNull(
                transactionManager, "El gestor de transacciones es obligatorio.");
    }

    public Evaluacion registrarEvaluacionYRecalcular(Evaluacion evaluacion) {
        if (evaluacion == null) {
            throw new ReglaNegocioException("La evaluación a registrar es obligatoria.");
        }

        return transactionManager.ejecutarEnTransaccion(() -> {
            Entrega entrega = entregaRepository.buscarPorId(evaluacion.getIdEntrega())
                    .orElseThrow(() -> new EntidadNoEncontradaException("Entrega", evaluacion.getIdEntrega()));

            docenteRepository.buscarPorId(evaluacion.getIdDocente())
                    .orElseThrow(() -> new EntidadNoEncontradaException("Docente", evaluacion.getIdDocente()));

            Evaluacion evaluacionGuardada = evaluacionRepository.guardar(evaluacion);
            int idProyecto = entrega.getIdProyecto();
            BigDecimal promedioActualizado = evaluacionRepository.calcularPromedioProyecto(idProyecto);
            proyectoRepository.actualizarNotaFinal(idProyecto, promedioActualizado);

            return evaluacionGuardada;
        });
    }

    public List<Evaluacion> listarEvaluacionesPorEntrega(int idEntrega) {
        if (idEntrega <= 0) {
            throw new ReglaNegocioException("El identificador de la entrega debe ser mayor que cero.");
        }
        return evaluacionRepository.listarPorEntrega(idEntrega);
    }

    public List<Evaluacion> listarEvaluacionesPorProyecto(int idProyecto) {
        if (idProyecto <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto debe ser mayor que cero.");
        }
        return evaluacionRepository.listarPorProyecto(idProyecto);
    }
}
