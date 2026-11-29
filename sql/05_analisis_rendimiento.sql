-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 05_analisis_rendimiento.sql
-- DESCRIPCIÓN: Análisis de planes de ejecución (EXPLAIN, TREE, JSON),
--              inspección de índices, estadísticas de tablas, contadores
--              SHOW STATUS y diagnóstico mediante PERFORMANCE_SCHEMA.
-- =============================================================================

USE control_proyectos_academicos;

-- =============================================================================
-- 1. PLANES DE EJECUCIÓN CON EXPLAIN (TABULAR, TREE Y JSON)
-- =============================================================================

-- 1.1 Uso del índice compuesto idx_proyecto_estado_gestion
EXPLAIN
SELECT p.id_proyecto, p.codigo_proyecto, p.titulo, p.fecha_limite, p.nota_final
FROM proyecto p
WHERE p.estado = 'APROBADO'
  AND p.gestion = '1-2026'
ORDER BY p.fecha_limite;

-- 1.2 Plan en árbol (FORMAT=TREE) para entregas filtradas por índice idx_entrega_fecha_estado
EXPLAIN FORMAT=TREE
SELECT en.id_entrega, p.codigo_proyecto, en.tipo_entrega, en.fecha_programada, en.estado
FROM entrega en
INNER JOIN proyecto p
    ON p.id_proyecto = en.id_proyecto
WHERE en.fecha_programada BETWEEN '2026-06-01' AND '2026-12-20'
  AND en.estado = 'PENDIENTE'
ORDER BY en.fecha_programada;

-- 1.3 Plan detallado en JSON (FORMAT=JSON) sobre la vista vw_reporte_calificaciones
EXPLAIN FORMAT=JSON
SELECT
    codigo_proyecto,
    titulo,
    carrera,
    estudiantes,
    promedio_evaluaciones,
    nota_final,
    resultado_academico
FROM vw_reporte_calificaciones
WHERE estado IN ('APROBADO', 'DEFENSA_PROGRAMADA');

-- 1.4 Plan de ejecución sobre la vista de carga docente
EXPLAIN FORMAT=TREE
SELECT
    nombre_docente,
    proyectos_como_tutor,
    proyectos_como_jurado,
    total_asignaciones,
    nivel_carga
FROM vw_reporte_tutores_carga
ORDER BY total_asignaciones DESC;

-- 1.5 Plan de ejecución sobre la vista de puntualidad de entregas
EXPLAIN
SELECT
    codigo_proyecto,
    tipo_entrega,
    fecha_programada,
    clasificacion_puntualidad,
    cantidad_documentos
FROM vw_reporte_fechas_entregas
WHERE clasificacion_puntualidad IN ('CON_RETRASO', 'VENCIDA');

-- 1.6 Plan de ejecución para la consulta jerárquica recursiva de áreas temáticas
EXPLAIN FORMAT=TREE
WITH RECURSIVE jerarquia_areas AS (
    SELECT id_area, id_area_padre, nombre, nivel
    FROM area_tematica
    WHERE id_area_padre IS NULL
    UNION ALL
    SELECT a.id_area, a.id_area_padre, a.nombre, a.nivel
    FROM area_tematica a
    INNER JOIN jerarquia_areas ja
        ON a.id_area_padre = ja.id_area
)
SELECT * FROM jerarquia_areas;

-- 1.7 Búsqueda paginada de estudiantes por apellido (usa idx_estudiante_busqueda a escala >= 1,000 usuarios)
EXPLAIN
SELECT e.id_estudiante, e.codigo_registro, e.apellidos, e.nombres, e.id_carrera, e.activo
FROM estudiante e
WHERE e.apellidos LIKE 'M%'
ORDER BY e.apellidos, e.nombres
LIMIT 25 OFFSET 0;

EXPLAIN FORMAT=TREE
SELECT e.id_estudiante, e.codigo_registro, e.apellidos, e.nombres, e.id_carrera, e.activo
FROM estudiante e
WHERE e.apellidos LIKE 'M%'
ORDER BY e.apellidos, e.nombres
LIMIT 25 OFFSET 0;

-- 1.8 Filtro contable de obligaciones por estado y fecha de vencimiento (usa idx_obligacion_estado_venc)
EXPLAIN
SELECT ob.id_obligacion, ob.id_proyecto, ob.id_estudiante, ob.saldo_pendiente, ob.fecha_vencimiento, ob.estado_pago
FROM obligacion_pago ob
WHERE ob.estado_pago = 'PENDIENTE'
  AND ob.fecha_vencimiento BETWEEN '2026-01-01' AND '2026-12-31'
ORDER BY ob.fecha_vencimiento ASC;

EXPLAIN FORMAT=TREE
SELECT ob.id_obligacion, ob.id_proyecto, ob.id_estudiante, ob.saldo_pendiente, ob.fecha_vencimiento, ob.estado_pago
FROM obligacion_pago ob
WHERE ob.estado_pago = 'PENDIENTE'
  AND ob.fecha_vencimiento BETWEEN '2026-01-01' AND '2026-12-31'
