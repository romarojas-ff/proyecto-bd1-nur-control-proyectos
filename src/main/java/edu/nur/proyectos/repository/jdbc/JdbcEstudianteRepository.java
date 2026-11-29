package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.repository.EstudianteRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link EstudianteRepository}.
 */
public class JdbcEstudianteRepository extends BaseJdbcRepository implements EstudianteRepository {

    private static final String SQL_INSERTAR = """
            INSERT INTO estudiante (
                ci, codigo_registro, nombres, apellidos, email, telefono,
                id_carrera, semestre_actual, activo
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_BUSCAR_POR_ID = """
            SELECT id_estudiante, ci, codigo_registro, nombres, apellidos, email,
                   telefono, id_carrera, semestre_actual, activo
            FROM estudiante
            WHERE id_estudiante = ?
            """;

    private static final String SQL_LISTAR_TODOS = """
            SELECT id_estudiante, ci, codigo_registro, nombres, apellidos, email,
                   telefono, id_carrera, semestre_actual, activo
            FROM estudiante
            ORDER BY apellidos ASC, nombres ASC, id_estudiante ASC
            """;

    private static final String SQL_LISTAR_POR_PROYECTO = """
            SELECT e.id_estudiante, e.ci, e.codigo_registro, e.nombres, e.apellidos, e.email,
                   e.telefono, e.id_carrera, e.semestre_actual, e.activo
            FROM estudiante e
            INNER JOIN proyecto_estudiante pe ON pe.id_estudiante = e.id_estudiante
            WHERE pe.id_proyecto = ?
            ORDER BY e.apellidos ASC, e.nombres ASC, e.id_estudiante ASC
            """;

    private static final String SQL_SELECT_BASE = """
            SELECT id_estudiante, ci, codigo_registro, nombres, apellidos, email,
                   telefono, id_carrera, semestre_actual, activo
            FROM estudiante
            """;

    private static final String SQL_FILTRO_BUSQUEDA = """
            WHERE ci LIKE ? OR codigo_registro LIKE ? OR nombres LIKE ? OR apellidos LIKE ?
            """;

    private static final String SQL_ORDEN_PAGINADO = """
            ORDER BY apellidos ASC, nombres ASC, id_estudiante ASC
            LIMIT ? OFFSET ?
            """;

    private static final String SQL_CONTAR_TOTAL = "SELECT COUNT(*) FROM estudiante";

    private static final String SQL_ACTUALIZAR = """
            UPDATE estudiante
            SET ci = ?, codigo_registro = ?, nombres = ?, apellidos = ?, email = ?,
                telefono = ?, id_carrera = ?, semestre_actual = ?, activo = ?
            WHERE id_estudiante = ?
            """;

    private static final String SQL_DESACTIVAR = """
            UPDATE estudiante
            SET activo = 0
            WHERE id_estudiante = ?
            """;

    public JdbcEstudianteRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Estudiante guardar(Estudiante estudiante) {
        Objects.requireNonNull(estudiante, "El estudiante a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar estudiante", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, estudiante.getCi());
                ps.setString(2, estudiante.getCodigoRegistro());
                ps.setString(3, estudiante.getNombres());
                ps.setString(4, estudiante.getApellidos());
                ps.setString(5, estudiante.getEmail());
                asignarStringNullable(ps, 6, estudiante.getTelefono());
                ps.setInt(7, estudiante.getIdCarrera());
                ps.setInt(8, estudiante.getSemestreActual());
                ps.setBoolean(9, estudiante.isActivo());
                ps.executeUpdate();
                estudiante.setId(obtenerClaveGenerada(ps, "estudiante"));
                return estudiante;
            }
        });
    }

    @Override
    public Optional<Estudiante> buscarPorId(int id) {
        return ejecutarConConexion("Error al buscar estudiante con ID " + id, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearEstudiante(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Estudiante> listarTodos() {
        return ejecutarConConexion("Error al listar todos los estudiantes", conexion -> {
            List<Estudiante> estudiantes = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_TODOS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(mapearEstudiante(rs));
                }
            }
            return estudiantes;
        });
    }

    @Override
    public List<Estudiante> listarPorProyecto(int idProyecto) {
        return ejecutarConConexion("Error al listar estudiantes del proyecto ID " + idProyecto, conexion -> {
            List<Estudiante> estudiantes = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_POR_PROYECTO)) {
                ps.setInt(1, idProyecto);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        estudiantes.add(mapearEstudiante(rs));
                    }
                }
            }
            return estudiantes;
        });
    }

    @Override
    public PaginaResultadoDTO<Estudiante> listarPaginado(String filtro, int pagina, int tamanoPagina) {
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

        return ejecutarConConexion("Error al listar estudiantes paginados", conexion -> {
            int totalRegistros;
            try (PreparedStatement psConteo = conexion.prepareStatement(sqlConteo)) {
                if (tieneFiltro) {
                    enlazarFiltroEstudiante(psConteo, "%" + termino + "%");
                }
                try (ResultSet rs = psConteo.executeQuery()) {
                    totalRegistros = rs.next() ? rs.getInt(1) : 0;
                }
            }

            if (totalRegistros == 0) {
                return new PaginaResultadoDTO<>(List.of(), paginaSegura, tamanoSeguro, 0);
            }

            List<Estudiante> estudiantes = new ArrayList<>();
            try (PreparedStatement psPagina = conexion.prepareStatement(sqlPagina)) {
                int indice = 1;
                if (tieneFiltro) {
                    indice = enlazarFiltroEstudiante(psPagina, "%" + termino + "%");
                }
                psPagina.setInt(indice, tamanoSeguro);
                psPagina.setInt(indice + 1, offset);
                try (ResultSet rs = psPagina.executeQuery()) {
                    while (rs.next()) {
                        estudiantes.add(mapearEstudiante(rs));
                    }
                }
            }
            return new PaginaResultadoDTO<>(estudiantes, paginaSegura, tamanoSeguro, totalRegistros);
        });
    }

    @Override
    public int contarTotal() {
        return ejecutarConConexion("Error al contar total de estudiantes", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_TOTAL);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    @Override
    public void actualizar(Estudiante estudiante) {
        Objects.requireNonNull(estudiante, "El estudiante a actualizar no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al actualizar estudiante ID " + estudiante.getId(),
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                        ps.setString(1, estudiante.getCi());
                        ps.setString(2, estudiante.getCodigoRegistro());
                        ps.setString(3, estudiante.getNombres());
                        ps.setString(4, estudiante.getApellidos());
                        ps.setString(5, estudiante.getEmail());
                        asignarStringNullable(ps, 6, estudiante.getTelefono());
                        ps.setInt(7, estudiante.getIdCarrera());
                        ps.setInt(8, estudiante.getSemestreActual());
                        ps.setBoolean(9, estudiante.isActivo());
                        ps.setInt(10, estudiante.getId());
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Estudiante", estudiante.getId());
                        }
                    }
                });
    }

    @Override
    public void desactivar(int idEstudiante) {
        ejecutarActualizacionConConexion(
                "Error al desactivar estudiante ID " + idEstudiante,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_DESACTIVAR)) {
                        ps.setInt(1, idEstudiante);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Estudiante", idEstudiante);
                        }
                    }
                });
    }

    private static int enlazarFiltroEstudiante(PreparedStatement ps, String patron) throws SQLException {
        ps.setString(1, patron);
        ps.setString(2, patron);
        ps.setString(3, patron);
        ps.setString(4, patron);
        return 5;
    }

    private static Estudiante mapearEstudiante(ResultSet rs) throws SQLException {
        return new Estudiante(
                rs.getInt("id_estudiante"),
                rs.getString("ci"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("email"),
                rs.getString("telefono"),
                rs.getBoolean("activo"),
                rs.getString("codigo_registro"),
                rs.getInt("id_carrera"),
                rs.getInt("semestre_actual"));
    }
}
