-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 04_transacciones_seguridad.sql
-- DESCRIPCIÓN: Control transaccional (TCL) mediante procedimientos almacenados
--              con manejo de errores y demostración de SAVEPOINT/ROLLBACK,
--              además de seguridad basada en roles y privilegios (DCL).
-- =============================================================================

USE control_proyectos_academicos;

-- =============================================================================
-- 1. PROCEDIMIENTOS ALMACENADOS TRANSACCIONALES (TCL)
-- =============================================================================

DROP PROCEDURE IF EXISTS sp_registrar_proyecto_completo;
DROP PROCEDURE IF EXISTS sp_registrar_evaluacion_y_recalcular;
DROP PROCEDURE IF EXISTS sp_registrar_pago_proyecto;

DELIMITER //

-- 1.1 Alta atómica de proyecto + inscripción de estudiante + asignación de tutor + entrega inicial
CREATE PROCEDURE sp_registrar_proyecto_completo (
    IN  p_codigo_proyecto  VARCHAR(30),
    IN  p_titulo           VARCHAR(220),
    IN  p_descripcion      TEXT,
    IN  p_id_carrera       INT,
    IN  p_id_modalidad     INT,
    IN  p_id_area          INT,
    IN  p_gestion          VARCHAR(15),
    IN  p_fecha_inicio     DATE,
    IN  p_fecha_limite     DATE,
    IN  p_id_estudiante    INT,
    IN  p_id_docente_tutor INT,
    OUT p_id_proyecto_creado INT
)
BEGIN
    DECLARE v_id_rol_tutor INT DEFAULT NULL;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_id_rol_tutor = NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_id_proyecto_creado = NULL;
        RESIGNAL;
    END;

    -- Validación fail-fast de precondiciones de negocio
    IF p_fecha_limite < p_fecha_inicio THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La fecha límite del proyecto no puede ser anterior a la fecha de inicio.';
    END IF;

    SELECT r.id_rol
      INTO v_id_rol_tutor
      FROM rol_academico r
     WHERE r.codigo = 'TUTOR'
     LIMIT 1;

    IF v_id_rol_tutor IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se encontró el rol académico TUTOR en el catálogo.';
    END IF;

    START TRANSACTION;

        -- 1) Registrar proyecto
        INSERT INTO proyecto (
            codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad,
            id_area, gestion, fecha_inicio, fecha_limite, estado
        )
        VALUES (
            p_codigo_proyecto, p_titulo, p_descripcion, p_id_carrera, p_id_modalidad,
            p_id_area, p_gestion, p_fecha_inicio, p_fecha_limite, 'PROPUESTO'
        );

        SET p_id_proyecto_creado = LAST_INSERT_ID();

        -- 2) Asociar estudiante responsable
        INSERT INTO proyecto_estudiante (
            id_proyecto, id_estudiante, fecha_inscripcion, estado_participacion
        )
        VALUES (
            p_id_proyecto_creado, p_id_estudiante, p_fecha_inicio, 'ACTIVO'
        );

        -- 3) Asignar docente tutor
        INSERT INTO proyecto_docente_rol (
            id_proyecto, id_docente, id_rol, fecha_asignacion, activo
        )
        VALUES (
            p_id_proyecto_creado, p_id_docente_tutor, v_id_rol_tutor, p_fecha_inicio, 1
        );

        -- 4) Programar entrega inicial obligatoria (Fase 1 - PERFIL)
        INSERT INTO entrega (
            id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
            fecha_programada, estado, observaciones
        )
        VALUES (
            p_id_proyecto_creado, 1, 'PERFIL', 'Perfil de Proyecto de Graduación',
            DATE_ADD(p_fecha_inicio, INTERVAL 30 DAY), 'PENDIENTE',
            'Entrega inicial generada automáticamente al registrar el proyecto.'
        );

    COMMIT;
END //

