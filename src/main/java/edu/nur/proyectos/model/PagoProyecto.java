package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa un pago o abono realizado contra una obligación arancelaria de proyecto.
 */
public class PagoProyecto implements Identificable {

    private int id;
    private int idObligacion;
    private String numeroRecibo;
    private BigDecimal montoAbonado;
    private MetodoPago metodoPago;
    private LocalDateTime fechaPago;
    private String observacion;

    public PagoProyecto(int id, int idObligacion, String numeroRecibo, BigDecimal montoAbonado,
                        MetodoPago metodoPago, LocalDateTime fechaPago, String observacion) {
        this.id = validarIdNoNegativo(id);
        this.idObligacion = validarIdObligacion(idObligacion);
        this.numeroRecibo = validarRecibo(numeroRecibo);
        this.montoAbonado = validarMontoPositivo(montoAbonado);
        this.metodoPago = validarNoNulo(metodoPago, "método de pago");
        this.fechaPago = validarNoNulo(fechaPago, "fecha de pago");
        this.observacion = normalizarOpcional(observacion);
    }

    public PagoProyecto(int idObligacion, String numeroRecibo, BigDecimal montoAbonado,
                        MetodoPago metodoPago, String observacion) {
        this(0, idObligacion, numeroRecibo, montoAbonado, metodoPago, LocalDateTime.now(), observacion);
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id);
    }

    public int getIdObligacion() {
        return idObligacion;
    }

    public void setIdObligacion(int idObligacion) {
        this.idObligacion = validarIdObligacion(idObligacion);
    }

    public String getNumeroRecibo() {
        return numeroRecibo;
    }

    public void setNumeroRecibo(String numeroRecibo) {
        this.numeroRecibo = validarRecibo(numeroRecibo);
    }

    public BigDecimal getMontoAbonado() {
        return montoAbonado;
    }

    public void setMontoAbonado(BigDecimal montoAbonado) {
        this.montoAbonado = validarMontoPositivo(montoAbonado);
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = validarNoNulo(metodoPago, "método de pago");
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = validarNoNulo(fechaPago, "fecha de pago");
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = normalizarOpcional(observacion);
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del pago no puede ser negativo.");
        }
        return id;
    }

    private static int validarIdObligacion(int idObligacion) {
        if (idObligacion <= 0) {
            throw new ReglaNegocioException("El identificador de la obligación de pago debe ser mayor que cero.");
        }
        return idObligacion;
    }

    private static String validarRecibo(String numeroRecibo) {
        if (numeroRecibo == null || numeroRecibo.isBlank()) {
            throw new ReglaNegocioException("El número de recibo es obligatorio.");
        }
        return numeroRecibo.trim();
    }

    private static BigDecimal validarMontoPositivo(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El monto abonado debe ser mayor que cero.");
        }
        return monto;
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
        if (!(o instanceof PagoProyecto otro)) {
            return false;
        }
        return id > 0 && otro.id > 0 ? id == otro.id : Objects.equals(numeroRecibo, otro.numeroRecibo);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(numeroRecibo);
    }
}
