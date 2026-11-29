-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 03_consultas_reportes.sql
-- DESCRIPCIÓN: Vistas analíticas oficiales consumidas por la capa JDBC,
--              jerarquía recursiva (WITH RECURSIVE), consultas agregadas,
--              funciones condicionales, fechas, sistema y subconsultas.
--              100% compatible con sql_mode = ONLY_FULL_GROUP_BY.
-- =============================================================================

USE control_proyectos_academicos;

-- =============================================================================
-- 1. VISTAS OFICIALES DE REPORTES (CONTRATO EXACTO CON CAPA JAVA JDBC)
-- =============================================================================

-- 1.1 Reporte integral de calificaciones y resultado académico por proyecto
--     Usa subconsultas derivadas independientes para evitar multiplicación
--     cartesiana entre proyecto_estudiante y evaluacion.
CREATE OR REPLACE VIEW vw_reporte_calificaciones AS
SELECT
    p.id_proyecto,
    p.codigo_proyecto,
    p.titulo,
    c.nombre AS carrera,
    m.nombre AS modalidad,
    a.nombre AS area_tematica,
    COALESCE(est.lista_estudiantes, 'SIN ESTUDIANTES') AS estudiantes,
    COALESCE(ev.cantidad_evaluaciones, 0) AS cantidad_evaluaciones,
    ROUND(COALESCE(ev.promedio_evaluaciones, 0.00), 2) AS promedio_evaluaciones,
    ev.nota_minima,
    ev.nota_maxima,
    p.nota_final,
    p.estado,
    CASE
        WHEN p.estado = 'ANULADO' THEN 'ANULADO'
        WHEN p.nota_final IS NULL THEN 'PENDIENTE_CALIFICACION'
        WHEN p.nota_final >= 90.00 THEN 'APROBADO_CON_DISTINCION'
        WHEN p.nota_final >= m.nota_minima_aprobacion THEN 'APROBADO'
        ELSE 'REPROBADO'
    END AS resultado_academico
FROM proyecto p
INNER JOIN carrera c
    ON c.id_carrera = p.id_carrera
INNER JOIN modalidad_graduacion m
    ON m.id_modalidad = p.id_modalidad
INNER JOIN area_tematica a
    ON a.id_area = p.id_area
LEFT JOIN (
    SELECT
        pe.id_proyecto,
        GROUP_CONCAT(
            DISTINCT CONCAT(e.apellidos, ', ', e.nombres)
            ORDER BY e.apellidos, e.nombres
            SEPARATOR ' | '
        ) AS lista_estudiantes
    FROM proyecto_estudiante pe
    INNER JOIN estudiante e
        ON e.id_estudiante = pe.id_estudiante
    GROUP BY pe.id_proyecto
) est
    ON est.id_proyecto = p.id_proyecto
LEFT JOIN (
    SELECT
        en.id_proyecto,
        COUNT(ev_in.id_evaluacion) AS cantidad_evaluaciones,
        AVG(ev_in.nota_obtenida) AS promedio_evaluaciones,
        MIN(ev_in.nota_obtenida) AS nota_minima,
        MAX(ev_in.nota_obtenida) AS nota_maxima
    FROM entrega en
    INNER JOIN evaluacion ev_in
        ON ev_in.id_entrega = en.id_entrega
    GROUP BY en.id_proyecto
) ev
    ON ev.id_proyecto = p.id_proyecto;

-- 1.2 Reporte de carga académica de docentes (tutores y miembros de jurado)
CREATE OR REPLACE VIEW vw_reporte_tutores_carga AS
SELECT
    d.id_docente,
    CONCAT(d.apellidos, ', ', d.nombres) AS nombre_docente,
    d.grado_academico,
    d.especialidad_principal,
    COALESCE(asig.proyectos_como_tutor, 0) AS proyectos_como_tutor,
    COALESCE(asig.proyectos_como_jurado, 0) AS proyectos_como_jurado,
    COALESCE(asig.total_asignaciones, 0) AS total_asignaciones,
    ROUND(asig.promedio_notas_tutorados, 2) AS promedio_notas_tutorados,
    CASE
        WHEN COALESCE(asig.total_asignaciones, 0) = 0 THEN 'SIN_CARGA'
        WHEN COALESCE(asig.total_asignaciones, 0) <= 2 THEN 'CARGA_BAJA'
        WHEN COALESCE(asig.total_asignaciones, 0) <= 4 THEN 'CARGA_MEDIA'
        ELSE 'CARGA_ALTA'
    END AS nivel_carga