-- 1.2 Registro atómico de evaluación y recálculo ponderado de nota/estado del proyecto
CREATE PROCEDURE sp_registrar_evaluacion_y_recalcular (
    IN  p_id_entrega             INT,
    IN  p_id_docente             INT,
    IN  p_nota_obtenida          DECIMAL(5,2),
    IN  p_porcentaje_ponderacion DECIMAL(5,2),
    IN  p_comentarios            TEXT,
    OUT p_nota_final_calculada   DECIMAL(5,2)
)
BEGIN
    DECLARE v_id_proyecto       INT DEFAULT NULL;
    DECLARE v_tipo_entrega      VARCHAR(30) DEFAULT NULL;
    DECLARE v_nota_minima       DECIMAL(5,2) DEFAULT NULL;
    DECLARE v_suma_ponderacion  DECIMAL(7,2) DEFAULT 0.00;
    DECLARE v_nota_ponderada    DECIMAL(5,2) DEFAULT 0.00;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_id_proyecto = NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_nota_final_calculada = NULL;
        RESIGNAL;
    END;

    IF p_nota_obtenida < 0 OR p_nota_obtenida > 100 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La nota obtenida debe estar comprendida entre 0.00 y 100.00.';
    END IF;

    IF p_porcentaje_ponderacion <= 0 OR p_porcentaje_ponderacion > 100 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El porcentaje de ponderación debe ser mayor a 0 y menor o igual a 100.';
    END IF;

    START TRANSACTION;

        SELECT en.id_proyecto, en.tipo_entrega, m.nota_minima_aprobacion
          INTO v_id_proyecto, v_tipo_entrega, v_nota_minima
          FROM entrega en
         INNER JOIN proyecto p
            ON p.id_proyecto = en.id_proyecto
         INNER JOIN modalidad_graduacion m
            ON m.id_modalidad = p.id_modalidad
         WHERE en.id_entrega = p_id_entrega
           FOR UPDATE;

        IF v_id_proyecto IS NULL THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La entrega especificada no existe.';
        END IF;

        -- Insertar la nueva evaluación (dispara trg_evaluacion_after_insert)
        INSERT INTO evaluacion (
            id_entrega, id_docente, nota_obtenida, porcentaje_ponderacion, comentarios
        )
        VALUES (
            p_id_entrega, p_id_docente, p_nota_obtenida, p_porcentaje_ponderacion, p_comentarios
        );

        -- Calcular ponderación acumulada y nota ponderada de la entrega
        SELECT
            SUM(ev.porcentaje_ponderacion),
            ROUND(SUM(ev.nota_obtenida * ev.porcentaje_ponderacion) / SUM(ev.porcentaje_ponderacion), 2)
          INTO v_suma_ponderacion, v_nota_ponderada
          FROM evaluacion ev
         WHERE ev.id_entrega = p_id_entrega;

        IF v_suma_ponderacion > 100.00 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La suma de ponderaciones de la entrega excede el 100%.';
        END IF;

        SET p_nota_final_calculada = v_nota_ponderada;

        -- Si es la defensa final y se completó el 100% del tribunal, cierra nota y estado
        IF v_tipo_entrega = 'DEFENSA' AND v_suma_ponderacion = 100.00 THEN
            UPDATE proyecto
               SET nota_final = v_nota_ponderada,
                   estado = IF(v_nota_ponderada >= v_nota_minima, 'APROBADO', 'REPROBADO')
             WHERE id_proyecto = v_id_proyecto;

            UPDATE entrega
               SET estado = IF(v_nota_ponderada >= v_nota_minima, 'APROBADA', 'RECHAZADA'),
                   fecha_entrega_real = COALESCE(fecha_entrega_real, CURRENT_DATE)
             WHERE id_entrega = p_id_entrega;
        ELSE
            UPDATE entrega
               SET estado = IF(estado = 'PENDIENTE', 'ENTREGADA', estado)
             WHERE id_entrega = p_id_entrega;
        END IF;

    COMMIT;
END //

