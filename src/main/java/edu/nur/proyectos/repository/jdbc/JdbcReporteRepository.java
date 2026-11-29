package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.model.dto.ControlFechaEntregaDTO;
import edu.nur.proyectos.model.dto.ResumenCalificacionDTO;
import edu.nur.proyectos.model.dto.ResumenTrazabilidadDTO;
import edu.nur.proyectos.repository.ReporteRepository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación JDBC de solo lectura de {@link ReporteRepository} sobre las vistas
 * analíticas oficiales y metadatos del motor MySQL 8.4.
 */
public class JdbcReporteRepository extends BaseJdbcRepository implements ReporteRepository {

    private static final DateTimeFormatter FORMATO_FECHA_SERVIDOR =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String SQL_REPORTE_CALIFICACIONES = """
            SELECT id_proyecto, codigo_proyecto, titulo, carrera, modalidad, area_tematica,
                   estudiantes, cantidad_evaluaciones, promedio_evaluaciones,
                   nota_minima, nota_maxima, nota_final, estado, resultado_academico
            FROM vw_reporte_calificaciones
            ORDER BY id_proyecto ASC
            """;

    private static final String SQL_REPORTE_TUTORES = """
            SELECT id_docente, nombre_docente, grado_academico, especialidad_principal,
                   proyectos_como_tutor, proyectos_como_jurado, total_asignaciones,
                   promedio_notas_tutorados, nivel_carga
            FROM vw_reporte_tutores_carga
            ORDER BY total_asignaciones DESC, nombre_docente ASC
            """;

    private static final String SQL_REPORTE_FECHAS_ENTREGAS = """
            SELECT id_entrega, codigo_proyecto, titulo_proyecto, numero_fase, tipo_entrega,
                   fecha_programada, fecha_entrega_real, dias_diferencia, estado_entrega,
                   clasificacion_puntualidad, cantidad_documentos
            FROM vw_reporte_fechas_entregas
            ORDER BY codigo_proyecto ASC, numero_fase ASC
            """;

    private static final String SQL_REPORTE_TRAZABILIDAD = """
            SELECT id_auditoria, codigo_proyecto, titulo_proyecto, estado_actual,
                   tipo_evento, detalle, usuario_bd, fecha_evento
            FROM vw_trazabilidad_proyectos
            ORDER BY fecha_evento DESC, id_auditoria DESC
            LIMIT ?
            """;

    private static final String SQL_INFO_SISTEMA_BD = """
            SELECT VERSION() AS version_bd,
                   DATABASE() AS base_datos,
                   CURRENT_USER() AS usuario_actual,
                   CONNECTION_ID() AS id_conexion,
                   NOW() AS fecha_servidor
            """;

    private static final String SQL_CONTAR_PROYECTOS_POR_ESTADO = """
            SELECT estado, COUNT(*) AS total
            FROM proyecto
            GROUP BY estado
            ORDER BY total DESC, estado ASC
            """;

    private static final String SQL_HISTOGRAMA_NOTAS = """
            SELECT
                CASE
                    WHEN nota_final < 51 THEN '0-50'
                    WHEN nota_final <= 65 THEN '51-65'
                    WHEN nota_final <= 80 THEN '66-80'
                    WHEN nota_final <= 90 THEN '81-90'
                    ELSE '91-100'
                END AS rango,
                COUNT(*) AS total
            FROM proyecto
            WHERE nota_final IS NOT NULL
            GROUP BY rango
            """;

    private static final String SQL_PROMEDIO_GENERAL_NOTAS = """
            SELECT COALESCE(ROUND(AVG(nota_final), 2), 0.00) AS promedio_general
            FROM proyecto
            WHERE nota_final IS NOT NULL
            """;

    private static final List<String> RANGOS_HISTOGRAMA = List.of(
            "0-50", "51-65", "66-80", "81-90", "91-100");

