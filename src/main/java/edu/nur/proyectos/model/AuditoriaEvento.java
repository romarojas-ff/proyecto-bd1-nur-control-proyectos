package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.time.LocalDateTime;

/**
 * Registro inmutable de trazabilidad y auditoría de eventos asociados a un proyecto.
 */
public class AuditoriaEvento {

    private final long id;
    private final int idProyecto;
    private final String tipoEvento;
    private final String detalle;
    private final String usuarioBd;
    private final LocalDateTime fechaEvento;

    public AuditoriaEvento(long id, int idProyecto, String tipoEvento,
                           String detalle, String usuarioBd, LocalDateTime fechaEvento) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del evento de auditoría no puede ser negativo.");
        }
        if (idProyecto <= 0) {
            throw new ReglaNegocioException("El identificador del proyecto debe ser mayor que cero.");
        }
        if (tipoEvento == null || tipoEvento.isBlank()) {
            throw new ReglaNegocioException("El tipo de evento de auditoría es obligatorio.");
        }
        if (detalle == null || detalle.isBlank()) {
            throw new ReglaNegocioException("El detalle del evento de auditoría es obligatorio.");
        }
        if (fechaEvento == null) {
            throw new ReglaNegocioException("La fecha del evento de auditoría es obligatoria.");
        }
        this.id = id;
        this.idProyecto = idProyecto;
        this.tipoEvento = tipoEvento.trim();
        this.detalle = detalle.trim();
        this.usuarioBd = usuarioBd != null ? usuarioBd.trim() : null;
        this.fechaEvento = fechaEvento;
    }

    public long getId() {
        return id;
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getDetalle() {
        return detalle;
    }

    public String getUsuarioBd() {
        return usuarioBd;
    }

    public LocalDateTime getFechaEvento() {
        return fechaEvento;
    }
}
