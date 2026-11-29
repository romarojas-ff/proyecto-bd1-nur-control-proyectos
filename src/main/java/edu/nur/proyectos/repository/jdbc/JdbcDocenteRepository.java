package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.repository.DocenteRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link DocenteRepository}.
 */
public class JdbcDocenteRepository extends BaseJdbcRepository implements DocenteRepository {

    private static final String SQL_INSERTAR = """
            INSERT INTO docente (
                ci, nombres, apellidos, email, telefono,
                grado_academico, especialidad_principal, es_externo, activo
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_BUSCAR_POR_ID = """
            SELECT id_docente, ci, nombres, apellidos, email, telefono,
                   grado_academico, especialidad_principal, es_externo, activo
            FROM docente
            WHERE id_docente = ?
            """;

    private static final String SQL_LISTAR_TODOS = """
            SELECT id_docente, ci, nombres, apellidos, email, telefono,
                   grado_academico, especialidad_principal, es_externo, activo
            FROM docente
            ORDER BY apellidos ASC, nombres ASC, id_docente ASC
            """;

    private static final String SQL_LISTAR_POR_PROYECTO = """
            SELECT DISTINCT d.id_docente, d.ci, d.nombres, d.apellidos, d.email, d.telefono,
                            d.grado_academico, d.especialidad_principal, d.es_externo, d.activo
            FROM docente d
            INNER JOIN proyecto_docente_rol pdr ON pdr.id_docente = d.id_docente
            WHERE pdr.id_proyecto = ? AND pdr.activo = 1
            ORDER BY d.apellidos ASC, d.nombres ASC, d.id_docente ASC
            """;

    private static final String SQL_SELECT_BASE = """
            SELECT id_docente, ci, nombres, apellidos, email, telefono,
                   grado_academico, especialidad_principal, es_externo, activo
            FROM docente
            """;

    private static final String SQL_FILTRO_BUSQUEDA = """
            WHERE ci LIKE ? OR nombres LIKE ? OR apellidos LIKE ? OR especialidad_principal LIKE ?
            """;

    private static final String SQL_ORDEN_PAGINADO = """
            ORDER BY apellidos ASC, nombres ASC, id_docente ASC
            LIMIT ? OFFSET ?
            """;

    private static final String SQL_CONTAR_TOTAL = "SELECT COUNT(*) FROM docente";

    private static final String SQL_ACTUALIZAR = """
            UPDATE docente
            SET ci = ?, nombres = ?, apellidos = ?, email = ?, telefono = ?,
                grado_academico = ?, especialidad_principal = ?, es_externo = ?, activo = ?
            WHERE id_docente = ?
            """;

    private static final String SQL_DESACTIVAR = """
            UPDATE docente
            SET activo = 0
            WHERE id_docente = ?
            """;

    public JdbcDocenteRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Docente guardar(Docente docente) {
        Objects.requireNonNull(docente, "El docente a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar docente", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, docente.getCi());
                ps.setString(2, docente.getNombres());
                ps.setString(3, docente.getApellidos());
                ps.setString(4, docente.getEmail());
                asignarStringNullable(ps, 5, docente.getTelefono());
                ps.setString(6, docente.getGradoAcademico());
                ps.setString(7, docente.getEspecialidadPrincipal());
                ps.setBoolean(8, docente.isExterno());
                ps.setBoolean(9, docente.isActivo());
                ps.executeUpdate();
                docente.setId(obtenerClaveGenerada(ps, "docente"));
                return docente;
            }
        });
    }

    @Override
    public Optional<Docente> buscarPorId(int id) {
        return ejecutarConConexion("Error al buscar docente con ID " + id, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearDocente(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Docente> listarTodos() {
        return ejecutarConConexion("Error al listar todos los docentes", conexion -> {
            List<Docente> docentes = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_TODOS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    docentes.add(mapearDocente(rs));
                }
            }
            return docentes;
        });
    }

    @Override
    public List<Docente> listarPorProyecto(int idProyecto) {
        return ejecutarConConexion("Error al listar docentes del proyecto ID " + idProyecto, conexion -> {
            List<Docente> docentes = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_POR_PROYECTO)) {
                ps.setInt(1, idProyecto);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        docentes.add(mapearDocente(rs));
                    }
                }
            }
            return docentes;
        });
    }

    @Override
    public PaginaResultadoDTO<Docente> listarPaginado(String filtro, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        int offset = (paginaSegura - 1) * tamanoSeguro;
        String termino = filtro == null ? "" : filtro.trim();
        boolean tieneFiltro = !termino.isEmpty();

        String sqlConteo = tieneFiltro
                ? SQL_CONTAR_TOTAL + " " + SQL_FILTRO_BUSQUEDA
                : SQL_CONTAR_TOTAL;
        String sqlPagina = tieneFiltro
                ? SQL_SELECT_BASE + " " + SQL_FILTRO_BUSQUEDA + " " + SQL_ORDEN_PAGINADO
                : SQL_SELECT_BASE + " " + SQL_ORDEN_PAGINADO;

        return ejecutarConConexion("Error al listar docentes paginados", conexion -> {
            int totalRegistros;
            try (PreparedStatement psConteo = conexion.prepareStatement(sqlConteo)) {
                if (tieneFiltro) {
                    enlazarFiltroDocente(psConteo, "%" + termino + "%");
                }
                try (ResultSet rs = psConteo.executeQuery()) {
                    totalRegistros = rs.next() ? rs.getInt(1) : 0;
                }
            }

            if (totalRegistros == 0) {
                return new PaginaResultadoDTO<>(List.of(), paginaSegura, tamanoSeguro, 0);
            }

            List<Docente> docentes = new ArrayList<>();
            try (PreparedStatement psPagina = conexion.prepareStatement(sqlPagina)) {
                int indice = 1;
                if (tieneFiltro) {
                    indice = enlazarFiltroDocente(psPagina, "%" + termino + "%");
                }
                psPagina.setInt(indice, tamanoSeguro);
                psPagina.setInt(indice + 1, offset);
                try (ResultSet rs = psPagina.executeQuery()) {
                    while (rs.next()) {
                        docentes.add(mapearDocente(rs));
                    }
                }
            }
            return new PaginaResultadoDTO<>(docentes, paginaSegura, tamanoSeguro, totalRegistros);
        });
    }

    @Override
    public int contarTotal() {
        return ejecutarConConexion("Error al contar total de docentes", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_TOTAL);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    @Override
    public void actualizar(Docente docente) {
        Objects.requireNonNull(docente, "El docente a actualizar no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al actualizar docente ID " + docente.getId(),
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                        ps.setString(1, docente.getCi());
                        ps.setString(2, docente.getNombres());
                        ps.setString(3, docente.getApellidos());
                        ps.setString(4, docente.getEmail());
                        asignarStringNullable(ps, 5, docente.getTelefono());
                        ps.setString(6, docente.getGradoAcademico());
                        ps.setString(7, docente.getEspecialidadPrincipal());
                        ps.setBoolean(8, docente.isExterno());
                        ps.setBoolean(9, docente.isActivo());
                        ps.setInt(10, docente.getId());
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Docente", docente.getId());
                        }
                    }
                });
    }

    @Override
    public void desactivar(int idDocente) {
        ejecutarActualizacionConConexion(
                "Error al desactivar docente ID " + idDocente,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_DESACTIVAR)) {
                        ps.setInt(1, idDocente);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Docente", idDocente);
                        }
                    }
                });
    }

    private static int enlazarFiltroDocente(PreparedStatement ps, String patron) throws SQLException {
        ps.setString(1, patron);
        ps.setString(2, patron);
        ps.setString(3, patron);
        ps.setString(4, patron);
        return 5;
    }

    private static Docente mapearDocente(ResultSet rs) throws SQLException {
        return new Docente(
                rs.getInt("id_docente"),
                rs.getString("ci"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("email"),
                rs.getString("telefono"),
                rs.getBoolean("activo"),
                rs.getString("grado_academico"),
                rs.getString("especialidad_principal"),
                rs.getBoolean("es_externo"));
    }
}
