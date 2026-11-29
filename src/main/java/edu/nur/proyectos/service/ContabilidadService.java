package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.ConceptoContable;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;
import edu.nur.proyectos.model.enums.MetodoPago;
import edu.nur.proyectos.model.enums.TipoMovimientoContable;
import edu.nur.proyectos.repository.ContabilidadRepository;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.TransactionManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servicio de negocio del módulo de contabilidad y aranceles de titulación.
 * Coordina la emisión de obligaciones de pago, cobros con asiento en libro diario,
 * egresos por honorarios de jurados y la verificación de solvencia financiera.
 */
public class ContabilidadService {

    private static final String CODIGO_INSC_PERFIL = "INSC_PERFIL";
    private static final String CODIGO_DER_TUTORIA = "DER_TUTORIA";
    private static final String CODIGO_DER_DEFENSA = "DER_DEFENSA";
    private static final String CODIGO_TRAM_TITULACION = "TRAM_TITULACION";
    private static final Set<String> CONCEPTOS_TITULACION_INGRESO = Set.of(
            CODIGO_INSC_PERFIL,
            CODIGO_DER_TUTORIA,
            CODIGO_DER_DEFENSA,
            CODIGO_TRAM_TITULACION
    );

    private static final String CUENTA_INGRESO_TITULACION =
            "1110-CAJA_BANCOS / 4110-INGRESOS_TITULACION";
    private static final String CUENTA_EGRESO_JURADOS =
            "5120-HONORARIOS_JURADO / 1110-CAJA_BANCOS";
    private static final String USUARIO_REGISTRO_SISTEMA = "sistema";
    private static final int DIAS_VENCIMIENTO_POR_DEFECTO = 90;
    private static final BigDecimal MONTO_CERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final AtomicInteger SECUENCIA_RECIBO = new AtomicInteger(100);

    private final ContabilidadRepository contabilidadRepository;
    private final ProyectoRepository proyectoRepository;
    private final DocenteRepository docenteRepository;
    private final TransactionManager transactionManager;

    public ContabilidadService(ContabilidadRepository contabilidadRepository,
                               ProyectoRepository proyectoRepository,
                               DocenteRepository docenteRepository,
                               TransactionManager transactionManager) {
        this.contabilidadRepository = Objects.requireNonNull(
                contabilidadRepository, "El repositorio de contabilidad es obligatorio.");
        this.proyectoRepository = Objects.requireNonNull(
                proyectoRepository, "El repositorio de proyectos es obligatorio.");
        this.docenteRepository = Objects.requireNonNull(
                docenteRepository, "El repositorio de docentes es obligatorio.");
        this.transactionManager = Objects.requireNonNull(
                transactionManager, "El gestor de transacciones es obligatorio.");
    }

    /**
     * Genera las obligaciones arancelarias de titulación (conceptos activos de tipo INGRESO)
     * para un proyecto y estudiante dentro de una transacción atómica.
     */
    public List<ObligacionPago> generarObligacionesDeTitulacion(int idProyecto,
                                                                int idEstudiante,
                                                                int idModalidad,
                                                                LocalDate fechaLimite) {
        validarIdPositivo(idProyecto, "proyecto");
        validarIdPositivo(idEstudiante, "estudiante");
        validarIdPositivo(idModalidad, "modalidad");

        return transactionManager.ejecutarEnTransaccion(() -> {
            LocalDate fechaEmision = LocalDate.now();
            LocalDate fechaVencimiento = calcularFechaVencimiento(fechaEmision, fechaLimite);
            BigDecimal arancelModalidad = obtenerArancelNormalizado(idModalidad);

            List<ConceptoContable> conceptosActivos = contabilidadRepository.listarConceptosActivos();
            List<ObligacionPago> generadas = new ArrayList<>();

            for (ConceptoContable concepto : conceptosActivos) {
                if (!esConceptoTitulacionIngreso(concepto)) {
                    continue;
                }
                BigDecimal montoTotal = determinarMontoObligacion(concepto, arancelModalidad);
                ObligacionPago nuevaObligacion = new ObligacionPago(
                        0,
                        idProyecto,
                        idEstudiante,
                        concepto.getId(),
                        montoTotal,
                        MONTO_CERO,
                        montoTotal,
                        fechaEmision,
                        fechaVencimiento,
                        EstadoPago.PENDIENTE
                );
                nuevaObligacion.setNombreConcepto(concepto.getNombre());
                generadas.add(contabilidadRepository.guardarObligacion(nuevaObligacion));
            }
            return Collections.unmodifiableList(generadas);
        });
    }

