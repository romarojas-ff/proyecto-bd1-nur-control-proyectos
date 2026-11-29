package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.ConceptoContable;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.dto.EstadoCuentaProyectoDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;
import edu.nur.proyectos.model.enums.TipoMovimientoContable;
import edu.nur.proyectos.repository.ContabilidadRepository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ContabilidadRepository} para conceptos contables,
 * obligaciones de pago, recibos, libro diario y reportes financieros sobre MySQL 8.4.
 */
public class JdbcContabilidadRepository extends BaseJdbcRepository implements ContabilidadRepository {

    private static final String USUARIO_DEFECTO = "sistema";

    private static final String SQL_LISTAR_CONCEPTOS_ACTIVOS = """
            SELECT id_concepto, codigo, nombre, tipo_concepto, monto_estandar,
                   obligatorio_para_defensa, activo
            FROM concepto_contable
            WHERE activo = 1
            ORDER BY id_concepto ASC
            """;

    private static final String SQL_OBTENER_ARANCEL_MODALIDAD = """
            SELECT arancel_base_titulacion
            FROM modalidad_graduacion
            WHERE id_modalidad = ?
            """;

    private static final String SQL_INSERTAR_OBLIGACION = """
            INSERT INTO obligacion_pago (
                id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECT_OBLIGACION_BASE = """
            SELECT o.id_obligacion, o.id_proyecto, o.id_estudiante, o.id_concepto,
                   o.monto_total, o.monto_pagado, o.saldo_pendiente,
                   o.fecha_emision, o.fecha_vencimiento, o.estado_pago,
                   p.codigo_proyecto,
                   CONCAT(e.apellidos, ', ', e.nombres) AS nombre_estudiante,
                   c.nombre AS nombre_concepto
            """;

    private static final String SQL_FROM_OBLIGACION_DETALLE = """
            FROM obligacion_pago o
            INNER JOIN proyecto p ON p.id_proyecto = o.id_proyecto
            INNER JOIN estudiante e ON e.id_estudiante = o.id_estudiante
            INNER JOIN concepto_contable c ON c.id_concepto = o.id_concepto
            """;

    private static final String SQL_BUSCAR_OBLIGACION_POR_ID =
            SQL_SELECT_OBLIGACION_BASE + SQL_FROM_OBLIGACION_DETALLE + " WHERE o.id_obligacion = ?";

    private static final String SQL_ACTUALIZAR_SALDOS_OBLIGACION = """
            UPDATE obligacion_pago
            SET monto_pagado = ?, saldo_pendiente = ?, estado_pago = ?
            WHERE id_obligacion = ?
            """;

    private static final String SQL_INSERTAR_PAGO = """
            INSERT INTO pago_proyecto (
                id_obligacion, numero_recibo, monto_abonado, metodo_pago, fecha_pago, observacion
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_INSERTAR_MOVIMIENTO = """
            INSERT INTO movimiento_contable (
                id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento,
                concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_LIBRO_DIARIO = """
            SELECT m.id_movimiento, m.id_proyecto, p.codigo_proyecto, m.id_pago, m.id_docente,
                   m.cuenta_contable, m.tipo_movimiento, m.concepto_glosa, m.debe, m.haber,
                   m.fecha_movimiento, m.usuario_registro
            FROM movimiento_contable m
            INNER JOIN proyecto p ON p.id_proyecto = m.id_proyecto
            ORDER BY m.fecha_movimiento DESC, m.id_movimiento DESC
            LIMIT ?
            """;

    private static final String SQL_SALDO_OBLIGATORIO_DEFENSA = """
            SELECT COALESCE(SUM(o.saldo_pendiente), 0.00) AS saldo_obligatorio
            FROM obligacion_pago o
            INNER JOIN concepto_contable c ON c.id_concepto = o.id_concepto
            WHERE o.id_proyecto = ?
              AND c.obligatorio_para_defensa = 1
              AND o.estado_pago IN ('PENDIENTE', 'PARCIAL')
            """;

    private static final String SQL_RESUMEN_FINANCIERO_GLOBAL = """
            SELECT ob.total_recaudado,
                   ob.saldo_por_cobrar,
                   ob.obligaciones_pendientes,
                   mc.total_egresos
            FROM (
                SELECT COALESCE(SUM(CASE WHEN estado_pago <> 'ANULADO' THEN monto_pagado ELSE 0.00 END), 0.00) AS total_recaudado,
                       COALESCE(SUM(CASE WHEN estado_pago IN ('PENDIENTE', 'PARCIAL') THEN saldo_pendiente ELSE 0.00 END), 0.00) AS saldo_por_cobrar,
                       COALESCE(SUM(CASE WHEN estado_pago IN ('PENDIENTE', 'PARCIAL') THEN 1 ELSE 0 END), 0) AS obligaciones_pendientes
                FROM obligacion_pago
            ) ob
            CROSS JOIN (
                SELECT COALESCE(SUM(CASE WHEN tipo_movimiento = 'EGRESO' THEN haber ELSE 0.00 END), 0.00) AS total_egresos
                FROM movimiento_contable
            ) mc
            """;

    private static final String SQL_ESTADO_CUENTA_PROYECTOS = """
            SELECT id_proyecto, codigo_proyecto, titulo_proyecto, modalidad, arancel_base,
                   estudiantes, total_obligaciones, total_pagado, saldo_pendiente, estado_solvencia
            FROM vw_estado_cuenta_proyectos
            ORDER BY saldo_pendiente DESC, codigo_proyecto ASC
            LIMIT ?
            """;

    private static final String SQL_RESUMEN_CONTABLE_MODALIDAD = """
            SELECT modalidad, gestion, total_proyectos, total_aranceles, total_recaudado,
                   saldo_por_cobrar, total_egresos_jurados, balance_neto
            FROM vw_resumen_contable_modalidad
            ORDER BY gestion DESC, modalidad ASC
            """;

    public JdbcContabilidadRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public List<ConceptoContable> listarConceptosActivos() {
        return ejecutarConConexion("Error al listar conceptos contables activos", conexion -> {
            List<ConceptoContable> conceptos = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_CONCEPTOS_ACTIVOS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    conceptos.add(mapearConceptoContable(rs));
                }
            }
            return conceptos;
        });
    }

    @Override
    public BigDecimal obtenerArancelPorModalidad(int idModalidad) {
        return ejecutarConConexion("Error al consultar arancel de modalidad ID " + idModalidad, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_OBTENER_ARANCEL_MODALIDAD)) {
                ps.setInt(1, idModalidad);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal arancel = rs.getBigDecimal("arancel_base_titulacion");
                        return arancel != null ? arancel : BigDecimal.ZERO;
                    }
                }
            }
            throw new EntidadNoEncontradaException("Modalidad de graduación", idModalidad);
        });
    }

    @Override
    public ObligacionPago guardarObligacion(ObligacionPago obligacion) {
        Objects.requireNonNull(obligacion, "La obligación de pago a persistir no puede ser nula.");
        return ejecutarConConexion("Error al guardar obligación de pago", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(
                    SQL_INSERTAR_OBLIGACION, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, obligacion.getIdProyecto());
                ps.setInt(2, obligacion.getIdEstudiante());
                ps.setInt(3, obligacion.getIdConcepto());
                ps.setBigDecimal(4, obligacion.getMontoTotal());
                ps.setBigDecimal(5, obligacion.getMontoPagado());
                ps.setBigDecimal(6, obligacion.getSaldoPendiente());
                ps.setDate(7, Date.valueOf(obligacion.getFechaEmision()));
                ps.setDate(8, Date.valueOf(obligacion.getFechaVencimiento()));
                ps.setString(9, obligacion.getEstadoPago().name());
                ps.executeUpdate();
                obligacion.setId(obtenerClaveGenerada(ps, "obligacion_pago"));
                return obligacion;
            }
        });
    }

    @Override
    public Optional<ObligacionPago> buscarObligacionPorId(int idObligacion) {
        return ejecutarConConexion("Error al buscar obligación de pago con ID " + idObligacion, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_OBLIGACION_POR_ID)) {
                ps.setInt(1, idObligacion);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearObligacion(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public PaginaResultadoDTO<ObligacionPago> listarObligacionesPaginado(
            String filtro, EstadoPago estado, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        int offset = (paginaSegura - 1) * tamanoSeguro;
        String termino = normalizarFiltro(filtro);
        String clausulaWhere = construirWhereObligaciones(termino, estado);

        String sqlConteo = "SELECT COUNT(*) " + SQL_FROM_OBLIGACION_DETALLE + clausulaWhere;
        String sqlPagina = SQL_SELECT_OBLIGACION_BASE
                + SQL_FROM_OBLIGACION_DETALLE
                + clausulaWhere
                + " ORDER BY o.id_obligacion DESC LIMIT ? OFFSET ?";

        return ejecutarConConexion("Error al listar obligaciones de pago paginadas", conexion -> {
            int totalRegistros;
            try (PreparedStatement psConteo = conexion.prepareStatement(sqlConteo)) {
                enlazarParametrosObligaciones(psConteo, termino, estado);
                try (ResultSet rs = psConteo.executeQuery()) {
                    totalRegistros = rs.next() ? rs.getInt(1) : 0;
                }
            }

            if (totalRegistros == 0) {
                return new PaginaResultadoDTO<>(List.of(), paginaSegura, tamanoSeguro, 0);
            }

            List<ObligacionPago> obligaciones = new ArrayList<>();
            try (PreparedStatement psPagina = conexion.prepareStatement(sqlPagina)) {
                int siguienteIndice = enlazarParametrosObligaciones(psPagina, termino, estado);
                psPagina.setInt(siguienteIndice, tamanoSeguro);
                psPagina.setInt(siguienteIndice + 1, offset);
                try (ResultSet rs = psPagina.executeQuery()) {
                    while (rs.next()) {
                        obligaciones.add(mapearObligacion(rs));
                    }
                }
            }
            return new PaginaResultadoDTO<>(obligaciones, paginaSegura, tamanoSeguro, totalRegistros);
        });
    }

    @Override
    public void actualizarSaldosObligacion(
            int idObligacion, BigDecimal nuevoPagado, BigDecimal nuevoSaldo, EstadoPago nuevoEstado) {
        Objects.requireNonNull(nuevoPagado, "El nuevo monto pagado no puede ser nulo.");
        Objects.requireNonNull(nuevoSaldo, "El nuevo saldo pendiente no puede ser nulo.");
        Objects.requireNonNull(nuevoEstado, "El nuevo estado de pago no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al actualizar saldos de la obligación ID " + idObligacion,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_SALDOS_OBLIGACION)) {
                        ps.setBigDecimal(1, nuevoPagado);
                        ps.setBigDecimal(2, nuevoSaldo);
                        ps.setString(3, nuevoEstado.name());
                        ps.setInt(4, idObligacion);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Obligación de pago", idObligacion);
                        }
                    }
                });
    }

    @Override
    public PagoProyecto guardarPago(PagoProyecto pago) {
        Objects.requireNonNull(pago, "El pago a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar pago de proyecto", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(
                    SQL_INSERTAR_PAGO, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pago.getIdObligacion());
                ps.setString(2, pago.getNumeroRecibo());
                ps.setBigDecimal(3, pago.getMontoAbonado());
                ps.setString(4, pago.getMetodoPago().name());
                ps.setTimestamp(5, Timestamp.valueOf(pago.getFechaPago()));
                asignarStringNullable(ps, 6, pago.getObservacion());
                ps.executeUpdate();
                pago.setId(obtenerClaveGenerada(ps, "pago_proyecto"));
                return pago;
            }
        });
    }

    @Override
    public MovimientoContable guardarMovimiento(MovimientoContable movimiento) {
        Objects.requireNonNull(movimiento, "El movimiento contable a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar movimiento contable", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(
                    SQL_INSERTAR_MOVIMIENTO, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, movimiento.getIdProyecto());
                asignarIntegerNullable(ps, 2, movimiento.getIdPago());
                asignarIntegerNullable(ps, 3, movimiento.getIdDocente());
                ps.setString(4, movimiento.getCuentaContable());
                ps.setString(5, movimiento.getTipoMovimiento().name());
                ps.setString(6, movimiento.getConceptoGlosa());
                ps.setBigDecimal(7, movimiento.getDebe());
                ps.setBigDecimal(8, movimiento.getHaber());
                ps.setTimestamp(9, Timestamp.valueOf(movimiento.getFechaMovimiento()));
                String usuario = movimiento.getUsuarioRegistro() != null
                        ? movimiento.getUsuarioRegistro()
                        : USUARIO_DEFECTO;
                ps.setString(10, usuario);
                ps.executeUpdate();
                movimiento.setId(obtenerClaveGeneradaLong(ps, "movimiento_contable"));
                return movimiento;
            }
        });
    }

    @Override
    public List<MovimientoContable> listarLibroDiario(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de movimientos del libro diario debe ser mayor que cero.");
        }
        return ejecutarConConexion("Error al listar libro diario contable", conexion -> {
            List<MovimientoContable> movimientos = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_LIBRO_DIARIO)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        movimientos.add(mapearMovimiento(rs));
                    }
                }
            }
            return movimientos;
        });
    }

    @Override
    public BigDecimal calcularSaldoObligatorioParaDefensa(int idProyecto) {
        return ejecutarConConexion(
                "Error al calcular saldo obligatorio para defensa del proyecto ID " + idProyecto,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_SALDO_OBLIGATORIO_DEFENSA)) {
                        ps.setInt(1, idProyecto);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                BigDecimal saldo = rs.getBigDecimal("saldo_obligatorio");
                                return saldo != null ? saldo : BigDecimal.ZERO;
                            }
                            return BigDecimal.ZERO;
                        }
                    }
                });
    }

    @Override
    public ResumenFinancieroGlobalDTO obtenerResumenFinancieroGlobal() {
        return ejecutarConConexion("Error al obtener resumen financiero global", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_RESUMEN_FINANCIERO_GLOBAL);
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new ResumenFinancieroGlobalDTO(
                            BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0);
                }
                BigDecimal totalRecaudado = valorSeguro(rs.getBigDecimal("total_recaudado"));
                BigDecimal saldoPorCobrar = valorSeguro(rs.getBigDecimal("saldo_por_cobrar"));
                BigDecimal totalEgresos = valorSeguro(rs.getBigDecimal("total_egresos"));
                BigDecimal balanceNeto = totalRecaudado.subtract(totalEgresos);
                int obligacionesPendientes = rs.getInt("obligaciones_pendientes");
                return new ResumenFinancieroGlobalDTO(
                        totalRecaudado, saldoPorCobrar, totalEgresos, balanceNeto, obligacionesPendientes);
            }
        });
    }

    @Override
    public List<EstadoCuentaProyectoDTO> obtenerEstadoCuentaProyectos(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de estados de cuenta debe ser mayor que cero.");
        }
        return ejecutarConConexion("Error al consultar estado de cuenta de proyectos", conexion -> {
            List<EstadoCuentaProyectoDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ESTADO_CUENTA_PROYECTOS)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        resultados.add(mapearEstadoCuentaProyecto(rs));
                    }
                }
            }
            return resultados;
        });
    }

    @Override
    public List<ResumenContableModalidadDTO> obtenerResumenContablePorModalidad() {
        return ejecutarConConexion("Error al consultar resumen contable por modalidad", conexion -> {
            List<ResumenContableModalidadDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_RESUMEN_CONTABLE_MODALIDAD);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearResumenContableModalidad(rs));
                }
            }
            return resultados;
        });
    }

    private static String construirWhereObligaciones(String termino, EstadoPago estado) {
        List<String> condiciones = new ArrayList<>();
        if (estado != null) {
            condiciones.add("o.estado_pago = ?");
        }
        if (!termino.isEmpty()) {
            condiciones.add("""
                    (p.codigo_proyecto LIKE ?
                     OR p.titulo LIKE ?
                     OR e.nombres LIKE ?
                     OR e.apellidos LIKE ?
                     OR e.codigo_registro LIKE ?
                     OR c.nombre LIKE ?)
                    """);
        }
        if (condiciones.isEmpty()) {
            return "";
        }
        return " WHERE " + String.join(" AND ", condiciones);
    }

    private static int enlazarParametrosObligaciones(
            PreparedStatement ps, String termino, EstadoPago estado) throws SQLException {
        int indice = 1;
        if (estado != null) {
            ps.setString(indice++, estado.name());
        }
        if (!termino.isEmpty()) {
            String patron = "%" + termino + "%";
            for (int i = 0; i < 6; i++) {
                ps.setString(indice++, patron);
            }
        }
        return indice;
    }

    private static String normalizarFiltro(String filtro) {
        return filtro == null ? "" : filtro.trim();
    }

    private static BigDecimal valorSeguro(BigDecimal monto) {
        return monto != null ? monto : BigDecimal.ZERO;
    }

    private static void asignarIntegerNullable(PreparedStatement ps, int indice, Integer valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.INTEGER);
        } else {
            ps.setInt(indice, valor);
        }
    }

    private static long obtenerClaveGeneradaLong(PreparedStatement ps, String nombreEntidad) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        throw new PersistenciaException(
                "No se recibió la clave primaria autogenerada al persistir " + nombreEntidad + ".");
    }

    private static ConceptoContable mapearConceptoContable(ResultSet rs) throws SQLException {
        return new ConceptoContable(
                rs.getInt("id_concepto"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                TipoMovimientoContable.valueOf(rs.getString("tipo_concepto")),
                rs.getBigDecimal("monto_estandar"),
                rs.getBoolean("obligatorio_para_defensa"),
                rs.getBoolean("activo"));
    }

    private static ObligacionPago mapearObligacion(ResultSet rs) throws SQLException {
        ObligacionPago obligacion = new ObligacionPago(
                rs.getInt("id_obligacion"),
                rs.getInt("id_proyecto"),
                rs.getInt("id_estudiante"),
                rs.getInt("id_concepto"),
                rs.getBigDecimal("monto_total"),
                rs.getBigDecimal("monto_pagado"),
                rs.getBigDecimal("saldo_pendiente"),
                obtenerLocalDate(rs, "fecha_emision"),
                obtenerLocalDate(rs, "fecha_vencimiento"),
                EstadoPago.valueOf(rs.getString("estado_pago")));
        obligacion.setCodigoProyecto(rs.getString("codigo_proyecto"));
        obligacion.setNombreEstudiante(rs.getString("nombre_estudiante"));
        obligacion.setNombreConcepto(rs.getString("nombre_concepto"));
        return obligacion;
    }

    private static MovimientoContable mapearMovimiento(ResultSet rs) throws SQLException {
        return new MovimientoContable(
                rs.getLong("id_movimiento"),
                rs.getInt("id_proyecto"),
                rs.getString("codigo_proyecto"),
                obtenerIntegerNullable(rs, "id_pago"),
                obtenerIntegerNullable(rs, "id_docente"),
                rs.getString("cuenta_contable"),
                TipoMovimientoContable.valueOf(rs.getString("tipo_movimiento")),
                rs.getString("concepto_glosa"),
                rs.getBigDecimal("debe"),
                rs.getBigDecimal("haber"),
                obtenerLocalDateTime(rs, "fecha_movimiento"),
                rs.getString("usuario_registro"));
    }

    private static EstadoCuentaProyectoDTO mapearEstadoCuentaProyecto(ResultSet rs) throws SQLException {
        return new EstadoCuentaProyectoDTO(
                rs.getInt("id_proyecto"),
                rs.getString("codigo_proyecto"),
                rs.getString("titulo_proyecto"),
                rs.getString("modalidad"),
                valorSeguro(rs.getBigDecimal("arancel_base")),
                rs.getString("estudiantes"),
                valorSeguro(rs.getBigDecimal("total_obligaciones")),
                valorSeguro(rs.getBigDecimal("total_pagado")),
                valorSeguro(rs.getBigDecimal("saldo_pendiente")),
                rs.getString("estado_solvencia"));
    }

    private static ResumenContableModalidadDTO mapearResumenContableModalidad(ResultSet rs) throws SQLException {
        return new ResumenContableModalidadDTO(
                rs.getString("modalidad"),
                rs.getString("gestion"),
                rs.getInt("total_proyectos"),
                valorSeguro(rs.getBigDecimal("total_aranceles")),
                valorSeguro(rs.getBigDecimal("total_recaudado")),
                valorSeguro(rs.getBigDecimal("saldo_por_cobrar")),
                valorSeguro(rs.getBigDecimal("total_egresos_jurados")),
                valorSeguro(rs.getBigDecimal("balance_neto")));
    }
}