-- 1.3 Registro atómico de pago de proyecto + actualización de obligación + asiento en libro diario
CREATE PROCEDURE sp_registrar_pago_proyecto (
    IN  p_id_obligacion INT,
    IN  p_numero_recibo VARCHAR(35),
    IN  p_monto_abonado DECIMAL(10,2),
    IN  p_metodo_pago   VARCHAR(20),
    IN  p_observacion   VARCHAR(255),
    OUT p_id_pago       INT
)
BEGIN
    DECLARE v_id_proyecto     INT DEFAULT NULL;
    DECLARE v_monto_pagado    DECIMAL(10,2) DEFAULT NULL;
    DECLARE v_saldo_pendiente DECIMAL(10,2) DEFAULT NULL;
    DECLARE v_estado_actual   VARCHAR(20) DEFAULT NULL;
    DECLARE v_concepto_nombre VARCHAR(120) DEFAULT NULL;
    DECLARE v_nuevo_pagado    DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_nuevo_saldo     DECIMAL(10,2) DEFAULT 0.00;
    DECLARE v_nuevo_estado    VARCHAR(20) DEFAULT 'PARCIAL';

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_id_proyecto = NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_id_pago = NULL;
        RESIGNAL;
    END;

    -- Validaciones fail-fast de precondiciones contables
    IF p_monto_abonado IS NULL OR p_monto_abonado <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El monto abonado debe ser mayor a 0.00.';
    END IF;

    IF p_numero_recibo IS NULL OR TRIM(p_numero_recibo) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El número de recibo es obligatorio.';
    END IF;

    IF p_metodo_pago NOT IN ('EFECTIVO', 'TRANSFERENCIA', 'QR', 'TARJETA') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Método de pago inválido. Valores permitidos: EFECTIVO, TRANSFERENCIA, QR, TARJETA.';
    END IF;

    START TRANSACTION;

        SELECT
            ob.id_proyecto,
            ob.monto_pagado,
            ob.saldo_pendiente,
            ob.estado_pago,
            cc.nombre
          INTO
            v_id_proyecto,
            v_monto_pagado,
            v_saldo_pendiente,
            v_estado_actual,
            v_concepto_nombre
          FROM obligacion_pago ob
         INNER JOIN concepto_contable cc
            ON cc.id_concepto = ob.id_concepto
         WHERE ob.id_obligacion = p_id_obligacion
           FOR UPDATE;

        IF v_id_proyecto IS NULL THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La obligación de pago especificada no existe.';
        END IF;

        IF v_estado_actual IN ('PAGADO', 'EXONERADO', 'ANULADO') THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'La obligación especificada no admite pagos por su estado actual.';
        END IF;

        IF p_monto_abonado > v_saldo_pendiente THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El monto abonado excede el saldo pendiente de la obligación.';
        END IF;

        -- 1) Registrar pago (dispara trg_pago_after_insert en auditoria_proyecto)
        INSERT INTO pago_proyecto (
            id_obligacion, numero_recibo, monto_abonado, metodo_pago, observacion
        )
        VALUES (
            p_id_obligacion, TRIM(p_numero_recibo), p_monto_abonado, p_metodo_pago, p_observacion
        );

        SET p_id_pago = LAST_INSERT_ID();

        -- 2) Actualizar saldo acumulado y estado de la obligación
        SET v_nuevo_pagado = ROUND(v_monto_pagado + p_monto_abonado, 2);
        SET v_nuevo_saldo  = ROUND(v_saldo_pendiente - p_monto_abonado, 2);
        SET v_nuevo_estado = IF(v_nuevo_saldo = 0.00, 'PAGADO', 'PARCIAL');

        UPDATE obligacion_pago
           SET monto_pagado = v_nuevo_pagado,
               saldo_pendiente = v_nuevo_saldo,
               estado_pago = v_nuevo_estado
         WHERE id_obligacion = p_id_obligacion;

        -- 3) Registrar asiento contable en libro diario (INGRESO: debe > 0, haber = 0)
        INSERT INTO movimiento_contable (
            id_proyecto, id_pago, id_docente, cuenta_contable,
            tipo_movimiento, concepto_glosa, debe, haber, usuario_registro
        )
        VALUES (
            v_id_proyecto,
            p_id_pago,
            NULL,
            '1101-Caja y Bancos / Recaudación Académica',
            'INGRESO',
            LEFT(
                CONCAT(
                    'Cobro ', v_concepto_nombre,
                    ' - Recibo ', TRIM(p_numero_recibo),
                    ' (', p_metodo_pago, ')'
                ),
                240
            ),
            p_monto_abonado,
            0.00,
            CURRENT_USER()
        );

    COMMIT;