    /**
     * Registra un pago total o parcial sobre una obligación existente, actualiza sus saldos
     * y genera el asiento de ingreso correspondiente en el libro diario.
     */
    public PagoProyecto registrarPago(int idObligacion,
                                      BigDecimal montoAbonado,
                                      MetodoPago metodoPago,
                                      String observacion) {
        validarIdPositivo(idObligacion, "obligación de pago");
        BigDecimal montoNormalizado = validarMontoPositivo(montoAbonado, "monto abonado");
        if (metodoPago == null) {
            throw new ReglaNegocioException("El método de pago es obligatorio.");
        }

        return transactionManager.ejecutarEnTransaccion(() -> {
            ObligacionPago obligacion = contabilidadRepository.buscarObligacionPorId(idObligacion)
                    .orElseThrow(() -> new EntidadNoEncontradaException("Obligación de pago", idObligacion));

            validarObligacionAdmitePago(obligacion);
            BigDecimal saldoActual = normalizarMonto(obligacion.getSaldoPendiente());
            if (montoNormalizado.compareTo(saldoActual) > 0) {
                throw new ReglaNegocioException(
                        "El monto abonado (Bs. " + montoNormalizado.toPlainString()
                                + ") supera el saldo pendiente de la obligación (Bs. "
                                + saldoActual.toPlainString() + ").");
            }

            String numeroRecibo = generarNumeroReciboUnico(idObligacion);
            PagoProyecto pago = new PagoProyecto(
                    idObligacion, numeroRecibo, montoNormalizado, metodoPago, observacion);
            PagoProyecto pagoGuardado = contabilidadRepository.guardarPago(pago);

            BigDecimal nuevoPagado = normalizarMonto(obligacion.getMontoPagado()).add(montoNormalizado);
            BigDecimal nuevoSaldo = saldoActual.subtract(montoNormalizado);
            EstadoPago nuevoEstado = nuevoSaldo.compareTo(BigDecimal.ZERO) == 0
                    ? EstadoPago.PAGADO
                    : EstadoPago.PARCIAL;

            contabilidadRepository.actualizarSaldosObligacion(
                    idObligacion, nuevoPagado, nuevoSaldo, nuevoEstado);

            String glosa = construirGlosaIngreso(obligacion, numeroRecibo, metodoPago);
            Integer idPagoGenerado = pagoGuardado.getId() > 0 ? pagoGuardado.getId() : null;
            MovimientoContable asientoIngreso = new MovimientoContable(
                    obligacion.getIdProyecto(),
                    idPagoGenerado,
                    null,
                    CUENTA_INGRESO_TITULACION,
                    TipoMovimientoContable.INGRESO,
                    glosa,
                    montoNormalizado,
                    MONTO_CERO,
                    USUARIO_REGISTRO_SISTEMA
            );
            contabilidadRepository.guardarMovimiento(asientoIngreso);

            return pagoGuardado;
        });
    }

    /**
     * Registra un egreso contable por concepto de honorarios o estipendio a un docente jurado.
     */
    public MovimientoContable registrarEgresoJurado(int idProyecto,
                                                    int idDocente,
                                                    BigDecimal monto,
                                                    String glosa) {
        validarIdPositivo(idProyecto, "proyecto");
        validarIdPositivo(idDocente, "docente");
        BigDecimal montoNormalizado = validarMontoPositivo(monto, "monto del egreso");
        if (glosa == null || glosa.isBlank()) {
            throw new ReglaNegocioException("La glosa descriptiva del egreso es obligatoria.");
        }

        return transactionManager.ejecutarEnTransaccion(() -> {
            Proyecto proyecto = proyectoRepository.buscarPorId(idProyecto)
                    .orElseThrow(() -> new EntidadNoEncontradaException("Proyecto", idProyecto));
            docenteRepository.buscarPorId(idDocente)
                    .orElseThrow(() -> new EntidadNoEncontradaException("Docente", idDocente));

            MovimientoContable asientoEgreso = new MovimientoContable(
                    proyecto.getId(),
                    null,
                    idDocente,
                    CUENTA_EGRESO_JURADOS,
                    TipoMovimientoContable.EGRESO,
                    glosa.trim(),
                    MONTO_CERO,
                    montoNormalizado,
                    USUARIO_REGISTRO_SISTEMA
            );
            return contabilidadRepository.guardarMovimiento(asientoEgreso);
        });
    }

