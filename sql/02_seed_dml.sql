-- =============================================================================
-- PROYECTO: Sistema de Control de Proyectos Académicos (Universidad NUR)
-- ASIGNATURA: Base de Datos I | Motor: MySQL 8.4 LTS
-- ARCHIVO: 02_seed_dml.sql
-- DESCRIPCIÓN: Carga inicial de datos realistas de la Universidad NUR
--              (Santa Cruz de la Sierra, Bolivia - Gestión 2026).
--              Cubre jerarquía temática de 3 niveles, múltiples modalidades con
--              aranceles de titulación, proyectos individuales/grupales, entregas,
--              documentos versionados, evaluaciones, módulo contable (conceptos,
--              obligaciones, pagos, libro diario) y activación de los 4 triggers.
-- =============================================================================

USE control_proyectos_academicos;

-- =============================================================================
-- 1. FACULTADES
-- =============================================================================
INSERT INTO facultad (id_facultad, codigo, nombre, activa) VALUES
(1, 'FING', 'Facultad de Ingeniería y Tecnología', 1),
(2, 'FCEE', 'Facultad de Ciencias Económicas y Empresariales', 1),
(3, 'FCHJ', 'Facultad de Ciencias Humanas, Jurídicas y Sociales', 1);

-- =============================================================================
-- 2. CARRERAS
-- =============================================================================
INSERT INTO carrera (id_carrera, id_facultad, codigo, nombre, duracion_semestres) VALUES
(1, 1, 'ING-SIS', 'Ingeniería de Sistemas', 9),
(2, 1, 'ING-IND', 'Ingeniería Industrial', 9),
(3, 2, 'ING-COM', 'Ingeniería Comercial', 8),
(4, 2, 'ADM-EMP', 'Administración de Empresas', 8),
(5, 3, 'DER',     'Derecho', 9),
(6, 3, 'PSI',     'Psicología', 8);

-- =============================================================================
-- 3. MODALIDADES DE GRADUACIÓN (CON ARANCEL BASE DE TITULACIÓN EN BS.)
-- =============================================================================
INSERT INTO modalidad_graduacion (
    id_modalidad, codigo, nombre, descripcion, nota_minima_aprobacion, arancel_base_titulacion
) VALUES
(1, 'PROYECTO_DE_GRADO',    'Proyecto de Grado',    'Diseño e implementación de una solución técnica o aplicada a una problemática real.', 51.00, 3500.00),
(2, 'TESIS_DE_GRADO',       'Tesis de Grado',       'Trabajo de investigación científica original orientado a generar nuevo conocimiento.', 51.00, 3800.00),
(3, 'TRABAJO_DIRIGIDO',     'Trabajo Dirigido',     'Intervención profesional supervisada dentro de una institución pública o privada.', 51.00, 3200.00),
(4, 'EXCELENCIA_ACADEMICA', 'Excelencia Académica', 'Modalidad de graduación por alto rendimiento y defensa de investigación aplicada.', 85.00, 2500.00);

-- =============================================================================
-- 4. ÁREAS TEMÁTICAS (JERARQUÍA RECURSIVA DE 3 NIVELES)
-- =============================================================================
-- Nivel 1: Macroáreas raíz
INSERT INTO area_tematica (id_area, id_area_padre, codigo, nombre, descripcion, nivel) VALUES
(1, NULL, 'AREA-TEC', 'Tecnología e Innovación Digital', 'Líneas de investigación en ingeniería de software, datos e infraestructura digital.', 1),
(2, NULL, 'AREA-GES', 'Gestión Empresarial y Productividad', 'Optimización operativa, finanzas, estrategia y desarrollo organizacional.', 1),
(3, NULL, 'AREA-SOC', 'Ciencias Sociales y Jurídicas', 'Estudios normativos, derechos digitales, comportamiento y desarrollo humano.', 1);

-- Nivel 2: Subáreas
INSERT INTO area_tematica (id_area, id_area_padre, codigo, nombre, descripcion, nivel) VALUES
(4, 1, 'AREA-TEC-SW',  'Ingeniería de Software y Bases de Datos', 'Arquitectura de sistemas, bases de datos relacionales y calidad de software.', 2),
(5, 1, 'AREA-TEC-IA',  'Inteligencia Artificial y Ciencia de Datos', 'Analítica predictiva, visión por computadora y minería de datos.', 2),
(6, 2, 'AREA-GES-OP',  'Logística y Optimización de Procesos', 'Mejora continua, manufactura esbelta y eficiencia operativa.', 2),
(7, 2, 'AREA-GES-FIN', 'Finanzas Corporativas y Emprendimiento', 'Evaluación financiera, modelos de negocio e inclusión financiera.', 2),
(8, 3, 'AREA-SOC-DER', 'Derecho Digital y Propiedad Intelectual', 'Regulación tecnológica, comercio electrónico y protección jurídica.', 2);

-- Nivel 3: Especialidades específicas
INSERT INTO area_tematica (id_area, id_area_padre, codigo, nombre, descripcion, nivel) VALUES
(9,  4, 'AREA-TEC-SW-WEB', 'Arquitectura Web y Sistemas Empresariales', 'Plataformas transaccionales, ERP académicos y APIs seguras.', 3),
(10, 5, 'AREA-TEC-IA-ML',  'Aprendizaje Automático Aplicado', 'Modelos supervisados y procesamiento de lenguaje natural para servicios locales.', 3),
(11, 6, 'AREA-GES-OP-CAD', 'Gestión de Cadena de Suministro 4.0', 'Trazabilidad logística e inventarios inteligentes para agroindustria cruceña.', 3),
(12, 8, 'AREA-SOC-DER-DAT','Protección de Datos Personales y Cumplimiento', 'Marco normativo de privacidad, habeas data y seguridad de la información.', 3);

-- =============================================================================
-- 5. ROLES ACADÉMICOS
-- =============================================================================
INSERT INTO rol_academico (id_rol, codigo, nombre, es_jurado, peso_evaluacion) VALUES
(1, 'TUTOR',             'Tutor Académico',      0,  0.00),
(2, 'CO_TUTOR',          'Co-Tutor Metodológico', 0,  0.00),
(3, 'PRESIDENTE_JURADO', 'Presidente de Jurado', 1, 40.00),
(4, 'VOCAL_1',           'Primer Vocal',         1, 30.00),
(5, 'VOCAL_2',           'Segundo Vocal',        1, 30.00),
(6, 'REVISOR',           'Revisor Técnico',      0,  0.00);

