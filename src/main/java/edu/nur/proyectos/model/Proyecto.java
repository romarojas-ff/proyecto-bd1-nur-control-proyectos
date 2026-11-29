package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.EstadoProyecto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad raíz del agregado que modela un proyecto académico de graduación o investigación.
 */
public class Proyecto implements Identificable {

    public static final BigDecimal NOTA_MINIMA = BigDecimal.ZERO;
    public static final BigDecimal NOTA_MAXIMA = new BigDecimal("100");

    private int id;
    private String codigoProyecto;
    private String titulo;
    private String descripcion;
    private int idCarrera;
    private int idModalidad;
    private int idArea;
    private String gestion;
    private LocalDate fechaInicio;
    private LocalDate fechaLimite;
    private LocalDate fechaDefensa;
    private EstadoProyecto estado;
    private BigDecimal notaFinal;

    public Proyecto(int id, String codigoProyecto, String titulo, String descripcion,
                    int idCarrera, int idModalidad, int idArea, String gestion,
                    LocalDate fechaInicio, LocalDate fechaLimite, LocalDate fechaDefensa,
                    EstadoProyecto estado, BigDecimal notaFinal) {
        this.id = validarIdNoNegativo(id, "proyecto");
        this.codigoProyecto = validarTextoObligatorio(codigoProyecto, "código de proyecto");
        this.titulo = validarTextoObligatorio(titulo, "título");
        this.descripcion = descripcion != null ? descripcion.trim() : null;
        this.idCarrera = validarIdPositivo(idCarrera, "carrera");
        this.idModalidad = validarIdPositivo(idModalidad, "modalidad");
        this.idArea = validarIdPositivo(idArea, "área temática");
        this.gestion = validarTextoObligatorio(gestion, "gestión");
        validarRangoFechas(fechaInicio, fechaLimite);
        this.fechaInicio = fechaInicio;
        this.fechaLimite = fechaLimite;
        this.fechaDefensa = fechaDefensa;
        this.estado = validarEstado(estado);
        this.notaFinal = validarNotaFinal(notaFinal);
    }

    public Proyecto(String codigoProyecto, String titulo, String descripcion,
                    int idCarrera, int idModalidad, int idArea, String gestion,
                    LocalDate fechaInicio, LocalDate fechaLimite) {
        this(0, codigoProyecto, titulo, descripcion, idCarrera, idModalidad, idArea,
                gestion, fechaInicio, fechaLimite, null, EstadoProyecto.PROPUESTO, null);
    }

    public boolean estaVencido(LocalDate fechaReferencia) {
        if (fechaReferencia == null) {
            throw new ReglaNegocioException("La fecha de referencia es obligatoria para evaluar vencimiento.");
        }
        if (estado.esTerminal()) {
            return false;
        }
        return fechaReferencia.isAfter(fechaLimite);
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id, "proyecto");
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public void setCodigoProyecto(String codigoProyecto) {
        this.codigoProyecto = validarTextoObligatorio(codigoProyecto, "código de proyecto");
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = validarTextoObligatorio(titulo, "título");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion.trim() : null;
    }

    public int getIdCarrera() {
        return idCarrera;
    }

    public void setIdCarrera(int idCarrera) {
        this.idCarrera = validarIdPositivo(idCarrera, "carrera");
    }

    public int getIdModalidad() {
        return idModalidad;
    }

    public void setIdModalidad(int idModalidad) {
        this.idModalidad = validarIdPositivo(idModalidad, "modalidad");
    }

    public int getIdArea() {
        return idArea;
    }

    public void setIdArea(int idArea) {
        this.idArea = validarIdPositivo(idArea, "área temática");
    }

    public String getGestion() {
        return gestion;
    }

    public void setGestion(String gestion) {
        this.gestion = validarTextoObligatorio(gestion, "gestión");
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        validarRangoFechas(fechaInicio, this.fechaLimite);
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        validarRangoFechas(this.fechaInicio, fechaLimite);
        this.fechaLimite = fechaLimite;
    }

    public LocalDate getFechaDefensa() {
        return fechaDefensa;
    }

    public void setFechaDefensa(LocalDate fechaDefensa) {
        this.fechaDefensa = fechaDefensa;
    }

    public EstadoProyecto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProyecto estado) {
        this.estado = validarEstado(estado);
    }

    public BigDecimal getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(BigDecimal notaFinal) {
        this.notaFinal = validarNotaFinal(notaFinal);
    }

    private static int validarIdNoNegativo(int id, String nombre) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador de " + nombre + " no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdPositivo(int id, String nombre) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador de " + nombre + " debe ser mayor que cero.");
        }
        return id;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del proyecto es obligatorio.");
        }
        return valor.trim();
    }

    private static void validarRangoFechas(LocalDate inicio, LocalDate limite) {
        if (inicio == null || limite == null) {
            throw new ReglaNegocioException("Las fechas de inicio y límite del proyecto son obligatorias.");
        }
        if (limite.isBefore(inicio)) {
            throw new ReglaNegocioException(
                    "La fecha límite (" + limite + ") no puede ser anterior a la fecha de inicio (" + inicio + ").");
        }
    }

    private static EstadoProyecto validarEstado(EstadoProyecto estado) {
        if (estado == null) {
            throw new ReglaNegocioException("El estado del proyecto es obligatorio.");
        }
        return estado;
    }

    private static BigDecimal validarNotaFinal(BigDecimal notaFinal) {
        if (notaFinal == null) {
            return null;
        }
        if (notaFinal.compareTo(NOTA_MINIMA) < 0 || notaFinal.compareTo(NOTA_MAXIMA) > 0) {
            throw new ReglaNegocioException(
                    "La nota final debe estar comprendida entre " + NOTA_MINIMA + " y " + NOTA_MAXIMA + ".");
        }
        return notaFinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Proyecto otro)) {
            return false;
        }
        return id > 0 && otro.id > 0 ? id == otro.id : Objects.equals(codigoProyecto, otro.codigoProyecto);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(codigoProyecto);
    }
}