    /**
     * Verifica que el proyecto no registre saldos obligatorios pendientes antes de programar
     * su defensa o aprobarlo académicamente.
     */
    public void validarSolvenciaParaDefensa(int idProyecto) {
        validarIdPositivo(idProyecto, "proyecto");
        BigDecimal saldoAdeudado = contabilidadRepository.calcularSaldoObligatorioParaDefensa(idProyecto);
        if (saldoAdeudado != null && saldoAdeudado.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal saldoFormateado = normalizarMonto(saldoAdeudado);
            throw new ReglaNegocioException(
                    "El proyecto #" + idProyecto + " no está solvente para programar defensa o aprobación. "
                            + "Saldo obligatorio pendiente: Bs. " + saldoFormateado.toPlainString() + ".");
        }
    }

    public PaginaResultadoDTO<ObligacionPago> listarObligacionesPaginado(String filtro,
                                                                         EstadoPago estado,
                                                                         int pagina,
                                                                         int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        return contabilidadRepository.listarObligacionesPaginado(filtro, estado, paginaSegura, tamanoSeguro);
    }

    public List<MovimientoContable> listarLibroDiario(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros del libro diario debe ser mayor que cero.");
        }
        return contabilidadRepository.listarLibroDiario(limite);
    }

    public ResumenFinancieroGlobalDTO obtenerResumenFinancieroGlobal() {
        return contabilidadRepository.obtenerResumenFinancieroGlobal();
    }

    private static boolean esConceptoTitulacionIngreso(ConceptoContable concepto) {
        return concepto != null
                && concepto.isActivo()
                && concepto.getTipoConcepto() == TipoMovimientoContable.INGRESO
                && CONCEPTOS_TITULACION_INGRESO.contains(concepto.getCodigo());
    }

    private BigDecimal obtenerArancelNormalizado(int idModalidad) {
        BigDecimal arancel = contabilidadRepository.obtenerArancelPorModalidad(idModalidad);
        if (arancel == null || arancel.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException(
                    "No se encontró un arancel base válido para la modalidad con ID: " + idModalidad);
        }
        return normalizarMonto(arancel);
    }

    private static BigDecimal determinarMontoObligacion(ConceptoContable concepto, BigDecimal arancelModalidad) {
        if (CODIGO_TRAM_TITULACION.equals(concepto.getCodigo())) {
            return arancelModalidad;
        }
        return normalizarMonto(concepto.getMontoEstandar());
    }

    private static LocalDate calcularFechaVencimiento(LocalDate fechaEmision, LocalDate fechaLimite) {
        if (fechaLimite == null || fechaLimite.isBefore(fechaEmision)) {
            return fechaEmision.plusDays(DIAS_VENCIMIENTO_POR_DEFECTO);
        }
        return fechaLimite;
    }

    private static void validarObligacionAdmitePago(ObligacionPago obligacion) {
        EstadoPago estado = obligacion.getEstadoPago();
        if (estado == EstadoPago.PAGADO || estado == EstadoPago.ANULADO || estado == EstadoPago.EXONERADO) {
            throw new ReglaNegocioException(
                    "La obligación #" + obligacion.getId()
                            + " no admite pagos porque se encuentra en estado " + estado + ".");
        }
    }

    private static String generarNumeroReciboUnico(int idObligacion) {
        int anioActual = LocalDate.now().getYear();
        long marcaTiempo = System.currentTimeMillis() % 1_000_000L;
        int consecutivo = SECUENCIA_RECIBO.incrementAndGet() % 10_000;
        return String.format("REC-%d-%d-%06d%04d", anioActual, idObligacion, marcaTiempo, consecutivo);
    }

    private static String construirGlosaIngreso(ObligacionPago obligacion,
                                                String numeroRecibo,
                                                MetodoPago metodoPago) {
        String concepto = obligacion.getNombreConcepto() != null
                ? obligacion.getNombreConcepto()
                : "Obligación #" + obligacion.getId();
        String referenciaProyecto = obligacion.getCodigoProyecto() != null
                ? " - Proyecto " + obligacion.getCodigoProyecto()
                : "";
        return "Cobro " + concepto + referenciaProyecto
                + " (" + numeroRecibo + " / " + metodoPago + ")";
    }

    private static void validarIdPositivo(int id, String entidad) {
        if (id <= 0) {
            throw new ReglaNegocioException(
                    "El identificador de " + entidad + " debe ser mayor que cero.");
        }
    }

    private static BigDecimal validarMontoPositivo(BigDecimal monto, String campo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El campo '" + campo + "' debe ser mayor que cero.");
        }
        return normalizarMonto(monto);
    }

    private static BigDecimal normalizarMonto(BigDecimal monto) {
        return monto.setScale(2, RoundingMode.HALF_UP);
    }
}