FROM docente d
LEFT JOIN (
    SELECT
        pdr.id_docente,
        COUNT(DISTINCT CASE WHEN r.codigo IN ('TUTOR', 'CO_TUTOR') THEN pdr.id_proyecto END) AS proyectos_como_tutor,
        COUNT(DISTINCT CASE WHEN r.es_jurado = 1 THEN pdr.id_proyecto END) AS proyectos_como_jurado,
        COUNT(pdr.id_proyecto) AS total_asignaciones,
        AVG(CASE WHEN r.codigo IN ('TUTOR', 'CO_TUTOR') THEN p.nota_final END) AS promedio_notas_tutorados
    FROM proyecto_docente_rol pdr
    INNER JOIN rol_academico r
        ON r.id_rol = pdr.id_rol
    INNER JOIN proyecto p
        ON p.id_proyecto = pdr.id_proyecto
    WHERE pdr.activo = 1
    GROUP BY pdr.id_docente
) asig
    ON asig.id_docente = d.id_docente;

-- 1.3 Reporte de puntualidad, fechas de entrega y documentos versionados
CREATE OR REPLACE VIEW vw_reporte_fechas_entregas AS
SELECT
    en.id_entrega,
    p.codigo_proyecto,
    p.titulo AS titulo_proyecto,
    en.numero_fase,
    en.tipo_entrega,
    en.fecha_programada,
    en.fecha_entrega_real,
    CASE
        WHEN en.fecha_entrega_real IS NOT NULL
            THEN DATEDIFF(en.fecha_entrega_real, en.fecha_programada)
        ELSE DATEDIFF(CURDATE(), en.fecha_programada)
    END AS dias_diferencia,
    en.estado AS estado_entrega,
    CASE
        WHEN en.fecha_entrega_real IS NOT NULL AND en.fecha_entrega_real < en.fecha_programada
            THEN 'ANTICIPADA'
        WHEN en.fecha_entrega_real IS NOT NULL AND en.fecha_entrega_real = en.fecha_programada
            THEN 'A_TIEMPO'
        WHEN en.fecha_entrega_real IS NOT NULL AND en.fecha_entrega_real > en.fecha_programada
            THEN 'CON_RETRASO'
        WHEN en.fecha_entrega_real IS NULL AND CURDATE() > en.fecha_programada
            THEN 'VENCIDA'
        ELSE 'PENDIENTE_EN_PLAZO'
    END AS clasificacion_puntualidad,
    COALESCE(doc.cantidad_documentos, 0) AS cantidad_documentos
FROM entrega en
INNER JOIN proyecto p
    ON p.id_proyecto = en.id_proyecto
LEFT JOIN (
    SELECT
        d_in.id_entrega,
        COUNT(d_in.id_documento) AS cantidad_documentos
    FROM documento d_in
    GROUP BY d_in.id_entrega
) doc
    ON doc.id_entrega = en.id_entrega;

-- 1.4 Vista de trazabilidad y auditoría cronológica de proyectos
CREATE OR REPLACE VIEW vw_trazabilidad_proyectos AS
SELECT
    au.id_auditoria,
    p.codigo_proyecto,
    p.titulo AS titulo_proyecto,
    p.estado AS estado_actual,
    au.tipo_evento,
    au.detalle,
    au.usuario_bd,
    au.fecha_evento
FROM auditoria_proyecto au
INNER JOIN proyecto p
    ON p.id_proyecto = au.id_proyecto;

