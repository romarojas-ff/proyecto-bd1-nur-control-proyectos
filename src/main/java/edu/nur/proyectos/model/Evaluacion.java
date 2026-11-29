package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Registra una calificación ponderada emitida por un docente sobre una entrega.
 */
public class Evaluacion implements Identificable {

    public static final BigDecimal NOTA_MINIMA = BigDecimal.ZERO;
    public static final BigDecimal NOTA_MAXIMA = new BigDecimal("100");
    public static final BigDecimal PONDERACION_MAXIMA = new BigDecimal("100");
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final int ESCALA_CALCULO = 2;

    private int id;
    private int idEntrega;
    private int idDocente;
    private BigDecimal notaObtenida;
    private BigDecimal porcentajePonderacion;
    private String comentarios;
    private LocalDateTime fechaEvaluacion;

    public Evaluacion(int id, int idEntrega, int idDocente, BigDecimal notaObtenida,
                      BigDecimal porcentajePonderacion, String comentarios, LocalDateTime fechaEvaluacion) {
        this.id = validarIdNoNegativo(id);
        this.idEntrega = validarIdPositivo(idEntrega, "entrega");
        this.idDocente = validarIdPositivo(idDocente, "docente");
        this.notaObtenida = validarNota(notaObtenida);
        this.porcentajePonderacion = validarPonderacion(porcentajePonderacion);
        this.comentarios = comentarios != null ? comentarios.trim() : null;
        this.fechaEvaluacion = validarFechaEvaluacion(fechaEvaluacion);
    }

    public Evaluacion(int idEntrega, int idDocente, BigDecimal notaObtenida,
                      BigDecimal porcentajePonderacion, String comentarios) {
        this(0, idEntrega, idDocente, notaObtenida, porcentajePonderacion, comentarios, LocalDateTime.now());
    }

    /**
     * Calcula el aporte ponderado de esta evaluación sobre la nota total (nota * porcentaje / 100).
     */
    public BigDecimal calcularAportePonderado() {
        return notaObtenida.multiply(porcentajePonderacion)
                .divide(CIEN, ESCALA_CALCULO, RoundingMode.HALF_UP);
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id);
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = validarIdPositivo(idEntrega, "entrega");
    }

    public int getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(int idDocente) {
        this.idDocente = validarIdPositivo(idDocente, "docente");
    }

    public BigDecimal getNotaObtenida() {
        return notaObtenida;
    }

    public void setNotaObtenida(BigDecimal notaObtenida) {
        this.notaObtenida = validarNota(notaObtenida);
    }

    public BigDecimal getPorcentajePonderacion() {
        return porcentajePonderacion;
    }

    public void setPorcentajePonderacion(BigDecimal porcentajePonderacion) {
        this.porcentajePonderacion = validarPonderacion(porcentajePonderacion);
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios != null ? comentarios.trim() : null;
    }

    public LocalDateTime getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) {
        this.fechaEvaluacion = validarFechaEvaluacion(fechaEvaluacion);
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador de la evaluación no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdPositivo(int id, String campo) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador de " + campo + " debe ser mayor que cero.");
        }
        return id;
    }

    private static BigDecimal validarNota(BigDecimal nota) {
        if (nota == null) {
            throw new ReglaNegocioException("La nota obtenida es obligatoria.");
        }
        if (nota.compareTo(NOTA_MINIMA) < 0 || nota.compareTo(NOTA_MAXIMA) > 0) {
            throw new ReglaNegocioException(
                    "La nota obtenida debe estar entre " + NOTA_MINIMA + " y " + NOTA_MAXIMA + ".");
        }
        return nota;
    }

    private static BigDecimal validarPonderacion(BigDecimal ponderacion) {
        if (ponderacion == null) {
            throw new ReglaNegocioException("El porcentaje de ponderación es obligatorio.");
        }
        if (ponderacion.compareTo(BigDecimal.ZERO) <= 0 || ponderacion.compareTo(PONDERACION_MAXIMA) > 0) {
            throw new ReglaNegocioException(
                    "El porcentaje de ponderación debe ser mayor que 0 y menor o igual a " + PONDERACION_MAXIMA + ".");
        }
        return ponderacion;
    }

    private static LocalDateTime validarFechaEvaluacion(LocalDateTime fechaEvaluacion) {
        if (fechaEvaluacion == null) {
            throw new ReglaNegocioException("La fecha de evaluación es obligatoria.");
        }
        return fechaEvaluacion;
    }
}