-- =============================================================================
-- 6. ESTUDIANTES (UNIVERSIDAD NUR - SANTA CRUZ, BOLIVIA)
-- =============================================================================
INSERT INTO estudiante (
    id_estudiante, ci, codigo_registro, nombres, apellidos, email, telefono, id_carrera, semestre_actual, activo, fecha_registro
) VALUES
(1,  '9821450-SC', 'NUR-2022-0101', 'Romina Alejandra',  'Mendoza Roca',       'romina.mendoza@nur.edu',     '70812450', 1, 9, 1, '2026-01-15 09:00:00'),
(2,  '9654321-SC', 'NUR-2022-0102', 'Mateo Andrés',      'Saucedo Vaca',       'mateo.saucedo@nur.edu',      '71023451', 1, 9, 1, '2026-01-15 09:15:00'),
(3,  '9745120-SC', 'NUR-2022-0115', 'Camila Belén',      'Justiniano Ortiz',   'camila.justiniano@nur.edu',  '72134562', 1, 9, 1, '2026-01-16 10:00:00'),
(4,  '9512890-SC', 'NUR-2021-0204', 'Diego Fernando',    'Chávez Gutiérrez',   'diego.chavez@nur.edu',       '73145673', 2, 9, 1, '2026-01-16 10:30:00'),
(5,  '9633108-SC', 'NUR-2022-0309', 'Valeria Sofía',     'Añez Melgar',        'valeria.anez@nur.edu',       '74156784', 3, 8, 1, '2026-01-18 11:00:00'),
(6,  '9418765-SC', 'NUR-2022-0310', 'Lucas Gabriel',     'Paredes Ribera',     'lucas.paredes@nur.edu',      '75167895', 3, 8, 1, '2026-01-18 11:20:00'),
(7,  '9382741-SC', 'NUR-2022-0412', 'Sofía Lorena',      'Peña Castedo',       'sofia.pena@nur.edu',         '76178906', 4, 8, 1, '2026-01-19 08:45:00'),
(8,  '9274615-SC', 'NUR-2021-0501', 'Sebastián Ignacio', 'Terceros Zambrana',  'sebastian.terceros@nur.edu', '77189017', 5, 9, 1, '2026-01-20 14:10:00'),
(9,  '9198234-SC', 'NUR-2021-0502', 'Luciana María',     'Vargas Cuéllar',     'luciana.vargas@nur.edu',     '78190128', 5, 9, 1, '2026-01-20 14:25:00'),
(10, '9887612-SC', 'NUR-2022-0603', 'Nicolás Eduardo',   'Banegas Flores',     'nicolas.banegas@nur.edu',    '70981239', 6, 8, 1, '2026-01-21 15:00:00'),
(11, '9551209-SC', 'NUR-2021-0218', 'Jorge Luis',        'Salvatierra Méndez', 'jorge.salvatierra@nur.edu',  '71992340', 2, 9, 1, '2026-01-22 16:00:00'),
(12, '9912345-SC', 'NUR-2023-0140', 'Daniela Patricia',  'Morales Serrate',    'daniela.morales@nur.edu',    '72903451', 1, 8, 1, '2026-02-01 09:30:00');

-- =============================================================================
-- 7. DOCENTES (INTERNOS Y EXTERNOS)
-- =============================================================================
INSERT INTO docente (
    id_docente, ci, nombres, apellidos, email, telefono, grado_academico, especialidad_principal, es_externo, activo, fecha_registro
) VALUES
(1, '4521890-SC', 'Carlos Alberto',  'Rojas Santistevan', 'crojas@nur.edu',            '70011223', 'M.Sc. en Ingeniería de Software',       'Arquitectura de Software y Bases de Datos', 0, 1, '2026-01-15 08:00:00'),
(2, '4632911-SC', 'María Fernanda',  'Torrez Barba',      'mtorrez@nur.edu',           '70022334', 'Ph.D. en Ciencias de la Computación',   'Inteligencia Artificial y Analítica',       0, 1, '2026-01-15 08:10:00'),
(3, '4743122-SC', 'Roberto Enrique', 'Zeballos Aguilera', 'rzeballos@nur.edu',         '70033445', 'M.Sc. en Ingeniería Industrial',        'Cadena de Suministro y Logística 4.0',      0, 1, '2026-01-15 08:20:00'),
(4, '4854233-SC', 'Patricia Elena',  'Velasco Durán',     'pvelasco@nur.edu',          '70044556', 'MBA en Finanzas Corporativas',          'Evaluación de Proyectos y Finanzas',        0, 1, '2026-01-15 08:30:00'),
(5, '4965344-SC', 'Héctor Mauricio', 'Ardaya Antelo',     'hardaya@nur.edu',           '70055667', 'Mgr. en Derecho Corporativo y Digital', 'Derecho Informático y Cumplimiento',        0, 1, '2026-01-15 08:40:00'),
(6, '5076455-SC', 'Claudia Andrea',  'Suárez Landívar',   'csuarez@nur.edu',           '70066778', 'M.Sc. en Psicología Organizacional',    'Metodología e Intervención Psicosocial',    0, 1, '2026-01-15 08:50:00'),
(7, '5187566-SC', 'Fernando Javier', 'Guzmán Parada',     'fguzman.ext@consultor.bo',  '70077889', 'M.Sc. en Ciencia de Datos',             'Machine Learning Aplicado a Industria',     1, 1, '2026-01-16 09:00:00'),
(8, '5298677-SC', 'Silvia Raquel',   'Lozano Bowles',     'slozano.ext@auditoria.bo',  '70088990', 'Mgr. en Gestión de Calidad ISO',        'Auditoría de Procesos y Operaciones',       1, 1, '2026-01-16 09:15:00');

-- =============================================================================
-- 8. ESPECIALIDADES DE DOCENTES POR ÁREA TEMÁTICA (N:M)
-- =============================================================================
INSERT INTO docente_area (id_docente, id_area, anios_experiencia) VALUES
(1, 1, 14), (1, 4, 12), (1, 9, 10),
(2, 1, 11), (2, 5, 9),  (2, 10, 7),
(3, 2, 13), (3, 6, 11), (3, 11, 8),
(4, 2, 10), (4, 7, 9),
(5, 3, 12), (5, 8, 8),  (5, 12, 6),
(6, 3, 9),
(7, 5, 8),  (7, 10, 6),
(8, 6, 10), (8, 11, 7);

