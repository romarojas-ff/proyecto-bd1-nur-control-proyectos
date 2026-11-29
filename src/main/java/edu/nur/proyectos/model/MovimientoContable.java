package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.TipoMovimientoContable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa un asiento del libro diario contable asociado a un proyecto académico.
 */
public class MovimientoContable {

    private long id;
    private final int idProyecto;
    private String codigoProyecto;
    private final Integer idPago;
    private final Integer idDocente;
    private final String cuentaContable;
    private final TipoMovimientoContable tipoMovimiento;
    private final String conceptoGlosa;
    private final BigDecimal debe;
    private final BigDecimal haber;
    private final LocalDateTime fechaMovimiento;
    private final String usuarioRegistro;

    public MovimientoContable(long id, int idProyecto, String codigoProyecto, Integer idPago, Integer idDocente,
                              String cuentaContable, TipoMovimientoContable tipoMovimiento, String conceptoGlosa,
                              BigDecimal debe, BigDecimal haber, LocalDateTime fechaMovimiento,
                              String usuarioRegistro) {
        this.id = validarIdNoNegativo(id);
        this.idProyecto = validarIdPositivo(idProyecto, "proyecto");
        this.codigoProyecto = normalizarOpcional(codigoProyecto);
        this.idPago = validarIdOpcionalPositivo(idPago, "pago");
        this.idDocente = validarIdOpcionalPositivo(idDocente, "docente");
        this.cuentaContable = validarTextoObligatorio(cuentaContable, "cuenta contable");
        this.tipoMovimiento = validarNoNulo(tipoMovimiento, "tipo de movimiento contable");
        this.conceptoGlosa = validarTextoObligatorio(conceptoGlosa, "concepto o glosa");
        this.debe = validarMontoNoNegativo(debe, "debe");
        this.haber = validarMontoNoNegativo(haber, "haber");
        validarAlMenosUnMontoPositivo(this.debe, this.haber);
        this.fechaMovimiento = validarNoNulo(fechaMovimiento, "fecha del movimiento");
        this.usuarioRegistro = normalizarOpcional(usuarioRegistro);
    }

    public MovimientoContable(int idProyecto, Integer idPago, Integer idDocente,
                              String cuentaContable, TipoMovimientoContable tipoMovimiento, String conceptoGlosa,
                              BigDecimal debe, BigDecimal haber, String usuarioRegistro) {
        this(0L, idProyecto, null, idPago, idDocente, cuentaContable, tipoMovimiento,
                conceptoGlosa, debe, haber, LocalDateTime.now(), usuarioRegistro);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = validarIdNoNegativo(id);
    }

    public int getIdProyecto() {
        return idProyecto;
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public void setCodigoProyecto(String codigoProyecto) {
        this.codigoProyecto = normalizarOpcional(codigoProyecto);
    }

    public Integer getIdPago() {
        return idPago;
    }

    public Integer getIdDocente() {
        return idDocente;
    }

    public String getCuentaContable() {
        return cuentaContable;
    }

    public TipoMovimientoContable getTipoMovimiento() {
        return tipoMovimiento;
    }

    public String getConceptoGlosa() {
        return conceptoGlosa;
    }

    public BigDecimal getDebe() {
        return debe;
    }

    public BigDecimal getHaber() {
        return haber;
    }

    public LocalDateTime getFechaMovimiento() {
        return fechaMovimiento;
    }

    public String getUsuarioRegistro() {
        return usuarioRegistro;
    }

    private static long validarIdNoNegativo(long id) {
        if (id < 0L) {
            throw new ReglaNegocioException("El identificador del movimiento contable no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdPositivo(int id, String campo) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador de " + campo + " debe ser mayor que cero.");
        }
        return id;
    }

    private static Integer validarIdOpcionalPositivo(Integer id, String campo) {
        if (id != null && id <= 0) {
            throw new ReglaNegocioException("El identificador opcional de " + campo + " debe ser mayor que cero.");
        }
        return id;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    private static BigDecimal validarMontoNoNegativo(BigDecimal monto, String campo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El campo '" + campo + "' debe ser mayor o igual a cero.");
        }
        return monto;
    }

    private static void validarAlMenosUnMontoPositivo(BigDecimal debe, BigDecimal haber) {
        if (debe.compareTo(BigDecimal.ZERO) <= 0 && haber.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException(
                    "Un movimiento contable debe registrar un valor mayor que cero en 'debe' o en 'haber'.");
        }
    }

    private static <T> T validarNoNulo(T valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio.");
        }
        return valor;
    }

    private static String normalizarOpcional(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
