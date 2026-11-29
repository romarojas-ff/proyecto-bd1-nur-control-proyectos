package edu.nur.proyectos.model;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.enums.TipoMovimientoContable;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Representa un concepto arancelario o contable aplicable a los proyectos académicos.
 */
public class ConceptoContable implements Identificable {

    private int id;
    private String codigo;
    private String nombre;
    private TipoMovimientoContable tipoConcepto;
    private BigDecimal montoEstandar;
    private boolean obligatorioParaDefensa;
    private boolean activo;

    public ConceptoContable(int id, String codigo, String nombre, TipoMovimientoContable tipoConcepto,
                            BigDecimal montoEstandar, boolean obligatorioParaDefensa, boolean activo) {
        this.id = validarIdNoNegativo(id);
        this.codigo = validarTextoObligatorio(codigo, "código del concepto");
        this.nombre = validarTextoObligatorio(nombre, "nombre del concepto");
        this.tipoConcepto = validarNoNulo(tipoConcepto, "tipo de concepto");
        this.montoEstandar = validarMontoNoNegativo(montoEstandar);
        this.obligatorioParaDefensa = obligatorioParaDefensa;
        this.activo = activo;
    }

    public ConceptoContable(String codigo, String nombre, TipoMovimientoContable tipoConcepto,
                            BigDecimal montoEstandar, boolean obligatorioParaDefensa) {
        this(0, codigo, nombre, tipoConcepto, montoEstandar, obligatorioParaDefensa, true);
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = validarIdNoNegativo(id);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = validarTextoObligatorio(codigo, "código del concepto");
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTextoObligatorio(nombre, "nombre del concepto");
    }

    public TipoMovimientoContable getTipoConcepto() {
        return tipoConcepto;
    }

    public void setTipoConcepto(TipoMovimientoContable tipoConcepto) {
        this.tipoConcepto = validarNoNulo(tipoConcepto, "tipo de concepto");
    }

    public BigDecimal getMontoEstandar() {
        return montoEstandar;
    }

    public void setMontoEstandar(BigDecimal montoEstandar) {
        this.montoEstandar = validarMontoNoNegativo(montoEstandar);
    }

    public boolean isObligatorioParaDefensa() {
        return obligatorioParaDefensa;
    }

    public void setObligatorioParaDefensa(boolean obligatorioParaDefensa) {
        this.obligatorioParaDefensa = obligatorioParaDefensa;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    private static int validarIdNoNegativo(int id) {
        if (id < 0) {
            throw new ReglaNegocioException("El identificador del concepto contable no puede ser negativo.");
        }
        return id;
    }

    private static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    private static BigDecimal validarMontoNoNegativo(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El monto estándar del concepto debe ser mayor o igual a cero.");
        }
        return monto;
    }

    private static <T> T validarNoNulo(T valor, String campo) {
        if (valor == null) {
            throw new ReglaNegocioException("El campo '" + campo + "' es obligatorio.");
        }
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConceptoContable otro)) {
            return false;
        }
        return id > 0 && otro.id > 0 ? id == otro.id : Objects.equals(codigo, otro.codigo);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (Bs " + montoEstandar + ")";
    }
}