-- =============================================================================
-- 9. PROYECTOS ACADÉMICOS (GESTIONES 1-2026 Y 2-2026)
--    NOTA: Al insertarse se dispara automáticamente trg_proyecto_after_insert.
-- =============================================================================
INSERT INTO proyecto (
    id_proyecto, codigo_proyecto, titulo, descripcion, id_carrera, id_modalidad, id_area,
    gestion, fecha_inicio, fecha_limite, fecha_defensa, estado, nota_final, creado_en
) VALUES
(
    1, 'PRY-2026-001',
    'Plataforma Integral de Control y Trazabilidad de Proyectos Académicos para la Universidad NUR',
    'Sistema web y de escritorio respaldado por MySQL 8.4 para gestionar el ciclo completo de proyectos de grado, entregas, tribunales y auditoría.',
    1, 1, 9, '1-2026', '2026-02-02', '2026-07-15', '2026-07-10', 'DEFENSA_PROGRAMADA', NULL, '2026-02-02 10:00:00'
),
(
    2, 'PRY-2026-002',
    'Modelo de Aprendizaje Automático para la Detección Temprana de Deserción Estudiantil Universitaria',
    'Investigación aplicada con modelos supervisados de clasificación sobre cohortes académicas para alertas preventivas de retención.',
    1, 4, 10, '1-2026', '2026-02-05', '2026-07-20', '2026-07-18', 'DEFENSA_PROGRAMADA', NULL, '2026-02-05 11:00:00'
),
(
    3, 'PRY-2026-003',
    'Optimización de Inventarios Perecederos mediante Cadena de Suministro 4.0 en el Norte Integrado',
    'Tesis orientada a reducir mermas logísticas en centros de acopio agroindustriales de Santa Cruz mediante sensores IoT y reabastecimiento dinámico.',
    2, 2, 11, '1-2026', '2026-02-10', '2026-07-25', '2026-07-22', 'DEFENSA_PROGRAMADA', NULL, '2026-02-10 09:30:00'
),
(
    4, 'PRY-2026-004',
    'Plan de Transformación Financiera Digital para PyMEs Gastronómicas de Santa Cruz de la Sierra',
    'Trabajo dirigido enfocado en la automatización del flujo de caja, pasarelas QR y análisis de rentabilidad en comercios locales.',
    3, 3, 7, '2-2026', '2026-07-20', '2026-12-18', '2026-12-12', 'DEFENSA_PROGRAMADA', NULL, '2026-07-20 10:15:00'
),
(
    5, 'PRY-2026-005',
    'Rediseño de Procesos Administrativos y Control de Indicadores KPI en Clínicas Privadas',
    'Propuesta de estandarización de flujos de atención al paciente y tablero de gestión operativa para centros médicos de segundo nivel.',
    4, 1, 6, '2-2026', '2026-07-25', '2026-12-15', NULL, 'EN_REVISION', NULL, '2026-07-25 14:00:00'
),
(
    6, 'PRY-2026-006',
    'Marco Jurídico Comparado para la Protección de Datos Personales en Servicios Cloud en Bolivia',
    'Análisis doctrinal y propuesta normativa sobre consentimiento informado, transferencia transfronteriza de datos y responsabilidad civil.',
    5, 2, 12, '2-2026', '2026-08-03', '2026-12-20', NULL, 'EN_DESARROLLO', NULL, '2026-08-03 16:00:00'
),
(
    7, 'PRY-2026-007',
    'Programa de Intervención Psicoeducativa para el Manejo del Estrés Académico en Estudiantes de Último Año',
    'Diseño de talleres cognitivo-conductuales y evaluación psicométrica previa y posterior en población universitaria cruceña.',
    6, 1, 3, '2-2026', '2026-09-01', '2026-12-20', NULL, 'PROPUESTO', NULL, '2026-09-01 11:30:00'
),
(
    8, 'PRY-2026-008',
    'Implementación de Sistema de Trazabilidad Térmica en Transporte Refrigerado Interdepartamental',
    'Trabajo dirigido interrumpido por cierre de convenio operativo con la empresa transportadora colaboradora.',
    2, 3, 6, '1-2026', '2026-02-15', '2026-07-30', NULL, 'EN_DESARROLLO', NULL, '2026-02-15 08:45:00'
);

-- =============================================================================
-- 10. ASIGNACIÓN DE ESTUDIANTES A PROYECTOS (N:M)
--     Nota: Estudiante 12 queda deliberadamente sin proyecto para pruebas NOT EXISTS.
-- =============================================================================
INSERT INTO proyecto_estudiante (id_proyecto, id_estudiante, fecha_inscripcion, estado_participacion) VALUES
(1, 1,  '2026-02-02', 'FINALIZADO'),
(1, 2,  '2026-02-02', 'FINALIZADO'),
(2, 3,  '2026-02-05', 'FINALIZADO'),
(3, 4,  '2026-02-10', 'FINALIZADO'),
(4, 5,  '2026-07-20', 'ACTIVO'),
(4, 6,  '2026-07-20', 'ACTIVO'),
(5, 7,  '2026-07-25', 'ACTIVO'),
(6, 8,  '2026-08-03', 'ACTIVO'),
(6, 9,  '2026-08-03', 'ACTIVO'),
(7, 10, '2026-09-01', 'ACTIVO'),
(8, 11, '2026-02-15', 'RETIRADO');

-- =============================================================================
-- 11. ASIGNACIÓN DE DOCENTES Y ROLES POR PROYECTO (TERNARIA)
--     Distribución diseñada para cubrir niveles de carga: ALTA, MEDIA, BAJA.
-- =============================================================================
INSERT INTO proyecto_docente_rol (id_proyecto, id_docente, id_rol, fecha_asignacion, activo) VALUES
-- Proyecto 1 (ING-SIS): Tutor=1, Co-tutor=2, Jurado: Pres=1? (No: Pres=2, V1=7, V2=3), Revisor=4
(1, 1, 1, '2026-02-03', 1),
(1, 2, 3, '2026-06-20', 1),
(1, 7, 4, '2026-06-20', 1),
(1, 3, 5, '2026-06-20', 1),

-- Proyecto 2 (ING-SIS Excelencia): Tutor=2, Jurado: Pres=1, V1=7, V2=4
(2, 2, 1, '2026-02-06', 1),
(2, 1, 3, '2026-06-25', 1),
(2, 7, 4, '2026-06-25', 1),
(2, 4, 5, '2026-06-25', 1),

-- Proyecto 3 (ING-IND): Tutor=3, Jurado: Pres=8, V1=4, V2=1
(3, 3, 1, '2026-02-11', 1),
(3, 8, 3, '2026-06-28', 1),
(3, 4, 4, '2026-06-28', 1),
(3, 1, 5, '2026-06-28', 1),

-- Proyecto 4 (ING-COM): Tutor=4, Co-tutor=3, Jurado: Pres=1, V1=5, V2=8
(4, 4, 1, '2026-07-21', 1),
(4, 3, 2, '2026-07-21', 1),
(4, 1, 3, '2026-11-10', 1),
(4, 5, 4, '2026-11-10', 1),
(4, 8, 5, '2026-11-10', 1),

-- Proyecto 5 (ADM-EMP): Tutor=4, Revisor=3
(5, 4, 1, '2026-07-26', 1),
(5, 3, 6, '2026-09-15', 1),

-- Proyecto 6 (DER): Tutor=5, Co-tutor=1
(6, 5, 1, '2026-08-04', 1),
(6, 1, 2, '2026-08-04', 1),

-- Proyecto 7 (PSI): Tutor=6
(7, 6, 1, '2026-09-02', 1),

-- Proyecto 8 (Anulado): Tutor=3 (desactivado tras anulación)
(8, 3, 1, '2026-02-16', 0);

-- =============================================================================
-- 12. ENTREGAS POR FASE (ANTICIPADAS, A TIEMPO, CON RETRASO, PENDIENTES, VENCIDAS)
-- =============================================================================
INSERT INTO entrega (
    id_entrega, id_proyecto, numero_fase, tipo_entrega, titulo_entrega,
    fecha_programada, fecha_entrega_real, estado, observaciones
) VALUES
-- Proyecto 1 (ciclo completo exitoso)
(1,  1, 1, 'PERFIL',          'Perfil y Alcance del Sistema de Control',        '2026-03-01', '2026-02-26', 'APROBADA',          'Aprobado sin observaciones mayores.'),
(2,  1, 2, 'AVANCE_1',        'Modelo Entidad-Relación y Normalización 3FN',    '2026-04-15', '2026-04-15', 'APROBADA',          'Esquema normalizado y validado.'),
(3,  1, 3, 'AVANCE_2',        'Prototipo Funcional JDBC y Reportes SQL',        '2026-05-30', '2026-06-02', 'APROBADA',          'Entregado con 3 días de retraso; funcionalidad completa.'),
(4,  1, 5, 'DOCUMENTO_FINAL', 'Documento Final Empastado y Manual Técnico',     '2026-06-30', '2026-06-29', 'APROBADA',          'Cumple formato institucional NUR.'),
(5,  1, 6, 'DEFENSA',         'Defensa Pública ante Tribunal Calificador',      '2026-07-10', '2026-07-10', 'APROBADA',          'Excelente dominio técnico y demostración en vivo.'),