    public JdbcReporteRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public List<ResumenCalificacionDTO> obtenerReporteCalificaciones() {
        return ejecutarConConexion("Error al consultar reporte de calificaciones", conexion -> {
            List<ResumenCalificacionDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_REPORTE_CALIFICACIONES);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearResumenCalificacion(rs));
                }
            }
            return resultados;
        });
    }

    @Override
    public List<CargaTutorDTO> obtenerReporteTutores() {
        return ejecutarConConexion("Error al consultar reporte de carga de tutores", conexion -> {
            List<CargaTutorDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_REPORTE_TUTORES);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearCargaTutor(rs));
                }
            }
            return resultados;
        });
    }

    @Override
    public List<ControlFechaEntregaDTO> obtenerReporteFechasEntregas() {
        return ejecutarConConexion("Error al consultar reporte de fechas de entregas", conexion -> {
            List<ControlFechaEntregaDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_REPORTE_FECHAS_ENTREGAS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearControlFechaEntrega(rs));
                }
            }
            return resultados;
        });
    }

    @Override
    public List<ResumenTrazabilidadDTO> obtenerReporteTrazabilidad(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros de trazabilidad debe ser mayor que cero.");
        }
        return ejecutarConConexion("Error al consultar reporte de trazabilidad", conexion -> {
            List<ResumenTrazabilidadDTO> resultados = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_REPORTE_TRAZABILIDAD)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        resultados.add(mapearResumenTrazabilidad(rs));
                    }
                }
            }
            return resultados;
        });
    }

    @Override
    public String obtenerInfoSistemaBd() {
        return ejecutarConConexion("Error al consultar información del sistema de base de datos", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INFO_SISTEMA_BD);
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "Sin información disponible del servidor de base de datos.";
                }
                String version = rs.getString("version_bd");
                String baseDatos = rs.getString("base_datos");
                String usuario = rs.getString("usuario_actual");
                long idConexion = rs.getLong("id_conexion");
                Timestamp fechaServidor = rs.getTimestamp("fecha_servidor");
                String fechaFormateada = fechaServidor != null
                        ? fechaServidor.toLocalDateTime().format(FORMATO_FECHA_SERVIDOR)
                        : "N/D";
                return String.format(
                        "MySQL %s | BD: %s | Usuario: %s | Conexión #%d | Servidor: %s",
                        version, baseDatos, usuario, idConexion, fechaFormateada);
            }
        });
    }

    @Override
    public Map<String, Integer> contarProyectosPorEstado() {
        return ejecutarConConexion("Error al contar proyectos agrupados por estado", conexion -> {
            Map<String, Integer> conteos = new LinkedHashMap<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_PROYECTOS_POR_ESTADO);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    conteos.put(rs.getString("estado"), rs.getInt("total"));
                }
            }
            return conteos;
        });
    }

    @Override
    public Map<String, Integer> obtenerDistribucionNotasHistograma() {
        return ejecutarConConexion("Error al consultar distribución de notas para el histograma", conexion -> {
            Map<String, Integer> distribucion = new LinkedHashMap<>();
            for (String rango : RANGOS_HISTOGRAMA) {
                distribucion.put(rango, 0);
            }
            try (PreparedStatement ps = conexion.prepareStatement(SQL_HISTOGRAMA_NOTAS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String rango = rs.getString("rango");
                    int total = rs.getInt("total");
                    distribucion.merge(rango, total, Integer::sum);
                }
            }
            return distribucion;
        });
    }

    @Override
    public BigDecimal obtenerPromedioGeneralNotas() {
        return ejecutarConConexion("Error al consultar el promedio general de notas finales", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_PROMEDIO_GENERAL_NOTAS);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal promedio = rs.getBigDecimal("promedio_general");
                    return promedio != null ? promedio : BigDecimal.ZERO;
                }
                return BigDecimal.ZERO;
            }
        });
    }

    private static ResumenCalificacionDTO mapearResumenCalificacion(ResultSet rs) throws SQLException {
        return new ResumenCalificacionDTO(
                rs.getInt("id_proyecto"),
                rs.getString("codigo_proyecto"),
                rs.getString("titulo"),
                rs.getString("carrera"),
                rs.getString("modalidad"),
                rs.getString("area_tematica"),
                rs.getString("estudiantes"),
                rs.getInt("cantidad_evaluaciones"),
                rs.getBigDecimal("promedio_evaluaciones"),
                rs.getBigDecimal("nota_minima"),
                rs.getBigDecimal("nota_maxima"),
                rs.getBigDecimal("nota_final"),
                rs.getString("estado"),
                rs.getString("resultado_academico"));
    }

    private static CargaTutorDTO mapearCargaTutor(ResultSet rs) throws SQLException {
        return new CargaTutorDTO(
                rs.getInt("id_docente"),
                rs.getString("nombre_docente"),
                rs.getString("grado_academico"),
                rs.getString("especialidad_principal"),
                rs.getInt("proyectos_como_tutor"),
                rs.getInt("proyectos_como_jurado"),
                rs.getInt("total_asignaciones"),
                rs.getBigDecimal("promedio_notas_tutorados"),
                rs.getString("nivel_carga"));
    }

    private static ControlFechaEntregaDTO mapearControlFechaEntrega(ResultSet rs) throws SQLException {
        return new ControlFechaEntregaDTO(
                rs.getInt("id_entrega"),
                rs.getString("codigo_proyecto"),
                rs.getString("titulo_proyecto"),
                rs.getInt("numero_fase"),
                rs.getString("tipo_entrega"),
                obtenerLocalDate(rs, "fecha_programada"),
                obtenerLocalDate(rs, "fecha_entrega_real"),
                obtenerIntegerNullable(rs, "dias_diferencia"),
                rs.getString("estado_entrega"),
                rs.getString("clasificacion_puntualidad"),
                rs.getInt("cantidad_documentos"));
    }

    private static ResumenTrazabilidadDTO mapearResumenTrazabilidad(ResultSet rs) throws SQLException {
        return new ResumenTrazabilidadDTO(
                rs.getLong("id_auditoria"),
                rs.getString("codigo_proyecto"),
                rs.getString("titulo_proyecto"),
                rs.getString("estado_actual"),
                rs.getString("tipo_evento"),
                rs.getString("detalle"),
                rs.getString("usuario_bd"),
                obtenerLocalDateTime(rs, "fecha_evento"));
    }
}
