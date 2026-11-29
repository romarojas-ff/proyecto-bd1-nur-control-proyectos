package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.model.UsuarioSistema;
import edu.nur.proyectos.repository.SeguridadRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link SeguridadRepository} utilizando SHA-256 con sal
 * para contraseñas, descifrado AES de datos sensibles y bitácora de accesos/consultas.
 */
public class JdbcSeguridadRepository extends BaseJdbcRepository implements SeguridadRepository {

    public static final String CLAVE_AES = "NUR_BD1_AES_2026_KEY";

    private static final String SQL_AUTENTICAR = """
            SELECT id_usuario, username, nombre_completo, rol_sistema,
                   CAST(AES_DECRYPT(ci_cifrado, ?) AS CHAR) AS ci_descifrado,
                   activo, ultimo_acceso
            FROM usuario_sistema
            WHERE username = ?
              AND activo = 1
              AND password_hash = SHA2(CONCAT(salt_seguridad, ?), 256)
            """;

    private static final String SQL_ACTUALIZAR_ULTIMO_ACCESO = """
            UPDATE usuario_sistema
            SET ultimo_acceso = NOW()
            WHERE id_usuario = ?
            """;

    private static final String SQL_REGISTRAR_LOG = """
            INSERT INTO log_acceso_consulta (
                id_usuario, usuario_app, tipo_evento, modulo, detalle_consulta, duracion_ms
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_LOGS_RECIENTES = """
            SELECT id_log, id_usuario, usuario_app, tipo_evento, modulo,
                   detalle_consulta, duracion_ms, fecha_hora
            FROM log_acceso_consulta
            ORDER BY fecha_hora DESC, id_log DESC
            LIMIT ?
            """;

    public JdbcSeguridadRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Optional<UsuarioSistema> autenticar(String username, String passwordPlano) {
        if (username == null || username.isBlank() || passwordPlano == null || passwordPlano.isBlank()) {
            return Optional.empty();
        }
        String usuarioLimpio = username.trim();
        return ejecutarConConexion("Error al autenticar usuario '" + usuarioLimpio + "'", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_AUTENTICAR)) {
                ps.setString(1, CLAVE_AES);
                ps.setString(2, usuarioLimpio);
                ps.setString(3, passwordPlano);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    int idUsuario = rs.getInt("id_usuario");
                    String nombreUsuario = rs.getString("username");
                    String nombreCompleto = rs.getString("nombre_completo");
                    String rolSistema = rs.getString("rol_sistema");
                    String ciDescifrado = rs.getString("ci_descifrado");
                    boolean activo = rs.getBoolean("activo");

                    actualizarUltimoAcceso(conexion, idUsuario);
                    return Optional.of(new UsuarioSistema(
                            idUsuario,
                            nombreUsuario,
                            nombreCompleto,
                            rolSistema,
                            ciDescifrado,
                            activo,
                            LocalDateTime.now()));
                }
            }
        });
    }

    @Override
    public void registrarLog(LogAccesoConsulta log) {
        Objects.requireNonNull(log, "El registro de log de acceso es obligatorio.");
        ejecutarActualizacionConConexion("Error al registrar log de acceso/consulta", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_REGISTRAR_LOG)) {
                if (log.getIdUsuario() == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, log.getIdUsuario());
                }
                ps.setString(2, log.getUsuarioApp());
                ps.setString(3, log.getTipoEvento());
                ps.setString(4, log.getModulo());
                ps.setString(5, log.getDetalleConsulta());
                ps.setInt(6, log.getDuracionMs());
                ps.executeUpdate();
            }
        });
    }

    @Override
    public List<LogAccesoConsulta> listarLogsRecientes(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros de log debe ser mayor que cero.");
        }
        return ejecutarConConexion("Error al consultar logs recientes de acceso y consulta", conexion -> {
            List<LogAccesoConsulta> logs = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_LOGS_RECIENTES)) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        logs.add(mapearLog(rs));
                    }
                }
            }
            return logs;
        });
    }

    private static void actualizarUltimoAcceso(Connection conexion, int idUsuario) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ULTIMO_ACCESO)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    private static LogAccesoConsulta mapearLog(ResultSet rs) throws SQLException {
        LocalDateTime fechaHora = obtenerLocalDateTime(rs, "fecha_hora");
        return new LogAccesoConsulta(
                rs.getLong("id_log"),
                obtenerIntegerNullable(rs, "id_usuario"),
                rs.getString("usuario_app"),
                rs.getString("tipo_evento"),
                rs.getString("modulo"),
                rs.getString("detalle_consulta"),
                rs.getInt("duracion_ms"),
                fechaHora != null ? fechaHora : LocalDateTime.now());
    }
}