-- Proyecto 2 (Excelencia Académica)
(6,  2, 1, 'PERFIL',          'Propuesta de Modelo Predictivo de Deserción',    '2026-03-05', '2026-03-01', 'APROBADA',          'Planteamiento riguroso y dataset validado.'),
(7,  2, 4, 'BORRADOR_FINAL',  'Borrador de Artículo e Informe Técnico',         '2026-06-15', '2026-06-14', 'APROBADA',          'Métricas ROC-AUC superiores a 0.91.'),
(8,  2, 6, 'DEFENSA',         'Defensa de Excelencia Académica',                '2026-07-18', '2026-07-18', 'APROBADA',          'Defensa sobresaliente con recomendación de publicación.'),

-- Proyecto 3 (Reprobado)
(9,  3, 1, 'PERFIL',          'Perfil de Tesis Logística 4.0',                  '2026-03-10', '2026-03-15', 'APROBADA',          'Aprobado tras corrección de objetivos.'),
(10, 3, 4, 'BORRADOR_FINAL',  'Borrador Final de Tesis',                        '2026-06-20', '2026-06-28', 'CON_OBSERVACIONES', 'Falta validación estadística de muestras de campo.'),
(11, 3, 6, 'DEFENSA',         'Defensa Pública de Tesis',                       '2026-07-22', '2026-07-22', 'RECHAZADA',         'Resultados experimentales insuficientes para aprobar.'),

-- Proyecto 4 (Defensa programada en diciembre 2026)
(12, 4, 1, 'PERFIL',          'Diagnóstico Financiero PyMEs Gastronómicas',     '2026-08-20', '2026-08-18', 'APROBADA',          'Convenio institucional adjunto.'),
(13, 4, 2, 'AVANCE_1',        'Diseño de Flujos de Caja y Pasarela QR',         '2026-09-30', '2026-09-30', 'APROBADA',          'Validado por la empresa anfitriona.'),
(14, 4, 5, 'DOCUMENTO_FINAL', 'Informe Final de Trabajo Dirigido',              '2026-11-15', '2026-11-14', 'APROBADA',          'Habilitado para defensa pública.'),
(15, 4, 6, 'DEFENSA',         'Defensa Pública Programada',                     '2026-12-12', NULL,         'PENDIENTE',         'Tribunal asignado y aula confirmada.'),

-- Proyecto 5 (En revisión)
(16, 5, 1, 'PERFIL',          'Perfil de Rediseño de Procesos Clínicos',        '2026-08-25', '2026-08-25', 'APROBADA',          'Aprobado en fecha.'),
(17, 5, 2, 'AVANCE_1',        'Mapeo BPMN y Catálogo de KPIs',                  '2026-10-10', '2026-10-14', 'CON_OBSERVACIONES', 'Ajustar fórmulas de tiempos de espera.'),
(18, 5, 4, 'BORRADOR_FINAL',  'Borrador Final de Proyecto de Grado',            '2026-11-18', '2026-11-18', 'ENTREGADA',         'En evaluación por revisor técnico.'),

-- Proyecto 6 (En desarrollo - incluye entrega vencida sin subir)
(19, 6, 1, 'PERFIL',          'Perfil Jurídico de Protección de Datos Cloud',   '2026-09-05', '2026-09-03', 'APROBADA',          'Marco comparado bien delimitado.'),
(20, 6, 2, 'AVANCE_1',        'Análisis Comparativo GDPR vs Normativa Andina',  '2026-10-20', NULL,         'PENDIENTE',         'Retraso reportado por recolección de jurisprudencia.'),
(21, 6, 3, 'AVANCE_2',        'Propuesta de Articulado Normativo',              '2026-12-05', NULL,         'PENDIENTE',         'Programado según cronograma vigente.'),

-- Proyecto 7 (Propuesto)
(22, 7, 1, 'PERFIL',          'Perfil de Intervención Psicoeducativa',          '2026-12-10', NULL,         'PENDIENTE',         'Pendiente de primera entrega oficial.'),

-- Proyecto 8 (Anulado)
(23, 8, 1, 'PERFIL',          'Perfil Inicial Trazabilidad Térmica',            '2026-03-15', '2026-03-15', 'RECHAZADA',         'Proyecto cancelado por desistimiento de empresa.');

-- =============================================================================
-- 13. DOCUMENTOS ADJUNTOS (CON VERSIONAMIENTO)
-- =============================================================================
INSERT INTO documento (
    id_documento, id_entrega, nombre_archivo, ruta_almacenamiento, formato, version, tamano_kb, fecha_subida
) VALUES
(1,  1,  'PRY-2026-001_Perfil_v1.pdf',              '/repositorio/2026/PRY-2026-001/perfil_v1.pdf',         'PDF',  1,  1420, '2026-02-26 15:10:00'),
(2,  2,  'PRY-2026-001_Avance1_ER_v1.pdf',          '/repositorio/2026/PRY-2026-001/avance1_v1.pdf',        'PDF',  1,  2850, '2026-04-15 17:30:00'),
(3,  3,  'PRY-2026-001_Avance2_Prototipo_v1.pdf',   '/repositorio/2026/PRY-2026-001/avance2_v1.pdf',        'PDF',  1,  3640, '2026-06-01 18:00:00'),
(4,  3,  'PRY-2026-001_Avance2_Prototipo_v2.pdf',   '/repositorio/2026/PRY-2026-001/avance2_v2.pdf',        'PDF',  2,  3910, '2026-06-02 10:20:00'),
(5,  4,  'PRY-2026-001_DocumentoFinal_v1.pdf',      '/repositorio/2026/PRY-2026-001/doc_final_v1.pdf',      'PDF',  1,  8420, '2026-06-29 14:40:00'),
(6,  5,  'PRY-2026-001_PresentacionDefensa_v1.pdf', '/repositorio/2026/PRY-2026-001/defensa_v1.pdf',        'PDF',  1,  5120, '2026-07-09 19:00:00'),

(7,  6,  'PRY-2026-002_Perfil_ML_v1.pdf',           '/repositorio/2026/PRY-2026-002/perfil_v1.pdf',         'PDF',  1,  1680, '2026-03-01 12:00:00'),
(8,  7,  'PRY-2026-002_BorradorFinal_v1.pdf',       '/repositorio/2026/PRY-2026-002/borrador_v1.pdf',       'PDF',  1,  6240, '2026-06-14 16:45:00'),
(9,  8,  'PRY-2026-002_SlidesDefensa_v1.pdf',       '/repositorio/2026/PRY-2026-002/defensa_v1.pdf',        'PDF',  1,  4890, '2026-07-17 18:10:00'),

