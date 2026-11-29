package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;
import edu.nur.proyectos.repository.CatalogoRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de {@link CatalogoRepository} para consultar carreras,
 * modalidades de graduación y la jerarquía de áreas temáticas.
 */
public class JdbcCatalogoRepository extends BaseJdbcRepository implements CatalogoRepository {

    private static final String SQL_LISTAR_CARRERAS = """
            SELECT id_carrera, codigo, nombre
            FROM carrera
            ORDER BY nombre ASC, id_carrera ASC
            """;

    private static final String SQL_LISTAR_MODALIDADES = """
            SELECT id_modalidad, codigo, nombre
            FROM modalidad_graduacion
            ORDER BY id_modalidad ASC
            """;

    private static final String SQL_LISTAR_AREAS_TEMATICAS = """
            SELECT id_area, id_area_padre, codigo, nombre, descripcion, nivel
            FROM area_tematica
            ORDER BY nivel ASC, id_area ASC
            """;

    public JdbcCatalogoRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public List<CatalogoItemDTO> listarCarreras() {
        return ejecutarConConexion("Error al listar catálogo de carreras", conexion -> {
            List<CatalogoItemDTO> carreras = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_CARRERAS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    carreras.add(new CatalogoItemDTO(
                            rs.getInt("id_carrera"),
                            rs.getString("codigo"),
                            rs.getString("nombre")));
                }
            }
            return carreras;
        });
    }

    @Override
    public List<CatalogoItemDTO> listarModalidades() {
        return ejecutarConConexion("Error al listar catálogo de modalidades de graduación", conexion -> {
            List<CatalogoItemDTO> modalidades = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_MODALIDADES);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modalidades.add(new CatalogoItemDTO(
                            rs.getInt("id_modalidad"),
                            rs.getString("codigo"),
                            rs.getString("nombre")));
                }
            }
            return modalidades;
        });
    }

    @Override
    public List<AreaTematica> listarAreasTematicas() {
        return ejecutarConConexion("Error al listar catálogo de áreas temáticas", conexion -> {
            List<AreaTematica> areas = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_AREAS_TEMATICAS);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    areas.add(mapearAreaTematica(rs));
                }
            }
            return areas;
        });
    }

    private static AreaTematica mapearAreaTematica(ResultSet rs) throws SQLException {
        return new AreaTematica(
                rs.getInt("id_area"),
                obtenerIntegerNullable(rs, "id_area_padre"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getInt("nivel"));
    }
}
