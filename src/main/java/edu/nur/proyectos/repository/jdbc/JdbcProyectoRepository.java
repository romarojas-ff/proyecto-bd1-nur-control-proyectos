package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.repository.ProyectoRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ProyectoRepository} para el núcleo de proyectos
 * académicos y sus asignaciones de estudiantes y docentes.
 */
public class JdbcProyectoRepository extends BaseJdbcRepository implements ProyectoRepository {

    private static final String SQL_INSERTAR = """
            INSERT INTO proyecto (
                codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad, id_area,
                gestion, fecha_inicio, fecha_limite, fecha_defensa, estado, nota_final
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_BASE_SELECT = """
            SELECT id_proyecto, codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad,
                   id_area, gestion, fecha_inicio, fecha_limite, fecha_defensa, estado, nota_final
            FROM proyecto
            """;

    private static final String SQL_BUSCAR_POR_ID = SQL_BASE_SELECT + " WHERE id_proyecto = ?";
    private static final String SQL_BUSCAR_POR_CODIGO = SQL_BASE_SELECT + " WHERE codigo_proyecto = ?";
    private static final String SQL_LISTAR_TODOS = SQL_BASE_SELECT + " ORDER BY id_proyecto ASC";
    private static final String SQL_CONTAR_TOTAL = "SELECT COUNT(*) FROM proyecto";

    private static final String SQL_ASIGNAR_ESTUDIANTE = """
            INSERT INTO proyecto_estudiante (id_proyecto, id_estudiante)
            VALUES (?, ?)
            """;

    private static final String SQL_BUSCAR_ID_ROL_POR_CODIGO = """
            SELECT id_rol
            FROM rol_academico
            WHERE codigo = ?
            """;

    private static final String SQL_ASIGNAR_DOCENTE_ROL = """
            INSERT INTO proyecto_docente_rol (id_proyecto, id_docente, id_rol)
            VALUES (?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR_ESTADO = """
            UPDATE proyecto
            SET estado = ?
            WHERE id_proyecto = ?
            """;

    private static final String SQL_ACTUALIZAR_NOTA_FINAL = """
            UPDATE proyecto
            SET nota_final = ?
            WHERE id_proyecto = ?
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE proyecto
            SET titulo = ?, descripcion = ?, gestion = ?, fecha_limite = ?
            WHERE id_proyecto = ?
            """;

    public JdbcProyectoRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Proyecto guardar(Proyecto proyecto) {
        Objects.requireNonNull(proyecto, "El proyecto a persistir no puede ser nulo.");
        return ejecutarConConexion("Error al guardar proyecto", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, proyecto.getCodigoProyecto());
                ps.setString(2, proyecto.getTitulo());
                ps.setString(3, proyecto.getDescripcion() != null ? proyecto.getDescripcion() : "");
                ps.setInt(4, proyecto.getIdCarrera());
                ps.setInt(5, proyecto.getIdModalidad());
                ps.setInt(6, proyecto.getIdArea());
                ps.setString(7, proyecto.getGestion());
                ps.setDate(8, Date.valueOf(proyecto.getFechaInicio()));
                ps.setDate(9, Date.valueOf(proyecto.getFechaLimite()));
                asignarDateNullable(ps, 10, proyecto.getFechaDefensa());
                ps.setString(11, proyecto.getEstado().name());
                asignarBigDecimalNullable(ps, 12, proyecto.getNotaFinal());
                ps.executeUpdate();
                proyecto.setId(obtenerClaveGenerada(ps, "proyecto"));
                return proyecto;
            }
        });
    }

    @Override
    public Optional<Proyecto> buscarPorId(int id) {
        return ejecutarConConexion("Error al buscar proyecto con ID " + id, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearProyecto(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public Optional<Proyecto> buscarPorCodigo(String codigo) {
        Objects.requireNonNull(codigo, "El código del proyecto no puede ser nulo.");
        return ejecutarConConexion("Error al buscar proyecto con código " + codigo, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
                ps.setString(1, codigo.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearProyecto(rs));
                    }
                    return Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Proyecto> listarTodos() {
        return ejecutarConConexion("Error al listar todos los proyectos", conexion -> {
            List<Proyecto> proyectos = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_TODOS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    proyectos.add(mapearProyecto(rs));
                }
            }
            return proyectos;
        });
    }

    @Override
    public void asignarEstudiante(int idProyecto, int idEstudiante) {
        ejecutarActualizacionConConexion(
                "Error al asignar estudiante ID " + idEstudiante + " al proyecto ID " + idProyecto,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ASIGNAR_ESTUDIANTE)) {
                        ps.setInt(1, idProyecto);
                        ps.setInt(2, idEstudiante);
                        ps.executeUpdate();
                    }
                });
    }

    @Override
    public void asignarDocenteConRol(int idProyecto, int idDocente, RolAcademico rol) {
        Objects.requireNonNull(rol, "El rol académico no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al asignar docente ID " + idDocente + " con rol " + rol.name() + " al proyecto ID " + idProyecto,
                conexion -> {
                    int idRol = resolverIdRol(conexion, rol);
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ASIGNAR_DOCENTE_ROL)) {
                        ps.setInt(1, idProyecto);
                        ps.setInt(2, idDocente);
                        ps.setInt(3, idRol);
                        ps.executeUpdate();
                    }
                });
    }

    @Override
    public void actualizarEstado(int idProyecto, EstadoProyecto nuevoEstado) {
        Objects.requireNonNull(nuevoEstado, "El nuevo estado del proyecto no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al actualizar el estado del proyecto ID " + idProyecto,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
                        ps.setString(1, nuevoEstado.name());
                        ps.setInt(2, idProyecto);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Proyecto", idProyecto);
                        }
                    }
                });
    }

    @Override
    public void actualizarNotaFinal(int idProyecto, BigDecimal notaFinal) {
        ejecutarActualizacionConConexion(
                "Error al actualizar la nota final del proyecto ID " + idProyecto,
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR_NOTA_FINAL)) {
                        asignarBigDecimalNullable(ps, 1, notaFinal);
                        ps.setInt(2, idProyecto);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Proyecto", idProyecto);
                        }
                    }
                });
    }

    @Override
    public void actualizar(Proyecto proyecto) {
        Objects.requireNonNull(proyecto, "El proyecto a actualizar no puede ser nulo.");
        ejecutarActualizacionConConexion(
                "Error al actualizar el proyecto ID " + proyecto.getId(),
                conexion -> {
                    try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                        ps.setString(1, proyecto.getTitulo());
                        ps.setString(2, proyecto.getDescripcion() != null ? proyecto.getDescripcion() : "");
                        ps.setString(3, proyecto.getGestion());
                        ps.setDate(4, Date.valueOf(proyecto.getFechaLimite()));
                        ps.setInt(5, proyecto.getId());
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new EntidadNoEncontradaException("Proyecto", proyecto.getId());
                        }
                    }
                });
    }

    @Override
    public PaginaResultadoDTO<Proyecto> listarPaginado(
            String filtro, EstadoProyecto estado, int pagina, int tamanoPagina) {
        int paginaSegura = Math.max(1, pagina);
        int tamanoSeguro = Math.max(1, tamanoPagina);
        int offset = (paginaSegura - 1) * tamanoSeguro;
        String termino = filtro == null ? "" : filtro.trim();
        String clausulaWhere = construirWhereProyectos(termino, estado);

        String sqlConteo = SQL_CONTAR_TOTAL + clausulaWhere;
        String sqlPagina = SQL_BASE_SELECT
                + clausulaWhere
                + " ORDER BY id_proyecto DESC LIMIT ? OFFSET ?";

        return ejecutarConConexion("Error al listar proyectos paginados", conexion -> {
            int totalRegistros;
            try (PreparedStatement psConteo = conexion.prepareStatement(sqlConteo)) {
                enlazarParametrosProyectos(psConteo, termino, estado);
                try (ResultSet rs = psConteo.executeQuery()) {
                    totalRegistros = rs.next() ? rs.getInt(1) : 0;
                }
            }

            if (totalRegistros == 0) {
                return new PaginaResultadoDTO<>(List.of(), paginaSegura, tamanoSeguro, 0);
            }

            List<Proyecto> proyectos = new ArrayList<>();
            try (PreparedStatement psPagina = conexion.prepareStatement(sqlPagina)) {
                int siguienteIndice = enlazarParametrosProyectos(psPagina, termino, estado);
                psPagina.setInt(siguienteIndice, tamanoSeguro);
                psPagina.setInt(siguienteIndice + 1, offset);
                try (ResultSet rs = psPagina.executeQuery()) {
                    while (rs.next()) {
                        proyectos.add(mapearProyecto(rs));
                    }
                }
            }
            return new PaginaResultadoDTO<>(proyectos, paginaSegura, tamanoSeguro, totalRegistros);
        });
    }

    @Override
    public int contarTotal() {
        return ejecutarConConexion("Error al contar total de proyectos", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_TOTAL);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        });
    }

    private static String construirWhereProyectos(String termino, EstadoProyecto estado) {
        List<String> condiciones = new ArrayList<>();
        if (estado != null) {
            condiciones.add("estado = ?");
        }
        if (!termino.isEmpty()) {
            condiciones.add("(codigo_proyecto LIKE ? OR titulo LIKE ? OR gestion LIKE ?)");
        }
        if (condiciones.isEmpty()) {
            return "";
        }
        return " WHERE " + String.join(" AND ", condiciones);
    }

    private static int enlazarParametrosProyectos(
            PreparedStatement ps, String termino, EstadoProyecto estado) throws SQLException {
        int indice = 1;
        if (estado != null) {
            ps.setString(indice++, estado.name());
        }
        if (!termino.isEmpty()) {
            String patron = "%" + termino + "%";
            ps.setString(indice++, patron);
            ps.setString(indice++, patron);
            ps.setString(indice++, patron);
        }
        return indice;
    }

    private static int resolverIdRol(Connection conexion, RolAcademico rol) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR_ID_ROL_POR_CODIGO)) {
            ps.setString(1, rol.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_rol");
                }
            }
        }
        throw new EntidadNoEncontradaException("Rol académico", rol.name());
    }

    private static Proyecto mapearProyecto(ResultSet rs) throws SQLException {
        return new Proyecto(
                rs.getInt("id_proyecto"),
                rs.getString("codigo_proyecto"),
                rs.getString("titulo"),
                rs.getString("descripcion"),
                rs.getInt("id_carrera"),
                rs.getInt("id_modalidad"),
                rs.getInt("id_area"),
                rs.getString("gestion"),
                obtenerLocalDate(rs, "fecha_inicio"),
                obtenerLocalDate(rs, "fecha_limite"),
                obtenerLocalDate(rs, "fecha_defensa"),
                EstadoProyecto.valueOf(rs.getString("estado")),
                rs.getBigDecimal("nota_final"));
    }
}