(10, 9,  'PRY-2026-003_Perfil_Logistica_v1.pdf',    '/repositorio/2026/PRY-2026-003/perfil_v1.pdf',         'PDF',  1,  1310, '2026-03-12 09:00:00'),
(11, 9,  'PRY-2026-003_Perfil_Logistica_v2.pdf',    '/repositorio/2026/PRY-2026-003/perfil_v2.pdf',         'PDF',  2,  1540, '2026-03-15 11:30:00'),
(12, 10, 'PRY-2026-003_BorradorTesis_v1.docx',      '/repositorio/2026/PRY-2026-003/borrador_v1.docx',      'DOCX', 1,  4120, '2026-06-28 20:15:00'),
(13, 11, 'PRY-2026-003_PresentacionDefensa_v1.pdf', '/repositorio/2026/PRY-2026-003/defensa_v1.pdf',        'PDF',  1,  3100, '2026-07-21 21:00:00'),

(14, 12, 'PRY-2026-004_PerfilFinanciero_v1.pdf',    '/repositorio/2026/PRY-2026-004/perfil_v1.pdf',         'PDF',  1,  1890, '2026-08-18 10:10:00'),
(15, 13, 'PRY-2026-004_Avance1_FlujosQR_v1.pdf',    '/repositorio/2026/PRY-2026-004/avance1_v1.pdf',        'PDF',  1,  3450, '2026-09-30 16:00:00'),
(16, 14, 'PRY-2026-004_InformeFinal_v1.pdf',        '/repositorio/2026/PRY-2026-004/informe_final_v1.pdf',  'PDF',  1,  7150, '2026-11-14 14:20:00'),

(17, 16, 'PRY-2026-005_PerfilClinicas_v1.pdf',      '/repositorio/2026/PRY-2026-005/perfil_v1.pdf',         'PDF',  1,  1720, '2026-08-25 11:05:00'),
(18, 17, 'PRY-2026-005_Avance1_BPMN_v1.pdf',        '/repositorio/2026/PRY-2026-005/avance1_v1.pdf',        'PDF',  1,  2980, '2026-10-12 17:40:00'),
(19, 17, 'PRY-2026-005_Avance1_BPMN_v2.pdf',        '/repositorio/2026/PRY-2026-005/avance1_v2.pdf',        'PDF',  2,  3210, '2026-10-14 15:50:00'),
(20, 18, 'PRY-2026-005_BorradorFinal_v1.pdf',       '/repositorio/2026/PRY-2026-005/borrador_v1.pdf',       'PDF',  1,  5680, '2026-11-18 09:40:00'),

(21, 19, 'PRY-2026-006_PerfilJuridico_v1.pdf',      '/repositorio/2026/PRY-2026-006/perfil_v1.pdf',         'PDF',  1,  2040, '2026-09-03 13:15:00'),
(22, 23, 'PRY-2026-008_PerfilInicial_v1.pdf',       '/repositorio/2026/PRY-2026-008/perfil_v1.pdf',         'PDF',  1,  1180, '2026-03-15 10:00:00');

-- =============================================================================
-- 14. EVALUACIONES DE TRIBUNALES Y REVISORES
--     NOTA: Al insertarse se dispara automáticamente trg_evaluacion_after_insert.
-- =============================================================================
INSERT INTO evaluacion (
    id_evaluacion, id_entrega, id_docente, nota_obtenida, porcentaje_ponderacion, comentarios, fecha_evaluacion
) VALUES
-- Proyecto 1 - Defensa (Ponderado: 0.40*90 + 0.30*88 + 0.30*87.67 = 88.70)
(1,  5,  2, 90.00, 40.00, 'Arquitectura limpia, consultas optimizadas y excelente presentación.',       '2026-07-10 11:30:00'),
(2,  5,  7, 88.00, 30.00, 'Sólida normalización 3FN y buena cobertura de reglas de negocio.',          '2026-07-10 11:35:00'),
(3,  5,  3, 87.67, 30.00, 'Manual técnico completo y trazabilidad demostrada en vivo.',                '2026-07-10 11:40:00'),

-- Proyecto 2 - Defensa de Excelencia (Ponderado: 0.40*95 + 0.30*94 + 0.30*93.33 = 94.20)
(4,  8,  1, 95.00, 40.00, 'Trabajo sobresaliente con rigor metodológico y resultados replicables.',    '2026-07-18 11:00:00'),
(5,  8,  7, 94.00, 30.00, 'Excelente validación cruzada y selección de características.',                '2026-07-18 11:05:00'),
(6,  8,  4, 93.33, 30.00, 'Alto impacto institucional para la retención universitaria.',               '2026-07-18 11:10:00'),

-- Proyecto 3 - Defensa Reprobada (Ponderado: 0.40*45 + 0.30*44 + 0.30*44.33 = 44.50)
(7,  11, 8, 45.00, 40.00, 'Muestra de campo insuficiente y sin prueba de hipótesis concluyente.',      '2026-07-22 12:00:00'),
(8,  11, 4, 44.00, 30.00, 'Análisis costo-beneficio incompleto para el sector agroindustrial.',        '2026-07-22 12:05:00'),
(9,  11, 1, 44.33, 30.00, 'Falta validación técnica de arquitectura de sensores propuesta.',           '2026-07-22 12:10:00'),

-- Evaluaciones intermedias de seguimiento (Proyectos 4, 5 y 6)
(10, 14, 4, 84.00, 50.00, 'Informe final consistente; listo para defensa pública.',                    '2026-11-16 10:00:00'),
(11, 14, 3, 82.50, 50.00, 'Buen levantamiento de procesos financieros en PyMEs.',                      '2026-11-16 10:30:00'),
(12, 17, 4, 74.00, 50.00, 'Diagramas BPMN claros; corregir indicadores de tiempo ciclo.',              '2026-10-16 09:20:00'),
(13, 17, 3, 71.00, 50.00, 'Requiere mayor detalle en metas de reducción de espera.',                   '2026-10-16 09:45:00'),
(14, 18, 3, 78.50, 100.00,'Borrador final en revisión; mejoras sustanciales respecto al avance 1.',    '2026-11-20 15:00:00'),
(15, 19, 5, 86.00, 100.00,'Excelente enfoque jurídico comparado y bibliografía actualizada.',          '2026-09-06 16:00:00');

-- =============================================================================
-- 15. CIERRE DE ESTADOS Y NOTAS FINALES (ACTIVA trg_proyecto_after_update)
--     Dispara el trigger de auditoría CAMBIO_ESTADO_O_NOTA de forma genuina.
-- =============================================================================
UPDATE proyecto
   SET estado = 'APROBADO',
       nota_final = 88.70
 WHERE id_proyecto = 1;

UPDATE proyecto
   SET estado = 'APROBADO',
       nota_final = 94.20
 WHERE id_proyecto = 2;

UPDATE proyecto
   SET estado = 'REPROBADO',
       nota_final = 44.50
 WHERE id_proyecto = 3;

UPDATE proyecto
   SET estado = 'ANULADO',
       nota_final = NULL
 WHERE id_proyecto = 8;