-- 1.5 Vista contable de estado de cuenta y solvencia para defensa por proyecto
--     Separa agregaciones de estudiantes y obligaciones para evitar producto cartesiano.
CREATE OR REPLACE VIEW vw_estado_cuenta_proyectos AS
SELECT
    p.id_proyecto,
    p.codigo_proyecto,
    p.titulo AS titulo_proyecto,
    m.nombre AS modalidad,
    m.arancel_base_titulacion AS arancel_base,
    COALESCE(est.lista_estudiantes, 'SIN ESTUDIANTES') AS estudiantes,
    ROUND(COALESCE(fin.total_obligaciones, 0.00), 2) AS total_obligaciones,
    ROUND(COALESCE(fin.total_pagado, 0.00), 2) AS total_pagado,
    ROUND(COALESCE(fin.saldo_pendiente, 0.00), 2) AS saldo_pendiente,
    CASE
        WHEN COALESCE(fin.saldo_obligatorio_defensa, 0.00) = 0.00
            THEN 'SOLVENTE_PARA_DEFENSA'
        ELSE 'CON_DEUDA_PENDIENTE'
    END AS estado_solvencia
FROM proyecto p
INNER JOIN modalidad_graduacion m
    ON m.id_modalidad = p.id_modalidad
LEFT JOIN (
    SELECT
        pe.id_proyecto,
        GROUP_CONCAT(
            DISTINCT CONCAT(e.apellidos, ', ', e.nombres)
            ORDER BY e.apellidos, e.nombres
            SEPARATOR ' | '
        ) AS lista_estudiantes
    FROM proyecto_estudiante pe
    INNER JOIN estudiante e
        ON e.id_estudiante = pe.id_estudiante
    GROUP BY pe.id_proyecto
) est
    ON est.id_proyecto = p.id_proyecto
LEFT JOIN (
    SELECT
        ob.id_proyecto,
        SUM(CASE WHEN ob.estado_pago <> 'ANULADO' THEN ob.monto_total ELSE 0.00 END) AS total_obligaciones,
        SUM(ob.monto_pagado) AS total_pagado,
        SUM(CASE WHEN ob.estado_pago NOT IN ('ANULADO', 'EXONERADO') THEN ob.saldo_pendiente ELSE 0.00 END) AS saldo_pendiente,
        SUM(
            CASE
                WHEN cc.obligatorio_para_defensa = 1
                 AND ob.estado_pago NOT IN ('ANULADO', 'EXONERADO')
                    THEN ob.saldo_pendiente
                ELSE 0.00
            END
        ) AS saldo_obligatorio_defensa
    FROM obligacion_pago ob
    INNER JOIN concepto_contable cc
        ON cc.id_concepto = ob.id_concepto
    GROUP BY ob.id_proyecto
) fin
    ON fin.id_proyecto = p.id_proyecto;

-- 1.6 Vista contable ejecutiva: recaudación, saldos por cobrar y balance neto por modalidad y gestión
CREATE OR REPLACE VIEW vw_resumen_contable_modalidad AS
SELECT
    m.nombre AS modalidad,
    p.gestion,
    COUNT(p.id_proyecto) AS total_proyectos,
    ROUND(COALESCE(SUM(ob_proy.total_aranceles), 0.00), 2) AS total_aranceles,
    ROUND(COALESCE(SUM(ob_proy.total_recaudado), 0.00), 2) AS total_recaudado,
    ROUND(COALESCE(SUM(ob_proy.saldo_por_cobrar), 0.00), 2) AS saldo_por_cobrar,
    ROUND(COALESCE(SUM(eg_proy.total_egresos_jurados), 0.00), 2) AS total_egresos_jurados,
    ROUND(
        COALESCE(SUM(ob_proy.total_recaudado), 0.00)
        - COALESCE(SUM(eg_proy.total_egresos_jurados), 0.00),
        2
    ) AS balance_neto
FROM proyecto p
INNER JOIN modalidad_graduacion m
    ON m.id_modalidad = p.id_modalidad
