package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.model.enums.TipoEntrega;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Modela un hito o entregable programado dentro del cronograma de un proyecto académico.
 */
public class Entrega implements Identificable {

    public static final int FASE_MINIMA = 1;
    public static final int FASE_MAXIMA = 6;

    private int id;
    private int idProyecto;
    private int numeroFase;
    private TipoEntrega tipoEntrega;
    private String tituloEntrega;
    private LocalDate fechaProgramada;
    private LocalDate fechaEntregaReal;
    private EstadoEntrega estado;
    private String observaciones;

    public Entrega(int id, int idProyecto, int numeroFase, TipoEntrega tipoEntrega,
                   String tituloEntrega, LocalDate fechaProgramada, LocalDate fechaEntregaReal,
                   EstadoEntrega estado, String observaciones) {
        this.id = validarIdNoNegativo(id);
        this.idProyecto = validarIdProyecto(idProyecto);
        this.numeroFase = validarNumeroFase(numeroFase);
        this.tipoEntrega = validarNoNulo(tipoEntrega, "tipo de entrega");
        this.tituloEntrega = validarTitulo(tituloEntrega);
        this.fechaProgramada = validarNoNulo(fechaProgramada, "fecha programada");
        this.fechaEntregaReal = fechaEntregaReal;
        this.estado = validarNoNulo(estado, "estado de entrega");
        this.observaciones = observaciones != null ? observaciones.trim() : null;
    }

    public Entrega(int idProyecto, int numeroFase, TipoEntrega tipoEntrega,
                   String tituloEntrega, LocalDate fechaProgramada) {
        this(0, idProyecto, numeroFase, tipoEntrega, tituloEntrega,
                fechaProgramada, null, EstadoEntrega.PENDIENTE, null);
    }

    /**
     * Calcula los días de diferencia respecto a la fecha programada.
     * Valor positivo indica retraso; cero o negativo indica entrega a tiempo o adelantada.
     */
    public long calcularDiasDiferencia(LocalDate fechaReferencia) {
        LocalDate fechaComparacion = fechaEntregaReal != null ? fechaEntregaReal : fechaReferencia;
        if (fechaComparacion == null) {
            throw new ReglaNegocioException(
                    "La fecha de referencia es obligatoria cuando la entrega aún no tiene fecha real.");
        }
        return ChronoUnit.DAYS.between(fechaProgramada, fechaComparacion);
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id);
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(int idProyecto) {
        this.idProyecto = validarIdProyecto(idProyecto);
    }

    public int getNumeroFase() {
        return numeroFase;
    }

    public void setNumeroFase(int numeroFase) {
        this.numeroFase = validarNumeroFase(numeroFase);
    }

    public TipoEntrega getTipoEntrega() {
        return tipoEntrega;
    }

    public void setTipoEntrega(TipoEntrega tipoEntrega) {
        this.tipoEntrega = validarNoNulo(tipoEntrega, "tipo de entrega");
    }

    public String getTituloEntrega() {
        return tituloEntrega;
    }

    public void setTituloEntrega(String tituloEntrega) {
        this.tituloEntrega = validarTitulo(tituloEntrega);
    }

    public LocalDate getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(LocalDate fechaProgramada) {
        this.fechaProgramada = validarNoNulo(fechaProgramada, "fecha programada");
    }

    public LocalDate getFechaEntregaReal() {
        return fechaEntregaReal;
    }

    public void setFechaEntregaReal(LocalDate fechaEntregaReal) {
        this.fechaEntregaReal = fechaEntregaReal;
    }

    public EstadoEntrega getEstado() {
        return estado;
    }

    public void setEstado(EstadoEntrega estado) {
        this.estado = validarNoNulo(estado, "estado de entrega");
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones != null ? observaciones.trim() : null;
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador de la entrega no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdProyecto(int idProyecto) {
        if (idProyecto <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto asociado debe ser mayor que cero.");
        }
        return idProyecto;
    }

    private static int validarNumeroFase(int numeroFase) {
        if (numeroFase < FASE_MINIMA || numeroFase > FASE_MAXIMA) {
            throw new ReglaNegocioException(
                    "El número de fase debe estar entre " + FASE_MINIMA + " y " + FASE_MAXIMA + ".");
        }
        return numeroFase;
    }

    private static String validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ReglaNegocioException("El título de la entrega es obligatorio.");
        }
        return titulo.trim();
    }

    private static <T> T validarNoNulo(T valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio.");
        }
        return valor;
    }
}