-- =============================================================================
-- 16. CATÁLOGO DE CONCEPTOS CONTABLES (ARANCELES Y ESTIPENDIOS)
-- =============================================================================
INSERT INTO concepto_contable (
    id_concepto, codigo, nombre, tipo_concepto, monto_estandar, obligatorio_para_defensa, activo
) VALUES
(1, 'INSC_PERFIL',     'Inscripción de Perfil de Proyecto',      'INGRESO',  450.00, 1, 1),
(2, 'DER_TUTORIA',     'Derecho de Tutoría Académica',           'INGRESO',  650.00, 1, 1),
(3, 'DER_DEFENSA',     'Derecho de Defensa Pública',             'INGRESO',  900.00, 1, 1),
(4, 'TRAM_TITULACION', 'Trámite y Arancel Base de Titulación',   'INGRESO',    0.00, 1, 1),
(5, 'ESTIP_JURADO',    'Estipendio de Jurado Externo',           'EGRESO',   500.00, 0, 1);

-- =============================================================================
-- 17. OBLIGACIONES DE PAGO POR PROYECTO Y ESTUDIANTE (CUENTAS POR COBRAR)
--     - PRY-2026-001 y PRY-2026-002 (Aprobados): 100% PAGADOS (solventes).
--     - PRY-2026-003 (Reprobado): pagado antes de defensa.
--     - PRY-2026-004 a PRY-2026-007 (En curso): mezcla de PAGADO, PARCIAL y PENDIENTE.
--     - PRY-2026-008 (Anulado): inscripción pagada y trámite ANULADO.
-- =============================================================================
INSERT INTO obligacion_pago (
    id_obligacion, id_proyecto, id_estudiante, id_concepto,
    monto_total, monto_pagado, saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago
) VALUES
-- Proyecto 1 (PRY-2026-001 - Proyecto de Grado: Bs. 3,500) - Solvente total
(1,  1, 1, 1,  450.00,  450.00,    0.00, '2026-02-02', '2026-02-20', 'PAGADO'),
(2,  1, 1, 2,  650.00,  650.00,    0.00, '2026-02-10', '2026-03-10', 'PAGADO'),
(3,  1, 1, 3,  900.00,  900.00,    0.00, '2026-06-15', '2026-07-05', 'PAGADO'),
(4,  1, 1, 4, 3500.00, 3500.00,    0.00, '2026-02-02', '2026-06-30', 'PAGADO'),
(5,  1, 2, 3,  900.00,  900.00,    0.00, '2026-06-15', '2026-07-05', 'PAGADO'),
(6,  1, 2, 4, 3500.00, 3500.00,    0.00, '2026-02-02', '2026-06-30', 'PAGADO'),

-- Proyecto 2 (PRY-2026-002 - Excelencia Académica: Bs. 2,500) - Solvente total
(7,  2, 3, 1,  450.00,  450.00,    0.00, '2026-02-05', '2026-02-25', 'PAGADO'),
(8,  2, 3, 2,  650.00,  650.00,    0.00, '2026-02-15', '2026-03-15', 'PAGADO'),
(9,  2, 3, 3,  900.00,  900.00,    0.00, '2026-06-20', '2026-07-10', 'PAGADO'),
(10, 2, 3, 4, 2500.00, 2500.00,    0.00, '2026-02-05', '2026-07-05', 'PAGADO'),

-- Proyecto 3 (PRY-2026-003 - Tesis de Grado: Bs. 3,800) - Defendido (solvente)
(11, 3, 4, 1,  450.00,  450.00,    0.00, '2026-02-10', '2026-02-28', 'PAGADO'),
(12, 3, 4, 2,  650.00,  650.00,    0.00, '2026-02-20', '2026-03-20', 'PAGADO'),
(13, 3, 4, 3,  900.00,  900.00,    0.00, '2026-06-25', '2026-07-15', 'PAGADO'),
(14, 3, 4, 4, 3800.00, 3800.00,    0.00, '2026-02-10', '2026-07-10', 'PAGADO'),

-- Proyecto 4 (PRY-2026-004 - Trabajo Dirigido: Bs. 3,200) - Pagos parciales y pendientes
(15, 4, 5, 1,  450.00,  450.00,    0.00, '2026-07-20', '2026-08-10', 'PAGADO'),
(16, 4, 5, 2,  650.00,  650.00,    0.00, '2026-08-01', '2026-08-31', 'PAGADO'),
(17, 4, 5, 4, 3200.00, 2000.00, 1200.00, '2026-07-20', '2026-12-05', 'PARCIAL'),
(18, 4, 5, 3,  900.00,    0.00,  900.00, '2026-11-01', '2026-12-08', 'PENDIENTE'),
(19, 4, 6, 4, 3200.00, 3200.00,    0.00, '2026-07-20', '2026-12-05', 'PAGADO'),
(20, 4, 6, 3,  900.00,  450.00,  450.00, '2026-11-01', '2026-12-08', 'PARCIAL'),

-- Proyecto 5 (PRY-2026-005 - Proyecto de Grado: Bs. 3,500) - En revisión
(21, 5, 7, 1,  450.00,  450.00,    0.00, '2026-07-25', '2026-08-15', 'PAGADO'),
(22, 5, 7, 2,  650.00,  650.00,    0.00, '2026-08-05', '2026-09-05', 'PAGADO'),
(23, 5, 7, 4, 3500.00, 1750.00, 1750.00, '2026-07-25', '2026-12-10', 'PARCIAL'),
(24, 5, 7, 3,  900.00,    0.00,  900.00, '2026-11-05', '2026-12-12', 'PENDIENTE'),

-- Proyecto 6 (PRY-2026-006 - Tesis de Grado: Bs. 3,800) - En desarrollo
(25, 6, 8, 1,  450.00,  450.00,    0.00, '2026-08-03', '2026-08-25', 'PAGADO'),
(26, 6, 8, 4, 3800.00, 1000.00, 2800.00, '2026-08-03', '2026-12-15', 'PARCIAL'),
(27, 6, 9, 1,  450.00,  450.00,    0.00, '2026-08-03', '2026-08-25', 'PAGADO'),
(28, 6, 9, 4, 3800.00,    0.00, 3800.00, '2026-08-03', '2026-12-15', 'PENDIENTE'),

-- Proyecto 7 (PRY-2026-007 - Proyecto de Grado: Bs. 3,500) - Propuesto (todo pendiente)
(29, 7, 10, 1,  450.00,   0.00,  450.00, '2026-09-01', '2026-10-01', 'PENDIENTE'),
(30, 7, 10, 4, 3500.00,   0.00, 3500.00, '2026-09-01', '2026-12-15', 'PENDIENTE'),

-- Proyecto 8 (PRY-2026-008 - Trabajo Dirigido: Bs. 3,200) - Anulado
(31, 8, 11, 1,  450.00,  450.00,   0.00, '2026-02-15', '2026-03-05', 'PAGADO'),
(32, 8, 11, 4, 3200.00,    0.00,   0.00, '2026-02-15', '2026-07-15', 'ANULADO');