LEFT JOIN (
    SELECT
        ob.id_proyecto,
        SUM(CASE WHEN ob.estado_pago <> 'ANULADO' THEN ob.monto_total ELSE 0.00 END) AS total_aranceles,
        SUM(ob.monto_pagado) AS total_recaudado,
        SUM(CASE WHEN ob.estado_pago NOT IN ('ANULADO', 'EXONERADO') THEN ob.saldo_pendiente ELSE 0.00 END) AS saldo_por_cobrar
    FROM obligacion_pago ob
    GROUP BY ob.id_proyecto
) ob_proy
    ON ob_proy.id_proyecto = p.id_proyecto
LEFT JOIN (
    SELECT
        mc.id_proyecto,
        SUM(CASE WHEN mc.tipo_movimiento = 'EGRESO' THEN mc.haber ELSE 0.00 END) AS total_egresos_jurados
    FROM movimiento_contable mc
    GROUP BY mc.id_proyecto
) eg_proy
    ON eg_proy.id_proyecto = p.id_proyecto
GROUP BY m.id_modalidad, m.nombre, p.gestion;

-- =============================================================================
-- 2. CONSULTAS DE VERIFICACIÓN SOBRE LAS 6 VISTAS PRINCIPALES
-- =============================================================================

SELECT * FROM vw_reporte_calificaciones ORDER BY id_proyecto;

SELECT * FROM vw_reporte_tutores_carga ORDER BY total_asignaciones DESC, nombre_docente;

SELECT * FROM vw_reporte_fechas_entregas ORDER BY codigo_proyecto, numero_fase;

SELECT * FROM vw_trazabilidad_proyectos ORDER BY fecha_evento DESC, id_auditoria DESC;

SELECT * FROM vw_estado_cuenta_proyectos ORDER BY id_proyecto;

SELECT * FROM vw_resumen_contable_modalidad ORDER BY gestion, modalidad;

-- =============================================================================
-- 3. CONSULTA JERÁRQUICA RECURSIVA (WITH RECURSIVE) SOBRE ÁREAS TEMÁTICAS
-- =============================================================================

WITH RECURSIVE jerarquia_areas AS (
    SELECT
        a.id_area,
        a.id_area_padre,
        a.codigo,
        a.nombre,
        a.nivel,
        CAST(a.nombre AS CHAR(500)) AS ruta_jerarquica
    FROM area_tematica a
    WHERE a.id_area_padre IS NULL

    UNION ALL

    SELECT
        hijo.id_area,
        hijo.id_area_padre,
        hijo.codigo,
        hijo.nombre,
        hijo.nivel,
        CONCAT(padre.ruta_jerarquica, ' > ', hijo.nombre) AS ruta_jerarquica
    FROM area_tematica hijo
    INNER JOIN jerarquia_areas padre
        ON hijo.id_area_padre = padre.id_area
)
SELECT
    ja.id_area,
    ja.codigo,
    ja.nivel,
    ja.ruta_jerarquica,
    COUNT(p.id_proyecto) AS proyectos_asociados
FROM jerarquia_areas ja
LEFT JOIN proyecto p
    ON p.id_area = ja.id_area
GROUP BY ja.id_area, ja.codigo, ja.nivel, ja.ruta_jerarquica
ORDER BY ja.ruta_jerarquica;

-- =============================================================================
-- 4. FUNCIONES AGREGADAS Y AGRUPADAS (GROUP BY, HAVING, COUNT, AVG, MIN, MAX, SUM)
-- =============================================================================

-- 4.1 Estadísticas de proyectos y notas por facultad y carrera
SELECT
    f.nombre AS facultad,
    c.nombre AS carrera,
    COUNT(p.id_proyecto) AS total_proyectos,
    COUNT(p.nota_final) AS proyectos_calificados,
    ROUND(AVG(p.nota_final), 2) AS promedio_nota_final,
    MIN(p.nota_final) AS nota_minima,
    MAX(p.nota_final) AS nota_maxima
FROM facultad f
INNER JOIN carrera c
    ON c.id_facultad = f.id_facultad
LEFT JOIN proyecto p
    ON p.id_carrera = c.id_carrera