END //

DELIMITER ;

-- =============================================================================
-- 2. DEMOSTRACIÓN DE TRANSACCIÓN CON SAVEPOINT Y ROLLBACK PARCIAL/TOTAL
--    No altera los datos seed persistidos porque finaliza con ROLLBACK limpio.
-- =============================================================================

START TRANSACTION;

    INSERT INTO proyecto (
        codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad,
        id_area, gestion, fecha_inicio, fecha_limite, estado
    )
    VALUES (
        'PRY-2026-DEMO-TX',
        'Proyecto Temporal de Demostración Transaccional',
        'Registro de prueba para validar atomicidad, puntos de guardado y reversión controlada.',
        1, 1, 9, '2-2026', '2026-10-01', '2026-12-15', 'PROPUESTO'
    );

    SET @id_proyecto_demo = LAST_INSERT_ID();

    SAVEPOINT sp_proyecto_insertado;

    INSERT INTO entrega (
        id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
        fecha_programada, estado
    )
    VALUES (
        @id_proyecto_demo, 1, 'PERFIL', 'Perfil de Prueba Transaccional',
        '2026-10-20', 'PENDIENTE'
    );

    SAVEPOINT sp_entrega_insertada;

    -- Reversión parcial: deshace la entrega manteniendo el proyecto en la transacción activa
    ROLLBACK TO SAVEPOINT sp_proyecto_insertado;

    -- Verificación dentro de la transacción (proyecto visible, entrega revertida)
    SELECT
        p.codigo_proyecto,
        (SELECT COUNT(*) FROM entrega en WHERE en.id_proyecto = p.id_proyecto) AS entregas_activas
    FROM proyecto p
    WHERE p.id_proyecto = @id_proyecto_demo;

-- Reversión total para mantener íntegros los datos seed
ROLLBACK;

-- =============================================================================
-- 3. SEGURIDAD DE ACCESO BASADA EN ROLES (DCL - IDEMPOTENTE EN MYSQL 8.4)
-- =============================================================================

-- 3.1 Creación de roles académicos y contables
CREATE ROLE IF NOT EXISTS
    'rol_coordinador',
    'rol_docente',
    'rol_estudiante',
    'rol_contabilidad';

-- 3.2 Asignación de privilegios diferenciados por principio de mínimo privilegio

-- Coordinador Académico: gestión integral del esquema y ejecución de procedimientos
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE
    ON control_proyectos_academicos.*
    TO 'rol_coordinador';

-- Docente (Tutor / Jurado): consulta general, registro de evaluaciones y seguimiento de entregas
GRANT SELECT
    ON control_proyectos_academicos.*
    TO 'rol_docente';

GRANT INSERT, UPDATE
    ON control_proyectos_academicos.evaluacion
    TO 'rol_docente';

GRANT UPDATE
    ON control_proyectos_academicos.entrega
    TO 'rol_docente';

GRANT EXECUTE
    ON PROCEDURE control_proyectos_academicos.sp_registrar_evaluacion_y_recalcular
    TO 'rol_docente';

-- Estudiante: lectura de catálogos, proyectos/entregas, vistas de seguimiento y carga de documentos
GRANT SELECT ON control_proyectos_academicos.facultad                  TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.carrera                   TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.modalidad_graduacion      TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.area_tematica             TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.proyecto                  TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.proyecto_estudiante       TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.entrega                   TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.documento                 TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.vw_reporte_calificaciones TO 'rol_estudiante';
GRANT SELECT ON control_proyectos_academicos.vw_reporte_fechas_entregas TO 'rol_estudiante';