-- =============================================================================
-- 18. PAGOS Y RECIBOS REGISTRADOS (ACTIVA trg_pago_after_insert)
-- =============================================================================
INSERT INTO pago_proyecto (
    id_pago, id_obligacion, numero_recibo, monto_abonado, metodo_pago, fecha_pago, observacion
) VALUES
-- Pagos PRY-2026-001
(1,  1,  'REC-2026-0001',  450.00, 'QR',            '2026-02-05 10:15:00', 'Cancelación total inscripción perfil.'),
(2,  2,  'REC-2026-0002',  650.00, 'TRANSFERENCIA', '2026-02-22 14:20:00', 'Pago derecho de tutoría académica.'),
(3,  3,  'REC-2026-0003',  900.00, 'QR',            '2026-06-28 09:40:00', 'Pago derecho defensa pública est. 1.'),
(4,  4,  'REC-2026-0004', 2000.00, 'TRANSFERENCIA', '2026-03-15 11:10:00', 'Primera cuota trámite de titulación.'),
(5,  4,  'REC-2026-0005', 1500.00, 'QR',            '2026-06-20 16:05:00', 'Saldo final trámite de titulación.'),
(6,  5,  'REC-2026-0006',  900.00, 'TARJETA',       '2026-06-28 10:00:00', 'Pago derecho defensa pública est. 2.'),
(7,  6,  'REC-2026-0007', 3500.00, 'TRANSFERENCIA', '2026-06-18 15:30:00', 'Cancelación única trámite titulación est. 2.'),

-- Pagos PRY-2026-002
(8,  7,  'REC-2026-0008',  450.00, 'QR',            '2026-02-10 09:00:00', 'Pago inscripción perfil excelencia.'),
(9,  8,  'REC-2026-0009',  650.00, 'QR',            '2026-03-01 11:30:00', 'Pago derecho de tutoría.'),
(10, 9,  'REC-2026-0010',  900.00, 'TARJETA',       '2026-07-02 14:45:00', 'Pago derecho de defensa excelencia.'),
(11, 10, 'REC-2026-0011', 2500.00, 'TRANSFERENCIA', '2026-06-25 10:20:00', 'Cancelación total arancel excelencia académica.'),

-- Pagos PRY-2026-003
(12, 11, 'REC-2026-0012',  450.00, 'EFECTIVO',      '2026-02-18 08:50:00', 'Pago ventanilla caja NUR.'),
(13, 12, 'REC-2026-0013',  650.00, 'QR',            '2026-03-10 13:15:00', 'Pago derecho tutoría tesis.'),
(14, 13, 'REC-2026-0014',  900.00, 'TRANSFERENCIA', '2026-07-08 17:00:00', 'Pago habilitación defensa tesis.'),
(15, 14, 'REC-2026-0015', 3800.00, 'TRANSFERENCIA', '2026-07-01 12:10:00', 'Cancelación arancel tesis de grado.'),

-- Pagos PRY-2026-004 (parciales y totales)
(16, 15, 'REC-2026-0016',  450.00, 'QR',            '2026-07-28 09:20:00', 'Inscripción perfil trabajo dirigido.'),
(17, 16, 'REC-2026-0017',  650.00, 'QR',            '2026-08-20 15:00:00', 'Derecho tutoría trabajo dirigido.'),
(18, 17, 'REC-2026-0018', 2000.00, 'TRANSFERENCIA', '2026-10-05 11:40:00', 'Abono parcial arancel titulación est. 5.'),
(19, 19, 'REC-2026-0019', 3200.00, 'TRANSFERENCIA', '2026-10-12 16:30:00', 'Pago total arancel titulación est. 6.'),
(20, 20, 'REC-2026-0020',  450.00, 'QR',            '2026-11-10 10:15:00', 'Abono 50% derecho de defensa est. 6.'),

-- Pagos PRY-2026-005
(21, 21, 'REC-2026-0021',  450.00, 'TARJETA',       '2026-08-02 10:05:00', 'Pago inscripción perfil.'),
(22, 22, 'REC-2026-0022',  650.00, 'QR',            '2026-08-28 14:15:00', 'Pago derecho de tutoría.'),
(23, 23, 'REC-2026-0023', 1750.00, 'TRANSFERENCIA', '2026-10-20 09:50:00', 'Primera cuota 50% trámite titulación.'),

-- Pagos PRY-2026-006
(24, 25, 'REC-2026-0024',  450.00, 'QR',            '2026-08-12 16:10:00', 'Pago inscripción perfil est. 8.'),
(25, 26, 'REC-2026-0025', 1000.00, 'EFECTIVO',      '2026-10-15 11:25:00', 'Primer abono arancel tesis est. 8.'),
(26, 27, 'REC-2026-0026',  450.00, 'QR',            '2026-08-12 16:20:00', 'Pago inscripción perfil est. 9.'),

-- Pagos PRY-2026-008 (inscripción previa a anulación)
(27, 31, 'REC-2026-0027',  450.00, 'EFECTIVO',      '2026-02-20 10:30:00', 'Inscripción perfil previa a anulación.');

