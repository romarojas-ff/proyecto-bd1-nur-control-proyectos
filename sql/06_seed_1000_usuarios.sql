-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 06_seed_1000_usuarios.sql
-- DESCRIPCIÓN: Carga masiva idempotente y transaccional para pruebas de escala
--              con >= 1,000 usuarios reales:
--                - 900 estudiantes adicionales (EST000001..EST000900)
--                - 120 docentes adicionales (DOC000001..DOC000120, ~20% externos)
--                - 200 proyectos adicionales (PRY-2026-101..PRY-2026-300) con
--                  asignación de estudiante, tutor, obligaciones de titulación
--                  y defensa, pagos realistas (~60% pagados, ~25% parciales,
--                  ~15% pendientes) y asientos en movimiento_contable.
-- =============================================================================

USE control_proyectos_academicos;

DROP PROCEDURE IF EXISTS sp_poblar_mil_usuarios;

DELIMITER //

CREATE PROCEDURE sp_poblar_mil_usuarios()
BEGIN
    DECLARE i                  INT DEFAULT 1;
    DECLARE k                  INT DEFAULT 1;
    DECLARE v_ci               VARCHAR(20);
    DECLARE v_cod_reg          VARCHAR(25);
    DECLARE v_nombre_1         VARCHAR(40);
    DECLARE v_nombre_2         VARCHAR(40);
    DECLARE v_apellido_1       VARCHAR(40);
    DECLARE v_apellido_2       VARCHAR(40);
    DECLARE v_email            VARCHAR(120);
    DECLARE v_telefono         VARCHAR(25);
    DECLARE v_id_carrera       INT;
    DECLARE v_semestre         TINYINT;
    DECLARE v_activo           TINYINT(1);
    DECLARE v_grado            VARCHAR(60);
    DECLARE v_especialidad     VARCHAR(120);
    DECLARE v_es_externo       TINYINT(1);

    -- Variables para generación de proyectos y registros contables
    DECLARE v_id_rol_tutor     INT;
    DECLARE v_id_conc_tramite  INT;
    DECLARE v_id_conc_defensa  INT;
    DECLARE v_monto_defensa    DECIMAL(10,2);
    DECLARE v_cod_proy         VARCHAR(30);
    DECLARE v_id_proyecto      INT;
    DECLARE v_id_modalidad     INT;
    DECLARE v_id_area          INT;
    DECLARE v_arancel_base     DECIMAL(10,2);
    DECLARE v_gestion          VARCHAR(15);
    DECLARE v_fecha_inicio     DATE;
    DECLARE v_fecha_limite     DATE;
    DECLARE v_fecha_defensa    DATE;
    DECLARE v_estado_proy      VARCHAR(25);
    DECLARE v_nota_final       DECIMAL(5,2);
    DECLARE v_id_estudiante    INT;
    DECLARE v_id_docente_tutor INT;
    DECLARE v_id_docente_ext   INT;
    DECLARE v_id_obligacion    INT;
    DECLARE v_id_pago          INT;
    DECLARE v_mod_pago         INT;
    DECLARE v_metodo           VARCHAR(20);
    DECLARE v_monto_parcial    DECIMAL(10,2);
    DECLARE v_recibo_tramite   VARCHAR(35);
    DECLARE v_recibo_defensa   VARCHAR(35);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- -------------------------------------------------------------------------
    -- 1. GENERACIÓN DE 900 ESTUDIANTES (EST000001 .. EST000900)
    -- -------------------------------------------------------------------------
    START TRANSACTION;

    SET i = 1;
    WHILE i <= 900 DO
        SET v_ci = CONCAT('EST', LPAD(i, 6, '0'));
        SET v_cod_reg = CONCAT('NUR-2026-', LPAD(1000 + i, 4, '0'));

        SET v_nombre_1 = ELT(((i - 1) MOD 20) + 1,
            'Alejandro', 'Valeria', 'Mateo', 'Camila', 'Santiago',
            'Sofía', 'Diego', 'Luciana', 'Sebastián', 'Daniela',
            'Nicolás', 'Romina', 'Gabriel', 'Andrea', 'Fernando',
            'Mariana', 'Rodrigo', 'Paola', 'Andrés', 'Natalia'
        );

        SET v_nombre_2 = ELT(((i - 1) MOD 13) + 1,
            'José', 'María', 'Luis', 'Belén', 'Carlos',
            'Elena', 'David', 'Alejandra', 'Miguel', 'Isabel',
            'Eduardo', 'Patricia', 'Ignacio'
        );

        SET v_apellido_1 = ELT(((i - 1) MOD 23) + 1,
            'Mendoza', 'Morales', 'Melgar', 'Méndez', 'Montero',
            'Saucedo', 'Justiniano', 'Chávez', 'Añez', 'Paredes',
            'Peña', 'Terceros', 'Vargas', 'Banegas', 'Salvatierra',
            'Roca', 'Vaca', 'Gutiérrez', 'Ribera', 'Cuéllar',
            'Medina', 'Flores', 'Castedo'
        );

        SET v_apellido_2 = ELT(((i - 1) MOD 19) + 1,
            'Roca', 'Ortiz', 'Serrate', 'Barba', 'Aguilera',
            'Durán', 'Antelo', 'Landívar', 'Parada', 'Bowles',
            'Zambrana', 'Suárez', 'Rojas', 'Torrez', 'Zeballos',
            'Velasco', 'Ardaya', 'Guzmán', 'Lozano'
        );

        SET v_email = CONCAT('est', LPAD(i, 4, '0'), '@nur.edu');
        SET v_telefono = CONCAT('7', LPAD(1000000 + i * 73, 7, '0'));
        SET v_id_carrera = ((i - 1) MOD 6) + 1;
        SET v_semestre = 7 + (i MOD 3);
        SET v_activo = IF(i MOD 25 = 0, 0, 1);

        INSERT IGNORE INTO estudiante (
            ci, codigo_registro, nombres, apellidos, email, telefono,
            id_carrera, semestre_actual, activo, fecha_registro
        )
        VALUES (
            v_ci,
            v_cod_reg,
            CONCAT(v_nombre_1, ' ', v_nombre_2),
            CONCAT(v_apellido_1, ' ', v_apellido_2),
            v_email,
            v_telefono,
            v_id_carrera,
            v_semestre,
            v_activo,
            DATE_ADD('2026-01-10 08:00:00', INTERVAL i MINUTE)
        );

        SET i = i + 1;
    END WHILE;

    COMMIT;

    -- -------------------------------------------------------------------------
    -- 2. GENERACIÓN DE 120 DOCENTES (DOC000001 .. DOC000120, ~20% EXTERNOS)
    -- -------------------------------------------------------------------------
    START TRANSACTION;

    SET i = 1;
    WHILE i <= 120 DO
        SET v_ci = CONCAT('DOC', LPAD(i, 6, '0'));

        SET v_nombre_1 = ELT(((i - 1) MOD 16) + 1,
            'Carlos', 'María', 'Roberto', 'Patricia', 'Héctor',
            'Claudia', 'Fernando', 'Silvia', 'Javier', 'Verónica',
            'Mauricio', 'Lorena', 'Óscar', 'Beatriz', 'Ricardo', 'Jimena'
        );

        SET v_nombre_2 = ELT(((i - 1) MOD 11) + 1,
            'Alberto', 'Fernanda', 'Enrique', 'Elena', 'Mauricio',
            'Andrea', 'Javier', 'Raquel', 'Antonio', 'Cecilia', 'Eduardo'
        );

        SET v_apellido_1 = ELT(((i - 1) MOD 19) + 1,
            'Rojas', 'Torrez', 'Zeballos', 'Velasco', 'Ardaya',
            'Suárez', 'Guzmán', 'Lozano', 'Montenegro', 'Mercado',
            'Molina', 'Pereira', 'Salazar', 'Quintana', 'Villarroel',
            'Céspedes', 'Camacho', 'Ibarra', 'Paz'
        );

        SET v_apellido_2 = ELT(((i - 1) MOD 17) + 1,
            'Santistevan', 'Barba', 'Aguilera', 'Durán', 'Antelo',
            'Landívar', 'Parada', 'Bowles', 'Claure', 'Vásquez',
            'Soria', 'Vega', 'Hurtado', 'Caballero', 'Choque',
            'Romero', 'Delgado'
        );

        SET v_es_externo = IF(i MOD 5 = 0, 1, 0);
        SET v_email = CONCAT(
            'doc', LPAD(i, 4, '0'),
            IF(v_es_externo = 1, '.ext@consultor.bo', '@nur.edu')
        );
        SET v_telefono = CONCAT('6', LPAD(2000000 + i * 97, 7, '0'));

        SET v_grado = ELT(((i - 1) MOD 6) + 1,
            'M.Sc. en Ingeniería de Software',
            'Ph.D. en Ciencias de la Computación',
            'M.Sc. en Ingeniería Industrial',
            'MBA en Finanzas Corporativas',
            'Mgr. en Derecho Corporativo y Digital',
            'M.Sc. en Metodología de la Investigación'
        );

        SET v_especialidad = ELT(((i - 1) MOD 6) + 1,
            'Arquitectura de Software y Bases de Datos',
            'Inteligencia Artificial y Ciencia de Datos',
            'Logística y Cadena de Suministro 4.0',
            'Finanzas Corporativas y Evaluación de Proyectos',
            'Derecho Digital y Cumplimiento Normativo',
            'Intervención Psicosocial y Gestión Organizacional'
        );

        INSERT IGNORE INTO docente (
            ci, nombres, apellidos, email, telefono, grado_academico,
            especialidad_principal, es_externo, activo, fecha_registro
        )
        VALUES (
            v_ci,
            CONCAT(v_nombre_1, ' ', v_nombre_2),
            CONCAT(v_apellido_1, ' ', v_apellido_2),
            v_email,
            v_telefono,
            v_grado,
            v_especialidad,
            v_es_externo,
            1,
            DATE_ADD('2026-01-05 08:00:00', INTERVAL i MINUTE)
        );

        SET i = i + 1;
    END WHILE;

    COMMIT;

    -- -------------------------------------------------------------------------
    -- 3. GENERACIÓN DE 200 PROYECTOS (PRY-2026-101 .. PRY-2026-300) + CONTABILIDAD
    --    Distribución contable: 60% PAGADOS, 25% PARCIALES, 15% PENDIENTES
    -- -------------------------------------------------------------------------
    SELECT id_rol INTO v_id_rol_tutor
      FROM rol_academico
     WHERE codigo = 'TUTOR'
     LIMIT 1;

    SELECT id_concepto INTO v_id_conc_tramite
      FROM concepto_contable
     WHERE codigo = 'TRAM_TITULACION'
     LIMIT 1;

    SELECT id_concepto, monto_estandar
      INTO v_id_conc_defensa, v_monto_defensa
      FROM concepto_contable
     WHERE codigo = 'DER_DEFENSA'
     LIMIT 1;

    START TRANSACTION;

    SET k = 1;
    WHILE k <= 200 DO
        SET v_cod_proy = CONCAT('PRY-2026-', LPAD(100 + k, 3, '0'));
        SET v_id_proyecto = NULL;

        SELECT MAX(id_proyecto)
          INTO v_id_proyecto
          FROM proyecto
         WHERE codigo_proyecto = v_cod_proy;

        IF v_id_proyecto IS NULL THEN
            SET v_id_carrera   = ((k - 1) MOD 6) + 1;
            SET v_id_modalidad = ((k - 1) MOD 4) + 1;
            SET v_id_area      = ((k - 1) MOD 12) + 1;
            SET v_gestion      = IF(k <= 100, '1-2026', '2-2026');
            SET v_fecha_inicio = IF(
                k <= 100,
                DATE_ADD('2026-02-01', INTERVAL (k MOD 25) DAY),
                DATE_ADD('2026-07-20', INTERVAL (k MOD 25) DAY)
            );
            SET v_fecha_limite = DATE_ADD(v_fecha_inicio, INTERVAL 150 DAY);

            SELECT arancel_base_titulacion
              INTO v_arancel_base
              FROM modalidad_graduacion
             WHERE id_modalidad = v_id_modalidad;

            -- Distribución realista de estado académico según cohorte y solvencia
            -- Garantiza ~72 APROBADO y ~18 REPROBADO con notas en los 5 intervalos
            -- del Histograma de Calificaciones (0-50, 51-65, 66-80, 81-90, 91-100)
            SET v_mod_pago = k MOD 20;

            IF v_mod_pago BETWEEN 1 AND 12 THEN
                -- 60% con obligaciones totalmente pagadas (proyectos defendidos o listos para defensa)
                IF k <= 146 THEN
                    SET v_estado_proy = IF(
                        (k MOD 5 = 0) OR (v_mod_pago = 3 AND k <= 60),
                        'REPROBADO',
                        'APROBADO'
                    );
                    SET v_nota_final = CAST(
                        IF(
                            v_estado_proy = 'REPROBADO',
                            ELT((k MOD 6) + 1, 32.00, 36.50, 41.00, 44.50, 47.00, 49.50),
                            IF(
                                v_id_modalidad = 4,
                                ELT(((k DIV 4) MOD 4) + 1, 85.00, 89.00, 93.50, 97.00),
                                ELT((k MOD 9) + 1, 53.00, 62.50, 69.00, 74.50, 78.50, 85.00, 89.00, 93.50, 97.00)
                            )
                        ) AS DECIMAL(5,2)
                    );
                    SET v_fecha_defensa = DATE_SUB(v_fecha_limite, INTERVAL 5 DAY);
                ELSE
                    SET v_estado_proy = 'DEFENSA_PROGRAMADA';
                    SET v_nota_final  = NULL;
                    SET v_fecha_defensa = DATE_SUB(v_fecha_limite, INTERVAL 3 DAY);
                END IF;
            ELSEIF v_mod_pago BETWEEN 13 AND 17 THEN
                -- 25% con pago parcial
                SET v_estado_proy = IF(k MOD 2 = 0, 'EN_REVISION', 'EN_DESARROLLO');
                SET v_nota_final  = NULL;
                SET v_fecha_defensa = NULL;
            ELSE
                -- 15% con obligaciones pendientes
                SET v_estado_proy = IF(k MOD 2 = 0, 'PROPUESTO', 'EN_DESARROLLO');
                SET v_nota_final  = NULL;
                SET v_fecha_defensa = NULL;
            END IF;

            INSERT INTO proyecto (
                codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad, id_area,
                gestion, fecha_inicio, fecha_limite, fecha_defensa, estado, nota_final, creado_en
            )
            VALUES (
                v_cod_proy,
                CONCAT(
                    ELT(((k - 1) MOD 6) + 1,
                        'Sistema de Gestión y Analítica Operativa #',
                        'Modelo de Optimización Industrial y Logística #',
                        'Estrategia Financiera y Transformación Digital #',
                        'Rediseño de Procesos y Control KPI #',
                        'Estudio Jurídico de Cumplimiento Digital #',
                        'Programa de Intervención Psicoeducativa #'
                    ),
                    LPAD(k, 3, '0'),
                    ' - Cohorte NUR ', v_gestion
                ),
                CONCAT(
                    'Proyecto académico registrado en la cohorte ', v_gestion,
                    ' para validación integral de trazabilidad, aranceles y rendimiento a gran escala.'
                ),
                v_id_carrera,
                v_id_modalidad,
                v_id_area,
                v_gestion,
                v_fecha_inicio,
                v_fecha_limite,
                v_fecha_defensa,
                v_estado_proy,
                v_nota_final,
                TIMESTAMP(v_fecha_inicio, '09:00:00')
            );

            SET v_id_proyecto = LAST_INSERT_ID();

            -- Resolver estudiante y tutor generados
            SELECT id_estudiante
              INTO v_id_estudiante
              FROM estudiante
             WHERE ci = CONCAT('EST', LPAD(k, 6, '0'))
             LIMIT 1;

            SELECT id_docente
              INTO v_id_docente_tutor
              FROM docente
             WHERE ci = CONCAT('DOC', LPAD(((k - 1) MOD 120) + 1, 6, '0'))
             LIMIT 1;

            INSERT INTO proyecto_estudiante (
                id_proyecto, id_estudiante, fecha_inscripcion, estado_participacion
            )
            VALUES (
                v_id_proyecto,
                v_id_estudiante,
                v_fecha_inicio,
                IF(v_estado_proy IN ('APROBADO', 'REPROBADO'), 'FINALIZADO', 'ACTIVO')
            );

            INSERT INTO proyecto_docente_rol (
                id_proyecto, id_docente, id_rol, fecha_asignacion, activo
            )
            VALUES (
                v_id_proyecto, v_id_docente_tutor, v_id_rol_tutor, v_fecha_inicio, 1
            );

            SET v_metodo = ELT(((k - 1) MOD 4) + 1, 'QR', 'TRANSFERENCIA', 'TARJETA', 'EFECTIVO');
            SET v_recibo_tramite = CONCAT('REC-2026-', LPAD(10000 + k * 2 - 1, 5, '0'));
            SET v_recibo_defensa = CONCAT('REC-2026-', LPAD(10000 + k * 2, 5, '0'));

            IF v_mod_pago BETWEEN 1 AND 12 THEN
                -- 60%: Trámite de titulación PAGADO + Derecho de defensa PAGADO
                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_tramite, v_arancel_base, v_arancel_base,
                    0.00, v_fecha_inicio, DATE_ADD(v_fecha_inicio, INTERVAL 90 DAY), 'PAGADO'
                );
                SET v_id_obligacion = LAST_INSERT_ID();

                INSERT INTO pago_proyecto (
                    id_obligacion, numero_recibo, monto_abonado, metodo_pago, fecha_pago, observacion
                )
                VALUES (
                    v_id_obligacion, v_recibo_tramite, v_arancel_base, v_metodo,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 45 DAY), '10:30:00'),
                    'Cancelación total arancel base de titulación.'
                );
                SET v_id_pago = LAST_INSERT_ID();

                INSERT INTO movimiento_contable (
                    id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento,
                    concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
                )
                VALUES (
                    v_id_proyecto, v_id_pago, NULL,
                    '1101-Caja y Bancos / Recaudación Académica', 'INGRESO',
                    CONCAT('Cobro arancel titulación ', v_cod_proy, ' (', v_recibo_tramite, ')'),
                    v_arancel_base, 0.00,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 45 DAY), '10:30:00'),
                    'usr_contabilidad'
                );

                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_defensa, v_monto_defensa, v_monto_defensa,
                    0.00, DATE_ADD(v_fecha_inicio, INTERVAL 90 DAY), DATE_ADD(v_fecha_inicio, INTERVAL 135 DAY), 'PAGADO'
                );
                SET v_id_obligacion = LAST_INSERT_ID();

                INSERT INTO pago_proyecto (
                    id_obligacion, numero_recibo, monto_abonado, metodo_pago, fecha_pago, observacion
                )
                VALUES (
                    v_id_obligacion, v_recibo_defensa, v_monto_defensa, v_metodo,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 120 DAY), '14:15:00'),
                    'Cancelación total derecho de defensa pública.'
                );
                SET v_id_pago = LAST_INSERT_ID();

                INSERT INTO movimiento_contable (
                    id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento,
                    concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
                )
                VALUES (
                    v_id_proyecto, v_id_pago, NULL,
                    '1101-Caja y Bancos / Recaudación Académica', 'INGRESO',
                    CONCAT('Cobro derecho defensa ', v_cod_proy, ' (', v_recibo_defensa, ')'),
                    v_monto_defensa, 0.00,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 120 DAY), '14:15:00'),
                    'usr_contabilidad'
                );

                -- Para proyectos defendidos (APROBADO/REPROBADO), registrar egreso por estipendio de jurado externo
                IF v_estado_proy IN ('APROBADO', 'REPROBADO') THEN
                    SELECT id_docente
                      INTO v_id_docente_ext
                      FROM docente
                     WHERE ci = CONCAT('DOC', LPAD((((k - 1) MOD 24) + 1) * 5, 6, '0'))
                     LIMIT 1;

                    INSERT INTO movimiento_contable (
                        id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento,
                        concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
                    )
                    VALUES (
                        v_id_proyecto, NULL, v_id_docente_ext,
                        '5102-Honorarios y Estipendios de Jurados', 'EGRESO',
                        CONCAT('Estipendio jurado externo defensa ', v_cod_proy),
                        0.00, 500.00,
                        TIMESTAMP(DATE_ADD(v_fecha_defensa, INTERVAL 2 DAY), '16:00:00'),
                        'usr_contabilidad'
                    );
                END IF;

            ELSEIF v_mod_pago BETWEEN 13 AND 17 THEN
                -- 25%: Trámite de titulación PARCIAL (50% pagado) + Derecho de defensa PENDIENTE
                SET v_monto_parcial = ROUND(v_arancel_base * 0.50, 2);

                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_tramite, v_arancel_base, v_monto_parcial,
                    ROUND(v_arancel_base - v_monto_parcial, 2),
                    v_fecha_inicio, DATE_ADD(v_fecha_inicio, INTERVAL 120 DAY), 'PARCIAL'
                );
                SET v_id_obligacion = LAST_INSERT_ID();

                INSERT INTO pago_proyecto (
                    id_obligacion, numero_recibo, monto_abonado, metodo_pago, fecha_pago, observacion
                )
                VALUES (
                    v_id_obligacion, v_recibo_tramite, v_monto_parcial, v_metodo,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 40 DAY), '11:00:00'),
                    'Abono parcial 50% arancel de titulación.'
                );
                SET v_id_pago = LAST_INSERT_ID();

                INSERT INTO movimiento_contable (
                    id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento,
                    concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
                )
                VALUES (
                    v_id_proyecto, v_id_pago, NULL,
                    '1101-Caja y Bancos / Recaudación Académica', 'INGRESO',
                    CONCAT('Abono parcial titulación ', v_cod_proy, ' (', v_recibo_tramite, ')'),
                    v_monto_parcial, 0.00,
                    TIMESTAMP(DATE_ADD(v_fecha_inicio, INTERVAL 40 DAY), '11:00:00'),
                    'usr_contabilidad'
                );

                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_defensa, v_monto_defensa, 0.00,
                    v_monto_defensa, DATE_ADD(v_fecha_inicio, INTERVAL 90 DAY), DATE_ADD(v_fecha_inicio, INTERVAL 140 DAY), 'PENDIENTE'
                );

            ELSE
                -- 15%: Ambas obligaciones PENDIENTES
                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_tramite, v_arancel_base, 0.00,
                    v_arancel_base, v_fecha_inicio, DATE_ADD(v_fecha_inicio, INTERVAL 120 DAY), 'PENDIENTE'
                );

                INSERT INTO obligacion_pago (
                    id_proyecto, id_estudiante, id_concepto, monto_total, monto_pagado,
                    saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
                )
                VALUES (
                    v_id_proyecto, v_id_estudiante, v_id_conc_defensa, v_monto_defensa, 0.00,
                    v_monto_defensa, DATE_ADD(v_fecha_inicio, INTERVAL 90 DAY), DATE_ADD(v_fecha_inicio, INTERVAL 140 DAY), 'PENDIENTE'
                );
            END IF;
        END IF;

        SET k = k + 1;
    END WHILE;

    COMMIT;
