package edu.nur.proyectos.repository.jdbc;

import edu.nur.proyectos.model.Evaluacion;
import edu.nur.proyectos.repository.EvaluacionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implementación JDBC de {@link EvaluacionRepository} para el registro de calificaciones
 * y el cálculo del promedio ponderado o simple de un proyecto académico.
 */
public class JdbcEvaluacionRepository extends BaseJdbcRepository implements EvaluacionRepository {

    private static final BigDecimal CERO_ESCALADO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private static final String SQL_INSERTAR = """
            INSERT INTO evaluacion (
                id_entrega, id_docente, nota_obtenida, porcentaje_ponderacion,
                comentarios, fecha_evaluacion
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_POR_ENTREGA = """
            SELECT id_evaluacion, id_entrega, id_docente, nota_obtenida,
                   porcentaje_ponderacion, comentarios, fecha_evaluacion
            FROM evaluacion
            WHERE id_entrega = ?
            ORDER BY fecha_evaluacion DESC, id_evaluacion DESC
            """;

    private static final String SQL_LISTAR_POR_PROYECTO = """
            SELECT ev.id_evaluacion, ev.id_entrega, ev.id_docente, ev.nota_obtenida,
                   ev.porcentaje_ponderacion, ev.comentarios, ev.fecha_evaluacion
            FROM evaluacion ev
            INNER JOIN entrega en ON en.id_entrega = ev.id_entrega
            WHERE en.id_proyecto = ?
            ORDER BY en.numero_fase ASC, ev.fecha_evaluacion DESC, ev.id_evaluacion DESC
            """;

    private static final String SQL_CALCULAR_PROMEDIO_PROYECTO = """
            SELECT COALESCE(
                       CASE
                           WHEN SUM(ev.porcentaje_ponderacion) > 0
                               THEN ROUND(SUM(ev.nota_obtenida * ev.porcentaje_ponderacion) / SUM(ev.porcentaje_ponderacion), 2)
                           ELSE ROUND(AVG(ev.nota_obtenida), 2)
                       END,
                       0.00
                   ) AS promedio_proyecto
            FROM evaluacion ev
            INNER JOIN entrega en ON en.id_entrega = ev.id_entrega
            WHERE en.id_proyecto = ?
            """;

    public JdbcEvaluacionRepository(JdbcTransactionManager transactionManager) {
        super(transactionManager);
    }

    @Override
    public Evaluacion guardar(Evaluacion evaluacion) {
        Objects.requireNonNull(evaluacion, "La evaluación a persistir no puede ser nula.");
        return ejecutarConConexion("Error al guardar evaluación", conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, evaluacion.getIdEntrega());
                ps.setInt(2, evaluacion.getIdDocente());
                ps.setBigDecimal(3, evaluacion.getNotaObtenida());
                ps.setBigDecimal(4, evaluacion.getPorcentajePonderacion());
                asignarStringNullable(ps, 5, evaluacion.getComentarios());
                ps.setTimestamp(6, Timestamp.valueOf(evaluacion.getFechaEvaluacion()));
                ps.executeUpdate();
                evaluacion.setId(obtenerClaveGenerada(ps, "evaluación"));
                return evaluacion;
            }
        });
    }

    @Override
    public List<Evaluacion> listarPorEntrega(int idEntrega) {
        return ejecutarConConexion("Error al listar evaluaciones de la entrega ID " + idEntrega, conexion -> {
            List<Evaluacion> evaluaciones = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_POR_ENTREGA)) {
                ps.setInt(1, idEntrega);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        evaluaciones.add(mapearEvaluacion(rs));
                    }
                }
            }
            return evaluaciones;
        });
    }

    @Override
    public List<Evaluacion> listarPorProyecto(int idProyecto) {
        return ejecutarConConexion("Error al listar evaluaciones del proyecto ID " + idProyecto, conexion -> {
            List<Evaluacion> evaluaciones = new ArrayList<>();
            try (PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR_POR_PROYECTO)) {
                ps.setInt(1, idProyecto);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        evaluaciones.add(mapearEvaluacion(rs));
                    }
                }
            }
            return evaluaciones;
        });
    }

    @Override
    public BigDecimal calcularPromedioProyecto(int idProyecto) {
        return ejecutarConConexion("Error al calcular el promedio del proyecto ID " + idProyecto, conexion -> {
            try (PreparedStatement ps = conexion.prepareStatement(SQL_CALCULAR_PROMEDIO_PROYECTO)) {
                ps.setInt(1, idProyecto);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal promedio = rs.getBigDecimal("promedio_proyecto");
                        return promedio != null ? promedio : CERO_ESCALADO;
                    }
                    return CERO_ESCALADO;
                }
            }
        });
    }

    private static Evaluacion mapearEvaluacion(ResultSet rs) throws SQLException {
        return new Evaluacion(
                rs.getInt("id_evaluacion"),
                rs.getInt("id_entrega"),
                rs.getInt("id_docente"),
                rs.getBigDecimal("nota_obtenida"),
                rs.getBigDecimal("porcentaje_ponderacion"),
                rs.getString("comentarios"),
                obtenerLocalDateTime(rs, "fecha_evaluacion"));
    }
}