-- =============================================================================
-- 19. LIBRO DIARIO DE MOVIMIENTOS CONTABLES (INGRESOS Y EGRESOS DE JURADOS)
-- =============================================================================
INSERT INTO movimiento_contable (
    id_movimiento, id_proyecto, id_pago, id_docente, cuenta_contable,
    tipo_movimiento, concepto_glosa, debe, haber, fecha_movimiento, usuario_registro
) VALUES
-- Ingresos por recaudación de pagos (debe > 0, haber = 0)
(1,  1, 1,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-001 (REC-2026-0001)',  450.00, 0.00, '2026-02-05 10:15:00', 'usr_contabilidad'),
(2,  1, 2,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho tutoría PRY-2026-001 (REC-2026-0002)',     650.00, 0.00, '2026-02-22 14:20:00', 'usr_contabilidad'),
(3,  1, 3,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho defensa PRY-2026-001 (REC-2026-0003)',     900.00, 0.00, '2026-06-28 09:40:00', 'usr_contabilidad'),
(4,  1, 4,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro cuota 1 titulación PRY-2026-001 (REC-2026-0004)', 2000.00, 0.00, '2026-03-15 11:10:00', 'usr_contabilidad'),
(5,  1, 5,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro saldo titulación PRY-2026-001 (REC-2026-0005)',   1500.00, 0.00, '2026-06-20 16:05:00', 'usr_contabilidad'),
(6,  1, 6,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho defensa est. 2 PRY-2026-001 (REC-2026-0006)', 900.00, 0.00, '2026-06-28 10:00:00', 'usr_contabilidad'),
(7,  1, 7,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro titulación est. 2 PRY-2026-001 (REC-2026-0007)',  3500.00, 0.00, '2026-06-18 15:30:00', 'usr_contabilidad'),
(8,  2, 8,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-002 (REC-2026-0008)',  450.00, 0.00, '2026-02-10 09:00:00', 'usr_contabilidad'),
(9,  2, 9,  NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho tutoría PRY-2026-002 (REC-2026-0009)',     650.00, 0.00, '2026-03-01 11:30:00', 'usr_contabilidad'),
(10, 2, 10, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho defensa PRY-2026-002 (REC-2026-0010)',     900.00, 0.00, '2026-07-02 14:45:00', 'usr_contabilidad'),
(11, 2, 11, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro arancel excelencia PRY-2026-002 (REC-2026-0011)', 2500.00, 0.00, '2026-06-25 10:20:00', 'usr_contabilidad'),
(12, 3, 12, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-003 (REC-2026-0012)',  450.00, 0.00, '2026-02-18 08:50:00', 'usr_contabilidad'),
(13, 3, 13, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho tutoría PRY-2026-003 (REC-2026-0013)',     650.00, 0.00, '2026-03-10 13:15:00', 'usr_contabilidad'),
(14, 3, 14, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho defensa PRY-2026-003 (REC-2026-0014)',     900.00, 0.00, '2026-07-08 17:00:00', 'usr_contabilidad'),
(15, 3, 15, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro arancel tesis PRY-2026-003 (REC-2026-0015)',      3800.00, 0.00, '2026-07-01 12:10:00', 'usr_contabilidad'),
(16, 4, 16, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-004 (REC-2026-0016)',  450.00, 0.00, '2026-07-28 09:20:00', 'usr_contabilidad'),
(17, 4, 17, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho tutoría PRY-2026-004 (REC-2026-0017)',     650.00, 0.00, '2026-08-20 15:00:00', 'usr_contabilidad'),
(18, 4, 18, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Abono parcial titulación est. 5 PRY-2026-004 (REC-2026-0018)', 2000.00, 0.00, '2026-10-05 11:40:00', 'usr_contabilidad'),
(19, 4, 19, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro total titulación est. 6 PRY-2026-004 (REC-2026-0019)',   3200.00, 0.00, '2026-10-12 16:30:00', 'usr_contabilidad'),
(20, 4, 20, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Abono parcial defensa est. 6 PRY-2026-004 (REC-2026-0020)',     450.00, 0.00, '2026-11-10 10:15:00', 'usr_contabilidad'),
(21, 5, 21, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-005 (REC-2026-0021)',  450.00, 0.00, '2026-08-02 10:05:00', 'usr_contabilidad'),
(22, 5, 22, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro derecho tutoría PRY-2026-005 (REC-2026-0022)',     650.00, 0.00, '2026-08-28 14:15:00', 'usr_contabilidad'),
(23, 5, 23, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Abono 50% titulación PRY-2026-005 (REC-2026-0023)',     1750.00, 0.00, '2026-10-20 09:50:00', 'usr_contabilidad'),
(24, 6, 24, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil est. 8 PRY-2026-006 (REC-2026-0024)', 450.00, 0.00, '2026-08-12 16:10:00', 'usr_contabilidad'),
(25, 6, 25, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Abono parcial tesis est. 8 PRY-2026-006 (REC-2026-0025)',     1000.00, 0.00, '2026-10-15 11:25:00', 'usr_contabilidad'),
(26, 6, 26, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil est. 9 PRY-2026-006 (REC-2026-0026)', 450.00, 0.00, '2026-08-12 16:20:00', 'usr_contabilidad'),
(27, 8, 27, NULL, '1101-Caja y Bancos / Recaudación Académica', 'INGRESO', 'Cobro inscripción perfil PRY-2026-008 (REC-2026-0027)',        450.00, 0.00, '2026-02-20 10:30:00', 'usr_contabilidad'),

-- Egresos por estipendios a jurados externos en proyectos defendidos (debe = 0, haber > 0)
(28, 1, NULL, 7, '5102-Honorarios y Estipendios de Jurados', 'EGRESO', 'Estipendio jurado externo (M.Sc. Fernando Guzmán) - Defensa PRY-2026-001', 0.00, 500.00, '2026-07-12 15:00:00', 'usr_contabilidad'),
(29, 2, NULL, 7, '5102-Honorarios y Estipendios de Jurados', 'EGRESO', 'Estipendio jurado externo (M.Sc. Fernando Guzmán) - Defensa PRY-2026-002', 0.00, 500.00, '2026-07-20 15:00:00', 'usr_contabilidad'),
(30, 3, NULL, 8, '5102-Honorarios y Estipendios de Jurados', 'EGRESO', 'Estipendio jurado externo (Mgr. Silvia Lozano) - Defensa PRY-2026-003',    0.00, 500.00, '2026-07-24 15:00:00', 'usr_contabilidad');

-- =============================================================================
-- 20. USUARIOS DEL SISTEMA (HASH SHA-256 CON SAL + CIFRADO AES DE CI)
--     Clave simétrica AES demostrativa: 'NUR_BD1_AES_2026_KEY'
-- =============================================================================
INSERT INTO usuario_sistema (
    id_usuario, username, nombre_completo, rol_sistema,
    salt_seguridad, password_hash, ci_cifrado, activo, ultimo_acceso
) VALUES
(
    1, 'coordinador', 'M.Sc. Carlos Alberto Rojas', 'COORDINADOR',
    'NUR2026SALT01',
    SHA2(CONCAT('NUR2026SALT01', 'Nur2026!'), 256),
    AES_ENCRYPT('4500101-SC', 'NUR_BD1_AES_2026_KEY'),
    1, '2026-11-29 08:30:00'
),
(
    2, 'contabilidad', 'Lic. Patricia Elena Velasco', 'CONTABILIDAD',
    'NUR2026SALT02',
    SHA2(CONCAT('NUR2026SALT02', 'Cont2026!'), 256),
    AES_ENCRYPT('4500202-SC', 'NUR_BD1_AES_2026_KEY'),
    1, '2026-11-29 09:00:00'
),
(
    3, 'docente', 'Ph.D. María Fernanda Torrez', 'DOCENTE',
    'NUR2026SALT03',
    SHA2(CONCAT('NUR2026SALT03', 'Doc2026!'), 256),
    AES_ENCRYPT('4521890-SC', 'NUR_BD1_AES_2026_KEY'),
    1, '2026-11-29 09:15:00'
),
(
    4, 'estudiante', 'Romina Alejandra Mendoza', 'ESTUDIANTE',
    'NUR2026SALT04',
    SHA2(CONCAT('NUR2026SALT04', 'Est2026!'), 256),
    AES_ENCRYPT('9821450-SC', 'NUR_BD1_AES_2026_KEY'),
    1, '2026-11-29 09:30:00'
);

-- =============================================================================
-- 21. REGISTROS INICIALES EN BITÁCORA DE ACCESOS Y CONSULTAS
-- =============================================================================
INSERT INTO log_acceso_consulta (
    id_log, id_usuario, usuario_app, tipo_evento, modulo, detalle_consulta, duracion_ms, fecha_hora
) VALUES
(
    1, 1, 'coordinador', 'LOGIN_OK', 'Autenticación',
    'Inicio de sesión verificado con hash SHA-256 salado y sesión de coordinador habilitada.',
    14, '2026-11-29 08:30:00'
),
(
    2, 2, 'contabilidad', 'CONSULTA_REPORTE', 'Contabilidad',
    'Consulta de vistas vw_estado_cuenta_proyectos y vw_resumen_contable_modalidad (gestión 2026).',
    28, '2026-11-29 09:05:00'
),
(
    3, 1, 'script_backup', 'BACKUP', 'Respaldo MySQL',
    'Respaldo lógico inicial mysqldump --single-transaction verificado sobre control_proyectos_academicos.',
    420, '2026-11-29 09:45:00'
);
