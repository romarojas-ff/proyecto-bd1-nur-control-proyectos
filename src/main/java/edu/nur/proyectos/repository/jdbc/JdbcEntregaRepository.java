package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Documento;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.model.enums.TipoEntrega;
import edu.nur.proyectos.repository.EntregaRepository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link EntregaRepository} para entregas programadas y
 * documentos versionados adjuntos.
 */
public class JdbcEntregaRepository extends BaseJdbcRepository implements EntregaRepository {

    private static final String SQL_INSERTAR_ENTREGA = """
            INSERT INTO entrega (
                id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
                fecha_programada, fecha_entrega_real, estado, observaciones
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_BUSCAR_POR_ID = """
            SELECT id_entrega, id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
                   fecha_programada, fecha_entrega_real, estado, observaciones
            FROM entrega
            WHERE id_entrega = ?
            """;

    private static final String SQL_LISTAR_POR_PROYECTO = """
            SELECT id_entrega, id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
                   fecha_programada, fecha_entrega_real, estado, observaciones
            FROM entrega
            WHERE id_proyecto = ?
            ORDER BY numero_fase ASC, id_entrega ASC
            """;

    private static final String SQL_REGISTRAR_ENTREGA_REAL = """
            UPDATE entrega
            SET fecha_entrega_real = ?, estado = ?, observaciones = ?
            WHERE id_entrega = ?
            """;

    private static final String SQL_INSERTAR_DOCUMENTO = """
            INSERT INTO documento (
                id_entrega, nombre_archivo, ruta_almacenamiento, formato,
                version, tamano_kb, fecha_subida
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_DOCUMENTOS_POR_ENTREGA = """
            SELECT id_documento, id_entrega, nombre_archivo, ruta_almacenamiento,
                   formato, version, tamano_kb, fecha_subida
            FROM documento
            WHERE id_entrega = ?
            ORDER BY version ASC, id_documento ASC
            """;

    public JdbcEntregaRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Entrega guardar(Entrega entrega) {
        Objects.requireNonNull(entrega, "La entrega a persistir no puede ser nula.");
        return ejecutarConConexion("Error al guardar entrega", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(
                    SQL_INSERTAR_ENTREGA, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, entrega.getIdProyecto());
                ps.setInt(2, entrega.getNumeroFase());
                ps.setString(3, entrega.getTipoEntrega().name());
                ps.setString(4, entrega.getTituloEntrega());
                ps.setDate(5, Date.valueOf(entrega.getFechaProgramada()));
                asignarDateNullable(ps, 6, entrega.getFechaEntregaReal());
                ps.setString(7, entrega.getEstado().name());
                asignarStringNullable(ps, 8, entrega.getObservaciones());
                ps.executeUpdate();
                entrega.setId(obtenerClaveGenerada(ps, "entrega"));
                return entrega;
            }
        });
    }

    @Override
    public Optional<Entrega> buscarPorId(int id) {
        return ejecutarConConexion("Error al buscar entrega con ID " + id, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearEntrega(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Entrega> listarPorProyecto(int idProyecto) {
        return ejecutarConConexion("Error al listar entregas del proyecto ID " + idProyecto, conexion -> {
            List<Entrega> entregas = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_POR_PROYECTO)) {
                ps.setInt(1, idProyecto);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        entregas.add(mapearEntrega(rs));
                    }
                }
            }
            return entregas;
        });
    }

    @Override
    public void registrarEntregaReal(int idEntrega, LocalDate fechaReal, EstadoEntrega estado, String observaciones) {
        Objects.requireNonNull(estado, "El estado de la entrega no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al registrar entrega real para la entrega ID " + idEntrega,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_REGISTRAR_ENTREGA_REAL)) {
                        asignarDateNullable(ps, 1, fechaReal);
                        ps.setString(2, estado.name());
                        asignarStringNullable(ps, 3, observaciones);
                        ps.setInt(4, idEntrega);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Entrega", idEntrega);
                        }
                    }
                });
    }

    @Override
    public Documento guardarDocumento(Documento documento) {
        Objects.requireNonNull(documento, "El documento a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar documento de entrega", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(
                    SQL_INSERTAR_DOCUMENTO, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, documento.getIdEntrega());
                ps.setString(2, documento.getNombreArchivo());
                ps.setString(3, documento.getRutaAlmacenamiento());
                ps.setString(4, documento.getFormato());
                ps.setInt(5, documento.getVersion());
                ps.setInt(6, documento.getTamanoKb());
                ps.setTimestamp(7, Timestamp.valueOf(documento.getFechaSubida()));
                ps.executeUpdate();
                documento.setId(obtenerClaveGenerada(ps, "documento"));
                return documento;
            }
        });
    }

    @Override
    public List<Documento> listarDocumentosPorEntrega(int idEntrega) {
        return ejecutarConConexion("Error al listar documentos de la entrega ID " + idEntrega, conexion -> {
            List<Documento> documentos = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_DOCUMENTOS_POR_ENTREGA)) {
                ps.setInt(1, idEntrega);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        documentos.add(mapearDocumento(rs));
                    }
                }
            }
            return documentos;
        });
    }

    private static Entrega mapearEntrega(ResultSet rs) throws SQLException {
        return new Entrega(
                rs.getInt("id_entrega"),
                rs.getInt("id_proyecto"),
                rs.getInt("numero_fase"),
                TipoEntrega.valueOf(rs.getString("tipo_entrega")),
                rs.getString("titulo_entrega"),
                obtenerLocalDate(rs, "fecha_programada"),
                obtenerLocalDate(rs, "fecha_entrega_real"),
                EstadoEntrega.valueOf(rs.getString("estado")),
                rs.getString("observaciones"));
    }

    private static Documento mapearDocumento(ResultSet rs) throws SQLException {
        return new Documento(
                rs.getInt("id_documento"),
                rs.getInt("id_entrega"),
                rs.getString("nombre_archivo"),
                rs.getString("ruta_almacenamiento"),
                rs.getString("formato"),
                rs.getInt("version"),
                rs.getInt("tamano_kb"),
                obtenerLocalDateTime(rs, "fecha_subida"));
    }
}