ORDER BY ob.fecha_vencimiento ASC;

-- 1.9 Plan de ejecución sobre la vista contable vw_estado_cuenta_proyectos
EXPLAIN
SELECT
    codigo_proyecto,
    modalidad,
    total_obligaciones,
    total_pagado,
    saldo_pendiente,
    estado_solvencia
FROM vw_estado_cuenta_proyectos
WHERE estado_solvencia = 'CON_DEUDA_PENDIENTE'
ORDER BY saldo_pendiente DESC
LIMIT 25;

EXPLAIN FORMAT=TREE
SELECT
    codigo_proyecto,
    modalidad,
    total_obligaciones,
    total_pagado,
    saldo_pendiente,
    estado_solvencia
FROM vw_estado_cuenta_proyectos
WHERE estado_solvencia = 'CON_DEUDA_PENDIENTE'
ORDER BY saldo_pendiente DESC
LIMIT 25;

-- 1.10 Plan de ejecución sobre la vista contable vw_resumen_contable_modalidad
EXPLAIN
SELECT
    modalidad,
    gestion,
    total_proyectos,
    total_aranceles,
    total_recaudado,
    saldo_por_cobrar,
    total_egresos_jurados,
    balance_neto
FROM vw_resumen_contable_modalidad
ORDER BY gestion, modalidad;

EXPLAIN FORMAT=TREE
SELECT
    modalidad,
    gestion,
    total_proyectos,
    total_aranceles,
    total_recaudado,
    saldo_por_cobrar,
    total_egresos_jurados,
    balance_neto
FROM vw_resumen_contable_modalidad
ORDER BY gestion, modalidad;

-- =============================================================================
-- 2. INSPECCIÓN DE ÍNDICES Y METADATOS DE ALMACENAMIENTO INNODB
-- =============================================================================

SHOW INDEX FROM estudiante;

SHOW INDEX FROM proyecto;

SHOW INDEX FROM entrega;

SHOW INDEX FROM evaluacion;

SHOW INDEX FROM obligacion_pago;

SHOW INDEX FROM movimiento_contable;

SHOW TABLE STATUS FROM control_proyectos_academicos;

-- =============================================================================
-- 3. MONITOREO DE CONTADORES DEL MOTOR (SHOW SESSION / GLOBAL STATUS)
-- =============================================================================

-- Contadores de lectura/escritura por índice y escaneo en la sesión actual
SHOW SESSION STATUS LIKE 'Handler%';

-- Estado de hilos activos y conexiones concurrentes del servidor
SHOW GLOBAL STATUS LIKE 'Threads%';

-- Eficiencia de caché en el InnoDB Buffer Pool
SHOW GLOBAL STATUS LIKE 'Innodb_buffer_pool_read%';

-- =============================================================================
-- 4. DIAGNÓSTICO AVANZADO CON PERFORMANCE_SCHEMA
-- =============================================================================

-- 4.1 Top 15 sentencias más costosas ejecutadas en control_proyectos_academicos
SELECT
    DIGEST_TEXT AS consulta_normalizada,
    COUNT_STAR AS ejecuciones,
    ROUND(SUM_TIMER_WAIT / 1000000000, 3) AS tiempo_total_ms,
    ROUND(AVG_TIMER_WAIT / 1000000000, 3) AS tiempo_promedio_ms,
    SUM_ROWS_EXAMINED AS filas_examinadas,
    SUM_ROWS_SENT AS filas_devueltas,
    SUM_NO_INDEX_USED AS ejecuciones_sin_indice
FROM performance_schema.events_statements_summary_by_digest
WHERE SCHEMA_NAME = 'control_proyectos_academicos'
ORDER BY SUM_TIMER_WAIT DESC
LIMIT 15;

-- 4.2 Resumen de operaciones I/O por tabla en control_proyectos_academicos
SELECT
    OBJECT_NAME AS tabla,
    COUNT_STAR AS operaciones_io_totales,
    COUNT_READ AS lecturas,
    COUNT_WRITE AS escrituras,
    ROUND(SUM_TIMER_WAIT / 1000000000, 3) AS espera_io_total_ms
FROM performance_schema.table_io_waits_summary_by_table
WHERE OBJECT_SCHEMA = 'control_proyectos_academicos'
ORDER BY SUM_TIMER_WAIT DESC;

-- 4.3 Eficiencia y uso real de cada índice definido en el esquema
SELECT
    OBJECT_NAME AS tabla,
    COALESCE(INDEX_NAME, 'FULL_TABLE_SCAN') AS indice,
    COUNT_STAR AS accesos_totales,
    COUNT_FETCH AS lecturas_fetch,
    ROUND(SUM_TIMER_WAIT / 1000000000, 3) AS tiempo_espera_ms
FROM performance_schema.table_io_waits_summary_by_index_usage
WHERE OBJECT_SCHEMA = 'control_proyectos_academicos'
ORDER BY COUNT_STAR DESC;
