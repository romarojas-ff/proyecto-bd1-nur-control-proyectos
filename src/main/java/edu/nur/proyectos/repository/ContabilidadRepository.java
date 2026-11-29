package edu.nur.proyectos.repository;

import edu.nur.proyectos.model.ConceptoContable;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.dto.EstadoCuentaProyectoDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia segregado para el módulo contable (conceptos, obligaciones, pagos y libro diario).
 */
public interface ContabilidadRepository {

    List<ConceptoContable> listarConceptosActivos();

    BigDecimal obtenerArancelPorModalidad(int idModalidad);

    ObligacionPago guardarObligacion(ObligacionPago obligacion);

    Optional<ObligacionPago> buscarObligacionPorId(int idObligacion);

    PaginaResultadoDTO<ObligacionPago> listarObligacionesPaginado(
            String filtro, EstadoPago estado, int pagina, int tamanoPagina);

    void actualizarSaldosObligacion(
            int idObligacion, BigDecimal nuevoPagado, BigDecimal nuevoSaldo, EstadoPago nuevoEstado);

    PagoProyecto guardarPago(PagoProyecto pago);

    MovimientoContable guardarMovimiento(MovimientoContable movimiento);

    List<MovimientoContable> listarLibroDiario(int limite);

    BigDecimal calcularSaldoObligatorioParaDefensa(int idProyecto);

    ResumenFinancieroGlobalDTO obtenerResumenFinancieroGlobal();

    List<EstadoCuentaProyectoDTO> obtenerEstadoCuentaProyectos(int limite);

    List<ResumenContableModalidadDTO> obtenerResumenContablePorModalidad();
}