GROUP BY f.id_facultad, f.nombre, c.id_carrera, c.nombre
HAVING COUNT(p.id_proyecto) >= 1
ORDER BY total_proyectos DESC, promedio_nota_final DESC;

-- 4.2 Volumen documental (SUM de tamaño en KB) por proyecto con más de 2 documentos
SELECT
    p.codigo_proyecto,
    p.titulo,
    COUNT(doc.id_documento) AS total_documentos,
    SUM(doc.tamano_kb) AS tamano_total_kb,
    ROUND(SUM(doc.tamano_kb) / 1024, 2) AS tamano_total_mb,
    MAX(doc.version) AS maxima_version_alcanzada
FROM proyecto p
INNER JOIN entrega en
    ON en.id_proyecto = p.id_proyecto
INNER JOIN documento doc
    ON doc.id_entrega = en.id_entrega
GROUP BY p.id_proyecto, p.codigo_proyecto, p.titulo
HAVING COUNT(doc.id_documento) >= 2
ORDER BY tamano_total_kb DESC;

-- =============================================================================
-- 5. FUNCIONES CONDICIONALES (CASE WHEN, IF, COALESCE, IFNULL)
-- =============================================================================

-- 5.1 Semáforo ejecutivo de proyectos y clasificación de modalidad/nota
SELECT
    p.codigo_proyecto,
    p.titulo,
    m.nombre AS modalidad,
    p.estado,
    IFNULL(CAST(p.nota_final AS CHAR), 'Sin calificar') AS nota_visible,
    COALESCE(DATE_FORMAT(p.fecha_defensa, '%d/%m/%Y'), 'Por programar') AS fecha_defensa_fmt,
    IF(p.estado IN ('APROBADO', 'REPROBADO', 'ANULADO'), 'CERRADO', 'ACTIVO') AS situacion_ciclo,
    CASE
        WHEN p.estado = 'APROBADO' THEN 'VERDE - CONCLUIDO'
        WHEN p.estado = 'DEFENSA_PROGRAMADA' THEN 'AZUL - LISTO PARA DEFENSA'
        WHEN p.estado IN ('EN_DESARROLLO', 'EN_REVISION', 'PROPUESTO') THEN 'AMARILLO - EN CURSO'
        ELSE 'ROJO - OBSERVADO O ANULADO'
    END AS semaforo_gestion
FROM proyecto p
INNER JOIN modalidad_graduacion m
    ON m.id_modalidad = p.id_modalidad
ORDER BY p.id_proyecto;

-- 5.2 Perfil de docentes con clasificación condicional interno/externo
SELECT
    d.id_docente,
    CONCAT(d.apellidos, ', ', d.nombres) AS docente,
    d.grado_academico,
    IF(d.es_externo = 1, 'EXTERNO', 'PLANTA_NUR') AS tipo_vinculacion,
    COALESCE(d.telefono, 'NO_REGISTRADO') AS telefono_contacto,
    IF(d.activo = 1, 'HABILITADO', 'INACTIVO') AS estado_docente
FROM docente d
ORDER BY tipo_vinculacion, docente;

-- =============================================================================
-- 6. FUNCIONES DE FECHAS (CURDATE, NOW, DATEDIFF, TIMESTAMPDIFF, DATE_ADD, DATE_FORMAT)
-- =============================================================================

SELECT
    p.codigo_proyecto,
    p.estado,
    DATE_FORMAT(p.fecha_inicio, '%d/%m/%Y') AS inicio_fmt,
    DATE_FORMAT(p.fecha_limite, '%d/%m/%Y') AS limite_fmt,
    DATE_FORMAT(DATE_ADD(p.fecha_limite, INTERVAL 30 DAY), '%d/%m/%Y') AS prorroga_maxima_30d,
    DATEDIFF(p.fecha_limite, p.fecha_inicio) AS duracion_planificada_dias,
    TIMESTAMPDIFF(MONTH, p.fecha_inicio, p.fecha_limite) AS duracion_planificada_meses,
    DATEDIFF(p.fecha_limite, CURDATE()) AS dias_restantes_hoy,
    DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s') AS fecha_consulta_servidor