END //

DELIMITER ;

-- Ejecutar carga masiva y eliminar procedimiento temporal
CALL sp_poblar_mil_usuarios();
DROP PROCEDURE IF EXISTS sp_poblar_mil_usuarios;

-- Actualizar estadísticas del optimizador InnoDB para planes EXPLAIN precisos
ANALYZE TABLE
    estudiante,
    docente,
    proyecto,
    proyecto_estudiante,
    proyecto_docente_rol,
    obligacion_pago,
    pago_proyecto,
    movimiento_contable,
    auditoria_proyecto,
    usuario_sistema,
    log_acceso_consulta;

-- =============================================================================
-- RESUMEN DE VOLUMETRÍA CARGADA (>= 1,000 USUARIOS REALES)
-- =============================================================================
SELECT
    (SELECT COUNT(*) FROM estudiante) AS total_estudiantes,
    (SELECT COUNT(*) FROM docente) AS total_docentes,
    (SELECT COUNT(*) FROM estudiante) + (SELECT COUNT(*) FROM docente) AS total_usuarios,
    (SELECT COUNT(*) FROM proyecto) AS total_proyectos,
    (SELECT COUNT(*) FROM obligacion_pago) AS total_obligaciones,
    (SELECT COUNT(*) FROM pago_proyecto) AS total_pagos,
    (SELECT COUNT(*) FROM movimiento_contable) AS total_movimientos_contables;
