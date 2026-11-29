package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;

import java.time.LocalDateTime;

/**
 * Registro inmutable de auditoría de accesos, consultas de reportes y operaciones CRUD
 * ejecutadas por los usuarios de la aplicación.
 */
public final class LogAccesoConsulta {

    private final long id;
    private final Integer idUsuario;
    private final String usuarioApp;
    private final String tipoEvento;
    private final String modulo;
    private final String detalleConsulta;
    private final int duracionMs;
    private final LocalDateTime fechaHora;

    public LogAccesoConsulta(long id, Integer idUsuario, String usuarioApp, String tipoEvento,
                             String modulo, String detalleConsulta, int duracionMs, LocalDateTime fechaHora) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del log de acceso no puede ser negativo.");
        }
        if (idUsuario != null && idUsuario <= 0) {
            throw new ReglaNegocioException("El identificador del usuario en el log debe ser mayor que cero.");
        }
        if (duracionMs < 0) {
            throw new ReglaNegocioException("La duración en milisegundos del log no puede ser negativa.");
        }
        if (fechaHora == null) {
            throw new ReglaNegocioException("La fecha y hora del log de acceso es obligatoria.");
        }
        this.id = id;
        this.idUsuario = idUsuario;
        this.usuarioApp = validarTextoObligatorio(usuarioApp, "usuario de aplicación");
        this.tipoEvento = validarTextoObligatorio(tipoEvento, "tipo de evento");
        this.modulo = validarTextoObligatorio(modulo, "módulo");
        this.detalleConsulta = validarTextoObligatorio(detalleConsulta, "detalle de consulta");
        this.duracionMs = duracionMs;
        this.fechaHora = fechaHora;
    }

    public LogAccesoConsulta(Integer idUsuario, String usuarioApp, String tipoEvento,
                             String modulo, String detalleConsulta, int duracionMs) {
        this(0L, idUsuario, usuarioApp, tipoEvento, modulo, detalleConsulta, duracionMs, LocalDateTime.now());
    }

    public long getId() {
        return id;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getUsuarioApp() {
        return usuarioApp;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getModulo() {
        return modulo;
    }

    public String getDetalleConsulta() {
        return detalleConsulta;
    }

    public int getDuracionMs() {
        return duracionMs;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' del log es obligatorio.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s (%d ms)",
                tipoEvento, usuarioApp, modulo, detalleConsulta, duracionMs);
    }
}