GRANT INSERT
    ON control_proyectos_academicos.documento
    TO 'rol_estudiante';

-- 3.3 Demostración idempotente de REVOKE (prevención de borrado documental por estudiantes)
GRANT DELETE
    ON control_proyectos_academicos.documento
    TO 'rol_estudiante';

REVOKE DELETE
    ON control_proyectos_academicos.documento
    FROM 'rol_estudiante';

-- Contabilidad: mínimo privilegio sobre catálogos de soporte, tablas/vistas contables y SP de cobro
GRANT SELECT ON control_proyectos_academicos.facultad                      TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.carrera                       TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.modalidad_graduacion          TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.estudiante                    TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.docente                       TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.proyecto                      TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.proyecto_estudiante           TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.concepto_contable             TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.vw_estado_cuenta_proyectos    TO 'rol_contabilidad';
GRANT SELECT ON control_proyectos_academicos.vw_resumen_contable_modalidad TO 'rol_contabilidad';

GRANT SELECT, INSERT, UPDATE
    ON control_proyectos_academicos.obligacion_pago
    TO 'rol_contabilidad';

GRANT SELECT, INSERT
    ON control_proyectos_academicos.pago_proyecto
    TO 'rol_contabilidad';

GRANT SELECT, INSERT
    ON control_proyectos_academicos.movimiento_contable
    TO 'rol_contabilidad';

GRANT EXECUTE
    ON PROCEDURE control_proyectos_academicos.sp_registrar_pago_proyecto
    TO 'rol_contabilidad';

-- 3.4 Creación de usuarios de aplicación y asignación de roles por defecto
CREATE USER IF NOT EXISTS 'usr_coordinador'@'%'  IDENTIFIED BY 'NurCoord2026#';
CREATE USER IF NOT EXISTS 'usr_docente'@'%'      IDENTIFIED BY 'NurDoc2026#';
CREATE USER IF NOT EXISTS 'usr_estudiante'@'%'   IDENTIFIED BY 'NurEst2026#';
CREATE USER IF NOT EXISTS 'usr_contabilidad'@'%' IDENTIFIED BY 'NurCont2026#';

GRANT 'rol_coordinador'  TO 'usr_coordinador'@'%';
GRANT 'rol_docente'      TO 'usr_docente'@'%';
GRANT 'rol_estudiante'   TO 'usr_estudiante'@'%';
GRANT 'rol_contabilidad' TO 'usr_contabilidad'@'%';

SET DEFAULT ROLE 'rol_coordinador'  TO 'usr_coordinador'@'%';
SET DEFAULT ROLE 'rol_docente'      TO 'usr_docente'@'%';
SET DEFAULT ROLE 'rol_estudiante'   TO 'usr_estudiante'@'%';
SET DEFAULT ROLE 'rol_contabilidad' TO 'usr_contabilidad'@'%';

FLUSH PRIVILEGES;

-- 3.5 Auditoría de permisos efectivos asignados
SHOW GRANTS FOR 'usr_coordinador'@'%'  USING 'rol_coordinador';
SHOW GRANTS FOR 'usr_docente'@'%'      USING 'rol_docente';
SHOW GRANTS FOR 'usr_estudiante'@'%'   USING 'rol_estudiante';
SHOW GRANTS FOR 'usr_contabilidad'@'%' USING 'rol_contabilidad';

-- =============================================================================
-- 4. VERIFICACIÓN DEMOSTRATIVA DE CIFRADO AES Y HASH SHA-256 (usuario_sistema)
-- =============================================================================
SELECT
    username,
    rol_sistema,
    LEFT(password_hash, 16) AS sha256_prefijo,
    HEX(ci_cifrado) AS ci_aes_hex,
    CAST(AES_DECRYPT(ci_cifrado, 'NUR_BD1_AES_2026_KEY') AS CHAR) AS ci_descifrado
FROM usuario_sistema
ORDER BY id_usuario;