FROM proyecto p
ORDER BY p.fecha_limite ASC;

-- =============================================================================
-- 7. FUNCIONES DE SISTEMA (VERSION, DATABASE, CURRENT_USER, USER, CONNECTION_ID)
-- =============================================================================

SELECT
    VERSION() AS version_mysql,
    DATABASE() AS base_datos_activa,
    CURRENT_USER() AS cuenta_efectiva_privilegios,
    USER() AS usuario_conectado,
    CONNECTION_ID() AS id_conexion_sesion,
    NOW() AS timestamp_servidor;

-- =============================================================================
-- 8. SUBCONSULTAS (ESCALARES, CORRELACIONADAS, IN, EXISTS / NOT EXISTS)
-- =============================================================================

-- 8.1 Subconsulta escalar: proyectos con nota final superior al promedio general
SELECT
    p.codigo_proyecto,
    p.titulo,
    p.nota_final,
    ROUND((SELECT AVG(p2.nota_final) FROM proyecto p2 WHERE p2.nota_final IS NOT NULL), 2) AS promedio_general
FROM proyecto p
WHERE p.nota_final > (
    SELECT AVG(p2.nota_final)
    FROM proyecto p2
    WHERE p2.nota_final IS NOT NULL
)
ORDER BY p.nota_final DESC;

-- 8.2 Subconsulta correlacionada: entregas que requirieron más de una versión de documento
SELECT
    p.codigo_proyecto,
    en.numero_fase,
    en.tipo_entrega,
    en.estado,
    (
        SELECT COUNT(*)
        FROM documento doc
        WHERE doc.id_entrega = en.id_entrega
    ) AS versiones_subidas
FROM entrega en
INNER JOIN proyecto p
    ON p.id_proyecto = en.id_proyecto
WHERE (
    SELECT COUNT(*)
    FROM documento doc
    WHERE doc.id_entrega = en.id_entrega
) > 1
ORDER BY versiones_subidas DESC, p.codigo_proyecto;

-- 8.3 Subconsulta con IN: docentes asignados como jurado en proyectos de la Facultad de Ingeniería
SELECT
    d.id_docente,
    CONCAT(d.apellidos, ', ', d.nombres) AS nombre_docente,
    d.grado_academico,
    d.especialidad_principal
FROM docente d
WHERE d.id_docente IN (
    SELECT pdr.id_docente
    FROM proyecto_docente_rol pdr
    INNER JOIN rol_academico r
        ON r.id_rol = pdr.id_rol
    INNER JOIN proyecto p
        ON p.id_proyecto = pdr.id_proyecto
    INNER JOIN carrera c
        ON c.id_carrera = p.id_carrera
    INNER JOIN facultad f
        ON f.id_facultad = c.id_facultad
    WHERE r.es_jurado = 1
      AND f.codigo = 'FING'
)
ORDER BY nombre_docente;

-- 8.4 Subconsulta con NOT EXISTS: estudiantes activos que aún no tienen proyecto asignado
SELECT
    e.id_estudiante,
    e.codigo_registro,
    CONCAT(e.apellidos, ', ', e.nombres) AS estudiante,
    c.nombre AS carrera,
    e.semestre_actual
FROM estudiante e
INNER JOIN carrera c
    ON c.id_carrera = e.id_carrera
WHERE e.activo = 1
  AND NOT EXISTS (
      SELECT 1
      FROM proyecto_estudiante pe
      WHERE pe.id_estudiante = e.id_estudiante
  )
ORDER BY e.apellidos, e.nombres;

-- 8.5 Subconsulta con EXISTS: proyectos que ya registran al menos una evaluación
SELECT
    p.codigo_proyecto,
    p.titulo,
    p.estado,
    p.nota_final
FROM proyecto p
WHERE EXISTS (
    SELECT 1
    FROM entrega en
    INNER JOIN evaluacion ev
        ON ev.id_entrega = en.id_entrega
    WHERE en.id_proyecto = p.id_proyecto
)
ORDER BY p.codigo_proyecto;
