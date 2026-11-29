-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 01_schema_ddl.sql
-- DESCRIPCIÓN: Definición completa del esquema relacional normalizado en BCNF
--              (21 tablas: 15 académicas + 4 del módulo contable + 2 de
--              seguridad y bitácora), claves foráneas, restricciones
--              CHECK/UNIQUE, 13 índices secundarios (optimizados para
--              >= 1,000 usuarios) y 4 triggers de auditoría.
-- =============================================================================

DROP DATABASE IF EXISTS control_proyectos_academicos;

CREATE DATABASE control_proyectos_academicos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE control_proyectos_academicos;

-- =============================================================================
-- 1. CATÁLOGOS INSTITUCIONALES Y ACADÉMICOS
-- =============================================================================

-- 1.1 Facultades de la Universidad NUR
CREATE TABLE facultad (
    id_facultad INT AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT pk_facultad PRIMARY KEY (id_facultad),
    CONSTRAINT uq_facultad_codigo UNIQUE (codigo),
    CONSTRAINT uq_facultad_nombre UNIQUE (nombre),
    CONSTRAINT chk_facultad_activa CHECK (activa IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1.2 Carreras académicas pertenecientes a una facultad (1:N con facultad)
CREATE TABLE carrera (
    id_carrera INT AUTO_INCREMENT,
    id_facultad INT NOT NULL,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    duracion_semestres TINYINT NOT NULL,
    CONSTRAINT pk_carrera PRIMARY KEY (id_carrera),
    CONSTRAINT uq_carrera_codigo UNIQUE (codigo),
    CONSTRAINT uq_carrera_facultad_nombre UNIQUE (id_facultad, nombre),
    CONSTRAINT chk_carrera_duracion CHECK (duracion_semestres BETWEEN 4 AND 12),
    CONSTRAINT fk_carrera_facultad FOREIGN KEY (id_facultad)
        REFERENCES facultad (id_facultad)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1.3 Modalidades de graduación reglamentadas (con arancel base de titulación)
CREATE TABLE modalidad_graduacion (
    id_modalidad INT AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    nota_minima_aprobacion DECIMAL(5,2) NOT NULL DEFAULT 51.00,
    arancel_base_titulacion DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_modalidad_graduacion PRIMARY KEY (id_modalidad),
    CONSTRAINT uq_modalidad_codigo UNIQUE (codigo),
    CONSTRAINT uq_modalidad_nombre UNIQUE (nombre),
    CONSTRAINT chk_modalidad_nota_minima CHECK (nota_minima_aprobacion BETWEEN 0 AND 100),
    CONSTRAINT chk_modalidad_arancel CHECK (arancel_base_titulacion >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1.4 Áreas temáticas con relación jerárquica recursiva (autorreferencia)
CREATE TABLE area_tematica (
    id_area INT AUTO_INCREMENT,
    id_area_padre INT NULL,
    codigo VARCHAR(25) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) NULL,
    nivel TINYINT NOT NULL,
    CONSTRAINT pk_area_tematica PRIMARY KEY (id_area),
    CONSTRAINT uq_area_codigo UNIQUE (codigo),
    CONSTRAINT chk_area_nivel CHECK (nivel BETWEEN 1 AND 5),
    CONSTRAINT fk_area_padre FOREIGN KEY (id_area_padre)
        REFERENCES area_tematica (id_area)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1.5 Roles académicos de docentes dentro de un proyecto (tutor, jurado, revisor)
CREATE TABLE rol_academico (
    id_rol INT AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    es_jurado TINYINT(1) NOT NULL DEFAULT 0,
    peso_evaluacion DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_rol_academico PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_codigo UNIQUE (codigo),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre),
    CONSTRAINT chk_rol_es_jurado CHECK (es_jurado IN (0, 1)),
    CONSTRAINT chk_rol_peso_evaluacion CHECK (peso_evaluacion BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. ACTORES ACADÉMICOS (ESTUDIANTES Y DOCENTES)
-- =============================================================================

-- 2.1 Estudiantes habilitados para proyectos de graduación
CREATE TABLE estudiante (
    id_estudiante INT AUTO_INCREMENT,
    ci VARCHAR(20) NOT NULL,
    codigo_registro VARCHAR(25) NOT NULL,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    telefono VARCHAR(25) NULL,
    id_carrera INT NOT NULL,
    semestre_actual TINYINT NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_estudiante PRIMARY KEY (id_estudiante),
    CONSTRAINT uq_estudiante_ci UNIQUE (ci),
    CONSTRAINT uq_estudiante_codigo_registro UNIQUE (codigo_registro),
    CONSTRAINT uq_estudiante_email UNIQUE (email),
    CONSTRAINT chk_estudiante_semestre CHECK (semestre_actual BETWEEN 1 AND 14),
    CONSTRAINT chk_estudiante_activo CHECK (activo IN (0, 1)),
    CONSTRAINT fk_estudiante_carrera FOREIGN KEY (id_carrera)
        REFERENCES carrera (id_carrera)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.2 Docentes internos y externos (tutores, tribunales y revisores)
CREATE TABLE docente (
    id_docente INT AUTO_INCREMENT,
    ci VARCHAR(20) NOT NULL,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    telefono VARCHAR(25) NULL,
    grado_academico VARCHAR(60) NOT NULL,
    especialidad_principal VARCHAR(120) NOT NULL,
    es_externo TINYINT(1) NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_docente PRIMARY KEY (id_docente),
    CONSTRAINT uq_docente_ci UNIQUE (ci),
    CONSTRAINT uq_docente_email UNIQUE (email),
    CONSTRAINT chk_docente_es_externo CHECK (es_externo IN (0, 1)),
    CONSTRAINT chk_docente_activo CHECK (activo IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.3 Relación N:M entre docentes y áreas temáticas de especialidad
CREATE TABLE docente_area (
    id_docente INT NOT NULL,
    id_area INT NOT NULL,
    anios_experiencia TINYINT NOT NULL DEFAULT 1,
    CONSTRAINT pk_docente_area PRIMARY KEY (id_docente, id_area),
    CONSTRAINT chk_docente_area_experiencia CHECK (anios_experiencia >= 0),
    CONSTRAINT fk_docente_area_docente FOREIGN KEY (id_docente)
        REFERENCES docente (id_docente)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_docente_area_area FOREIGN KEY (id_area)
        REFERENCES area_tematica (id_area)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. NÚCLEO DE CONTROL DE PROYECTOS ACADÉMICOS
-- =============================================================================

-- 3.1 Proyectos académicos registrados
CREATE TABLE proyecto (
    id_proyecto INT AUTO_INCREMENT,
    codigo_proyecto VARCHAR(30) NOT NULL,
    titulo VARCHAR(220) NOT NULL,
    descripcion TEXT NOT NULL,
    id_carrera INT NOT NULL,
    id_modalidad INT NOT NULL,
    id_area INT NOT NULL,
    gestion VARCHAR(15) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_limite DATE NOT NULL,
    fecha_defensa DATE NULL,
    estado ENUM(
        'PROPUESTO',
        'EN_DESARROLLO',
        'EN_REVISION',
        'DEFENSA_PROGRAMADA',
        'APROBADO',
        'REPROBADO',
        'ANULADO'
    ) NOT NULL DEFAULT 'PROPUESTO',
    nota_final DECIMAL(5,2) NULL,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_proyecto PRIMARY KEY (id_proyecto),
    CONSTRAINT uq_proyecto_codigo UNIQUE (codigo_proyecto),
    CONSTRAINT chk_proyecto_fechas CHECK (fecha_limite >= fecha_inicio),
    CONSTRAINT chk_proyecto_nota_final CHECK (nota_final IS NULL OR (nota_final BETWEEN 0 AND 100)),
    CONSTRAINT fk_proyecto_carrera FOREIGN KEY (id_carrera)
        REFERENCES carrera (id_carrera)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_proyecto_modalidad FOREIGN KEY (id_modalidad)
        REFERENCES modalidad_graduacion (id_modalidad)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_proyecto_area FOREIGN KEY (id_area)
        REFERENCES area_tematica (id_area)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3.2 Relación N:M con clave primaria compuesta entre proyectos y estudiantes
CREATE TABLE proyecto_estudiante (
    id_proyecto INT NOT NULL,
    id_estudiante INT NOT NULL,
    fecha_inscripcion DATE NOT NULL DEFAULT (CURRENT_DATE),
    estado_participacion ENUM('ACTIVO', 'RETIRADO', 'FINALIZADO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_proyecto_estudiante PRIMARY KEY (id_proyecto, id_estudiante),
    CONSTRAINT fk_proy_est_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_proy_est_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_estudiante)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3.3 Relación ternaria con clave compuesta: proyecto - docente - rol académico
CREATE TABLE proyecto_docente_rol (
    id_proyecto INT NOT NULL,
    id_docente INT NOT NULL,
    id_rol INT NOT NULL,
    fecha_asignacion DATE NOT NULL DEFAULT (CURRENT_DATE),
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT pk_proyecto_docente_rol PRIMARY KEY (id_proyecto, id_docente, id_rol),
    CONSTRAINT chk_proy_doc_rol_activo CHECK (activo IN (0, 1)),
    CONSTRAINT fk_proy_doc_rol_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_proy_doc_rol_docente FOREIGN KEY (id_docente)
        REFERENCES docente (id_docente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_proy_doc_rol_rol FOREIGN KEY (id_rol)
        REFERENCES rol_academico (id_rol)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. SEGUIMIENTO DE ENTREGAS, DOCUMENTOS, EVALUACIONES Y AUDITORÍA
-- =============================================================================

-- 4.1 Entregas programadas por fase del proyecto
CREATE TABLE entrega (
    id_entrega INT AUTO_INCREMENT,
    id_proyecto INT NOT NULL,
    numero_fase TINYINT NOT NULL,
    tipo_entrega ENUM(
        'PERFIL',
        'AVANCE_1',
        'AVANCE_2',
        'BORRADOR_FINAL',
        'DOCUMENTO_FINAL',
        'DEFENSA'
    ) NOT NULL,
    titulo_entrega VARCHAR(160) NOT NULL,
    fecha_programada DATE NOT NULL,
    fecha_entrega_real DATE NULL,
    estado ENUM(
        'PENDIENTE',
        'ENTREGADA',
        'CON_OBSERVACIONES',
        'APROBADA',
        'RECHAZADA'
    ) NOT NULL DEFAULT 'PENDIENTE',
    observaciones TEXT NULL,
    CONSTRAINT pk_entrega PRIMARY KEY (id_entrega),
    CONSTRAINT uq_entrega_proyecto_fase UNIQUE (id_proyecto, numero_fase),
    CONSTRAINT chk_entrega_numero_fase CHECK (numero_fase BETWEEN 1 AND 6),
    CONSTRAINT fk_entrega_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4.2 Documentos versionados adjuntos a cada entrega
CREATE TABLE documento (
    id_documento INT AUTO_INCREMENT,
    id_entrega INT NOT NULL,
    nombre_archivo VARCHAR(180) NOT NULL,
    ruta_almacenamiento VARCHAR(255) NOT NULL,
    formato VARCHAR(15) NOT NULL DEFAULT 'PDF',
    version SMALLINT NOT NULL DEFAULT 1,
    tamano_kb INT NOT NULL,
    fecha_subida DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_documento PRIMARY KEY (id_documento),
    CONSTRAINT uq_documento_entrega_version UNIQUE (id_entrega, version),
    CONSTRAINT chk_documento_version CHECK (version >= 1),
    CONSTRAINT chk_documento_tamano_kb CHECK (tamano_kb > 0),
    CONSTRAINT fk_documento_entrega FOREIGN KEY (id_entrega)
        REFERENCES entrega (id_entrega)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4.3 Evaluaciones emitidas por docentes/jurados sobre una entrega
CREATE TABLE evaluacion (
    id_evaluacion INT AUTO_INCREMENT,
    id_entrega INT NOT NULL,
    id_docente INT NOT NULL,
    nota_obtenida DECIMAL(5,2) NOT NULL,
    porcentaje_ponderacion DECIMAL(5,2) NOT NULL,
    comentarios TEXT NULL,
    fecha_evaluacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_evaluacion PRIMARY KEY (id_evaluacion),
    CONSTRAINT uq_evaluacion_entrega_docente UNIQUE (id_entrega, id_docente),
    CONSTRAINT chk_evaluacion_nota CHECK (nota_obtenida BETWEEN 0 AND 100),
    CONSTRAINT chk_evaluacion_ponderacion CHECK (porcentaje_ponderacion > 0 AND porcentaje_ponderacion <= 100),
    CONSTRAINT fk_evaluacion_entrega FOREIGN KEY (id_entrega)
        REFERENCES entrega (id_entrega)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_evaluacion_docente FOREIGN KEY (id_docente)
        REFERENCES docente (id_docente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4.4 Bitácora de auditoría y trazabilidad de proyectos
CREATE TABLE auditoria_proyecto (
    id_auditoria BIGINT AUTO_INCREMENT,
    id_proyecto INT NOT NULL,
    tipo_evento VARCHAR(40) NOT NULL,
    detalle VARCHAR(400) NOT NULL,
    usuario_bd VARCHAR(100) NOT NULL,
    fecha_evento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_auditoria_proyecto PRIMARY KEY (id_auditoria),
    CONSTRAINT fk_auditoria_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. MÓDULO DE CONTABILIDAD Y ARANCELES DE TITULACIÓN (4 TABLAS EN 3FN)
-- =============================================================================

-- 5.1 Catálogo de conceptos contables (aranceles, derechos y estipendios)
CREATE TABLE concepto_contable (
    id_concepto INT AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    tipo_concepto ENUM('INGRESO', 'EGRESO') NOT NULL DEFAULT 'INGRESO',
    monto_estandar DECIMAL(10,2) NOT NULL,
    obligatorio_para_defensa TINYINT(1) NOT NULL DEFAULT 1,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT pk_concepto_contable PRIMARY KEY (id_concepto),
    CONSTRAINT uq_concepto_codigo UNIQUE (codigo),
    CONSTRAINT uq_concepto_nombre UNIQUE (nombre),
    CONSTRAINT chk_concepto_monto_estandar CHECK (monto_estandar >= 0),
    CONSTRAINT chk_concepto_obligatorio CHECK (obligatorio_para_defensa IN (0, 1)),
    CONSTRAINT chk_concepto_activo CHECK (activo IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5.2 Obligaciones y cuentas por cobrar asociadas a proyecto y estudiante
CREATE TABLE obligacion_pago (
    id_obligacion INT AUTO_INCREMENT,
    id_proyecto INT NOT NULL,
    id_estudiante INT NOT NULL,
    id_concepto INT NOT NULL,
    monto_total DECIMAL(10,2) NOT NULL,
    monto_pagado DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    saldo_pendiente DECIMAL(10,2) NOT NULL,
    fecha_emision DATE NOT NULL DEFAULT (CURRENT_DATE),
    fecha_vencimiento DATE NOT NULL,
    estado_pago ENUM('PENDIENTE', 'PARCIAL', 'PAGADO', 'EXONERADO', 'ANULADO') NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT pk_obligacion_pago PRIMARY KEY (id_obligacion),
    CONSTRAINT uq_obligacion_proyecto_est_concepto UNIQUE (id_proyecto, id_estudiante, id_concepto),
    CONSTRAINT chk_obligacion_monto_total CHECK (monto_total >= 0),
    CONSTRAINT chk_obligacion_monto_pagado CHECK (monto_pagado >= 0),
    CONSTRAINT chk_obligacion_saldo_pendiente CHECK (saldo_pendiente >= 0),
    CONSTRAINT chk_obligacion_pagado_le_total CHECK (monto_pagado <= monto_total),
    CONSTRAINT chk_obligacion_fechas CHECK (fecha_vencimiento >= fecha_emision),
    CONSTRAINT fk_obligacion_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_obligacion_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_estudiante)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_obligacion_concepto FOREIGN KEY (id_concepto)
        REFERENCES concepto_contable (id_concepto)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5.3 Pagos y recibos emitidos contra obligaciones de proyectos
CREATE TABLE pago_proyecto (
    id_pago INT AUTO_INCREMENT,
    id_obligacion INT NOT NULL,
    numero_recibo VARCHAR(35) NOT NULL,
    monto_abonado DECIMAL(10,2) NOT NULL,
    metodo_pago ENUM('EFECTIVO', 'TRANSFERENCIA', 'QR', 'TARJETA') NOT NULL DEFAULT 'QR',
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion VARCHAR(255) NULL,
    CONSTRAINT pk_pago_proyecto PRIMARY KEY (id_pago),
    CONSTRAINT uq_pago_numero_recibo UNIQUE (numero_recibo),
    CONSTRAINT chk_pago_monto_abonado CHECK (monto_abonado > 0),
    CONSTRAINT fk_pago_obligacion FOREIGN KEY (id_obligacion)
        REFERENCES obligacion_pago (id_obligacion)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5.4 Libro diario de movimientos contables (ingresos por cobros y egresos por jurados)
CREATE TABLE movimiento_contable (
    id_movimiento BIGINT AUTO_INCREMENT,
    id_proyecto INT NOT NULL,
    id_pago INT NULL,
    id_docente INT NULL,
    cuenta_contable VARCHAR(80) NOT NULL,
    tipo_movimiento ENUM('INGRESO', 'EGRESO') NOT NULL,
    concepto_glosa VARCHAR(240) NOT NULL,
    debe DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    haber DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    fecha_movimiento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_registro VARCHAR(100) NOT NULL DEFAULT 'sistema',
    CONSTRAINT pk_movimiento_contable PRIMARY KEY (id_movimiento),
    CONSTRAINT chk_movimiento_debe CHECK (debe >= 0),
    CONSTRAINT chk_movimiento_haber CHECK (haber >= 0),
    CONSTRAINT chk_movimiento_monto_positivo CHECK (debe > 0 OR haber > 0),
    CONSTRAINT fk_movimiento_proyecto FOREIGN KEY (id_proyecto)
        REFERENCES proyecto (id_proyecto)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimiento_pago FOREIGN KEY (id_pago)
        REFERENCES pago_proyecto (id_pago)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimiento_docente FOREIGN KEY (id_docente)
        REFERENCES docente (id_docente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 6. MÓDULO DE SEGURIDAD, CIFRADO Y BITÁCORA DE ACCESOS (2 TABLAS EN BCNF)
-- =============================================================================

-- 6.1 Cuentas de usuarios del sistema con contraseña salada (SHA-256) y CI cifrado (AES)
CREATE TABLE usuario_sistema (
    id_usuario INT AUTO_INCREMENT,
    username VARCHAR(40) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    rol_sistema ENUM('COORDINADOR', 'CONTABILIDAD', 'DOCENTE', 'ESTUDIANTE') NOT NULL,
    salt_seguridad VARCHAR(32) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    ci_cifrado VARBINARY(255) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    ultimo_acceso DATETIME NULL,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario_sistema PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_sistema_username UNIQUE (username),
    CONSTRAINT chk_usuario_sistema_activo CHECK (activo IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6.2 Bitácora de accesos, consultas de reportes, operaciones CRUD y respaldos
CREATE TABLE log_acceso_consulta (
    id_log BIGINT AUTO_INCREMENT,
    id_usuario INT NULL,
    usuario_app VARCHAR(60) NOT NULL,
    tipo_evento ENUM('LOGIN_OK', 'LOGIN_FALLIDO', 'CONSULTA_REPORTE', 'OPERACION_CRUD', 'BACKUP') NOT NULL,
    modulo VARCHAR(60) NOT NULL,
    detalle_consulta VARCHAR(300) NOT NULL,
    duracion_ms INT NOT NULL DEFAULT 0,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_log_acceso_consulta PRIMARY KEY (id_log),
    CONSTRAINT chk_log_acceso_duracion CHECK (duracion_ms >= 0),
    CONSTRAINT fk_log_acceso_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario_sistema (id_usuario)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 7. ÍNDICES SECUNDARIOS PARA OPTIMIZACIÓN DE CONSULTAS (>= 1,000 USUARIOS)
-- =============================================================================

CREATE INDEX idx_proyecto_estado_gestion
    ON proyecto (estado, gestion);

CREATE INDEX idx_proyecto_fecha_limite
    ON proyecto (fecha_limite);

CREATE INDEX idx_entrega_fecha_estado
    ON entrega (fecha_programada, estado);

CREATE INDEX idx_evaluacion_docente
    ON evaluacion (id_docente);

CREATE INDEX idx_auditoria_proyecto_fecha
    ON auditoria_proyecto (id_proyecto, fecha_evento);

-- Índices para búsquedas y filtros de alta cardinalidad (>= 1,000 usuarios)
CREATE INDEX idx_estudiante_busqueda
    ON estudiante (apellidos, nombres);

CREATE INDEX idx_estudiante_carrera_activo
    ON estudiante (id_carrera, activo);

CREATE INDEX idx_docente_busqueda
    ON docente (apellidos, nombres);

-- Índices del módulo contable
CREATE INDEX idx_obligacion_estado_venc
    ON obligacion_pago (estado_pago, fecha_vencimiento);

CREATE INDEX idx_obligacion_proyecto
    ON obligacion_pago (id_proyecto, estado_pago);

CREATE INDEX idx_pago_fecha
    ON pago_proyecto (fecha_pago);

CREATE INDEX idx_movimiento_tipo_fecha
    ON movimiento_contable (tipo_movimiento, fecha_movimiento);

-- Índice del módulo de seguridad y bitácora de accesos (índice #13)
CREATE INDEX idx_log_tipo_fecha
    ON log_acceso_consulta (tipo_evento, fecha_hora);

-- =============================================================================
-- 8. TRIGGERS DE AUDITORÍA AUTOMÁTICA (4 TRIGGERS)
-- =============================================================================

DELIMITER //

-- 6.1 Auditoría al registrar un nuevo proyecto
CREATE TRIGGER trg_proyecto_after_insert
AFTER INSERT ON proyecto
FOR EACH ROW
BEGIN
    INSERT INTO auditoria_proyecto (id_proyecto, tipo_evento, detalle, usuario_bd)
    VALUES (
        NEW.id_proyecto,
        'PROYECTO_CREADO',
        LEFT(
            CONCAT(
                'Proyecto registrado [', NEW.codigo_proyecto, '] - Gestión ',
                NEW.gestion, ' - Estado inicial: ', NEW.estado
            ),
            400
        ),
        CURRENT_USER()
    );
END //

-- 6.2 Auditoría al modificar estado o nota final de un proyecto
CREATE TRIGGER trg_proyecto_after_update
AFTER UPDATE ON proyecto
FOR EACH ROW
BEGIN
    IF (NOT (OLD.estado <=> NEW.estado)) OR (NOT (OLD.nota_final <=> NEW.nota_final)) THEN
        INSERT INTO auditoria_proyecto (id_proyecto, tipo_evento, detalle, usuario_bd)
        VALUES (
            NEW.id_proyecto,
            'CAMBIO_ESTADO_O_NOTA',
            LEFT(
                CONCAT(
                    'Proyecto [', NEW.codigo_proyecto, ']: Estado ',
                    OLD.estado, ' -> ', NEW.estado,
                    ' | Nota final: ',
                    COALESCE(CAST(OLD.nota_final AS CHAR), 'SIN_NOTA'),
                    ' -> ',
                    COALESCE(CAST(NEW.nota_final AS CHAR), 'SIN_NOTA')
                ),
                400
            ),
            CURRENT_USER()
        );
    END IF;
END //

-- 6.3 Auditoría al registrar una evaluación sobre una entrega
CREATE TRIGGER trg_evaluacion_after_insert
AFTER INSERT ON evaluacion
FOR EACH ROW
BEGIN
    DECLARE v_id_proyecto INT;
    DECLARE v_tipo_entrega VARCHAR(30);

    SELECT en.id_proyecto, en.tipo_entrega
      INTO v_id_proyecto, v_tipo_entrega
      FROM entrega en
     WHERE en.id_entrega = NEW.id_entrega;

    INSERT INTO auditoria_proyecto (id_proyecto, tipo_evento, detalle, usuario_bd)
    VALUES (
        v_id_proyecto,
        'EVALUACION_REGISTRADA',
        LEFT(
            CONCAT(
                'Evaluación registrada por docente ID ', NEW.id_docente,
                ' en entrega ', v_tipo_entrega, ' (ID ', NEW.id_entrega, '): ',
                'Nota ', FORMAT(NEW.nota_obtenida, 2),
                ' (Ponderación ', FORMAT(NEW.porcentaje_ponderacion, 2), '%)'
            ),
            400
        ),
        CURRENT_USER()
    );
END //

-- 7.4 Auditoría al registrar un pago sobre una obligación de proyecto
CREATE TRIGGER trg_pago_after_insert
AFTER INSERT ON pago_proyecto
FOR EACH ROW
BEGIN
    DECLARE v_id_proyecto INT;

    SELECT ob.id_proyecto
      INTO v_id_proyecto
      FROM obligacion_pago ob
     WHERE ob.id_obligacion = NEW.id_obligacion;

    INSERT INTO auditoria_proyecto (id_proyecto, tipo_evento, detalle, usuario_bd)
    VALUES (
        v_id_proyecto,
        'PAGO_REGISTRADO',
        LEFT(
            CONCAT(
                'Pago registrado - Recibo [', NEW.numero_recibo,
                '] - Monto Bs. ', FORMAT(NEW.monto_abonado, 2),
                ' - Método: ', NEW.metodo_pago,
                ' (Obligación ID ', NEW.id_obligacion, ')'
            ),
            400
        ),
        CURRENT_USER()
    );
END //

DELIMITER ;
