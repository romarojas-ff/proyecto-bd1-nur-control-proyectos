package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.EstadoPago;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa una cuenta por cobrar u obligación arancelaria asociada a un proyecto y estudiante.
 */
public class ObligacionPago implements Identificable {

    private int id;
    private int idProyecto;
    private int idEstudiante;
    private int idConcepto;
    private BigDecimal montoTotal;
    private BigDecimal montoPagado;
    private BigDecimal saldoPendiente;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private EstadoPago estadoPago;

    // Campos opcionales de visualización para mostrar directamente en tablas de UI (JTable).
    private String codigoProyecto;
    private String nombreEstudiante;
    private String nombreConcepto;

    public ObligacionPago(int id, int idProyecto, int idEstudiante, int idConcepto,
                          BigDecimal montoTotal, BigDecimal montoPagado, BigDecimal saldoPendiente,
                          LocalDate fechaEmision, LocalDate fechaVencimiento, EstadoPago estadoPago) {
        this.id = validarIdNoNegativo(id);
        this.idProyecto = validarIdPositivo(idProyecto, "proyecto");
        this.idEstudiante = validarIdPositivo(idEstudiante, "estudiante");
        this.idConcepto = validarIdPositivo(idConcepto, "concepto contable");
        this.montoTotal = validarMontoNoNegativo(montoTotal, "monto total");
        this.montoPagado = validarMontoNoNegativo(montoPagado, "monto pagado");
        this.saldoPendiente = validarMontoNoNegativo(saldoPendiente, "saldo pendiente");
        validarRangoFechas(fechaEmision, fechaVencimiento);
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.estadoPago = validarNoNulo(estadoPago, "estado de pago");
    }

    public ObligacionPago(int idProyecto, int idEstudiante, int idConcepto,
                          BigDecimal montoTotal, LocalDate fechaEmision, LocalDate fechaVencimiento) {
        this(0, idProyecto, idEstudiante, idConcepto, montoTotal, BigDecimal.ZERO, montoTotal,
                fechaEmision, fechaVencimiento, EstadoPago.PENDIENTE);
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
        this.idProyecto = validarIdPositivo(idProyecto, "proyecto");
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = validarIdPositivo(idEstudiante, "estudiante");
    }

    public int getIdConcepto() {
        return idConcepto;
    }

    public void setIdConcepto(int idConcepto) {
        this.idConcepto = validarIdPositivo(idConcepto, "concepto contable");
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = validarMontoNoNegativo(montoTotal, "monto total");
    }

    public BigDecimal getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = validarMontoNoNegativo(montoPagado, "monto pagado");
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(BigDecimal saldoPendiente) {
        this.saldoPendiente = validarMontoNoNegativo(saldoPendiente, "saldo pendiente");
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        validarRangoFechas(fechaEmision, this.fechaVencimiento);
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        validarRangoFechas(this.fechaEmision, fechaVencimiento);
        this.fechaVencimiento = fechaVencimiento;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = validarNoNulo(estadoPago, "estado de pago");
    }

    public String getCodigoProyecto() {
        return codigoProyecto;
    }

    public void setCodigoProyecto(String codigoProyecto) {
        this.codigoProyecto = normalizarOpcional(codigoProyecto);
    }

    public String getNombreEstudiante() {
        return nombreEstudiante;
    }

    public void setNombreEstudiante(String nombreEstudiante) {
        this.nombreEstudiante = normalizarOpcional(nombreEstudiante);
    }

    public String getNombreConcepto() {
        return nombreConcepto;
    }

    public void setNombreConcepto(String nombreConcepto) {
        this.nombreConcepto = normalizarOpcional(nombreConcepto);
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador de la obligación de pago no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdPositivo(int id, String campo) {
        if (id <= 0) {
            throw new ReglaNegocioException("El identificador de " + campo + " debe ser mayor que cero.");
        }
        return id;
    }

    private static BigDecimal validarMontoNoNegativo(BigDecimal monto, String campo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El campo '" + campo + "' debe ser mayor o igual a cero.");
        }
        return monto;
    }

    private static void validarRangoFechas(LocalDate emision, LocalDate vencimiento) {
        if (emision == null || vencimiento == null) {
            throw new ReglaNegocioException("Las fechas de emisión y vencimiento son obligatorias.");
        }
        if (vencimiento.isBefore(emision)) {
            throw new ReglaNegocioException(
                    "La fecha de vencimiento (" + vencimiento + ") no puede ser anterior a la fecha de emisión (" + emision + ").");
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ObligacionPago otra)) {
            return false;
        }
        return id > 0 && otra.id > 0
                ? id == otra.id
                : idProyecto == otra.idProyecto
                && idEstudiante == otra.idEstudiante
                && idConcepto == otra.idConcepto
                && Objects.equals(fechaEmision, otra.fechaEmision);
    }

    @Override
    public int hashCode() {
        return id > 0
                ? Integer.hashCode(id)
                : Objects.hash(idProyecto, idEstudiante, idConcepto, fechaEmision);
    }
}
