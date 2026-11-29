package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.Evaluacion;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrato de persistencia segregado para evaluaciones académicas y cálculo de promedios.
 */
public interface EvaluacionRepository {

    Evaluacion guardar(Evaluacion evaluacion);

    List<Evaluacion> listarPorEntrega(int idEntrega);

    List<Evaluacion> listarPorProyecto(int idProyecto);

    BigDecimal calcularPromedioProyecto(int idProyecto);
}
