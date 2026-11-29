# UNIVERSIDAD NUR
## FACULTAD DE INGENIERÍA Y TECNOLOGÍA

### BASE DE DATOS I — PROYECTO SEMESTRAL
# SISTEMA DE CONTROL DE PROYECTOS ACADÉMICOS
### Con Módulo Obligatorio de Contabilidad de Titulación y Escalabilidad Validada para ≥ 1,000 Usuarios

---

| Campo Institucional | Detalle del Proyecto |
| :--- | :--- |
| **Institución** | Universidad NUR — Santa Cruz de la Sierra, Bolivia |
| **Facultad** | Facultad de Ingeniería y Tecnología |
| **Asignatura** | Base de Datos I (Enfoque formativo de 2.º semestre) |
| **Título del Proyecto** | Sistema de Control de Proyectos Académicos (con Contabilidad de Titulación) |
| **Motor de Base de Datos** | MySQL 8.4.13 LTS (InnoDB, `utf8mb4_unicode_ci`, Docker `mysql_container`) |
| **Esquema Relacional** | `control_proyectos_academicos` — 19 tablas normalizadas en 3FN (15 académicas + 4 contables) |
| **Volumetría Validada** | 1,040 usuarios reales (912 estudiantes + 128 docentes), 208 proyectos, 432 obligaciones, 317 pagos, 380 asientos contables |
| **Objetos SQL Implementados** | 19 tablas, 6 vistas analíticas/contables, 12 índices secundarios B-Tree, 4 triggers de auditoría, 3 procedimientos almacenados ACID, 4 roles DCL |
| **Aplicación de Escritorio** | Java 17 LTS + Java Swing + JDBC (`mysql-connector-j-8.4.0.jar`) + `SimpleConnectionPool` (sin frameworks pesados, diseño claro de 2.º semestre) |
| **IDE de Desarrollo** | IntelliJ IDEA (configurado con `App` y `TestRunner`) |
| **Verificación Automatizada** | 25/25 pruebas aprobadas (17 unitarias POO/Servicios/Contabilidad + 8 de integración real en MySQL 8.4) |
| **Gestión Académica** | 2026 |

---

## 1. Mini Mundo

En la Facultad de Ingeniería y Tecnología de la **Universidad NUR**, la coordinación académica administra el ciclo de vida completo de los **proyectos académicos y trabajos de graduación** que desarrollan los estudiantes de sus distintas carreras (como Ingeniería de Sistemas, Ingeniería Industrial, Ingeniería Comercial, Administración de Empresas, Derecho y Psicología). Cada proyecto se enmarca en una carrera perteneciente a una facultad, adopta una **modalidad de graduación** reglamentada y se clasifica dentro de una **área temática jerárquica** de hasta tres niveles (macroárea, subárea y especialidad).

En cada proyecto intervienen múltiples actores: uno o hasta dos **estudiantes** responsables y un conjunto de **docentes** (de planta o consultores externos) que desempeñan **roles académicos diferenciados**, como *Tutor Académico*, *Co-Tutor Metodológico*, *Presidente de Jurado*, *Primer Vocal*, *Segundo Vocal* y *Revisor Técnico*. Durante el semestre, el proyecto atraviesa fases formales de seguimiento (*Perfil*, *Avance 1*, *Avance 2*, *Borrador Final*, *Documento Final* y *Defensa*), en las cuales se presentan **entregas** con fechas programadas y reales, **documentos versionados** (PDF o DOCX) y **evaluaciones ponderadas** emitidas por los docentes y miembros del tribunal, generando además una bitácora automática de **auditoría y trazabilidad**.

De manera inseparable al seguimiento académico, la universidad exige un **control contable obligatorio de los trámites de titulación** directamente vinculado a la modalidad de graduación elegida por el postulante:

| Modalidad de Graduación | Código | Nota Mínima de Aprobación | Arancel Base de Titulación (Bs.) |
| :--- | :--- | :---: | :---: |
| **Proyecto de Grado** | `PROYECTO_DE_GRADO` | 51.00 | Bs. 3,500.00 |
| **Tesis de Grado** | `TESIS_DE_GRADO` | 51.00 | Bs. 3,800.00 |
| **Trabajo Dirigido** | `TRABAJO_DIRIGIDO` | 51.00 | Bs. 3,200.00 |
| **Excelencia Académica** | `EXCELENCIA_ACADEMICA` | 85.00 | Bs. 2,500.00 |

Además del arancel base de titulación por modalidad, cada proyecto contempla conceptos contables institucionales reglamentados: *Inscripción de Perfil* (Bs. 450.00), *Derecho de Tutoría Académica* (Bs. 650.00), *Derecho de Defensa Pública* (Bs. 900.00) y el egreso por *Estipendio de Jurado Externo* (Bs. 500.00 por defensa). Los estudiantes pueden cancelar sus obligaciones mediante **pagos totales o en cuotas parciales** (QR, Transferencia, Tarjeta o Efectivo), recibiendo un **número de recibo único** que genera automáticamente un asiento en el **libro diario institucional** (`movimiento_contable`) y actualiza el saldo pendiente. Ningún proyecto puede pasar al estado `DEFENSA_PROGRAMADA` mientras registre deudas pendientes en conceptos obligatorios para defensa.

Finalmente, dado el crecimiento de la matrícula universitaria, el sistema debe operar con fluidez, consistencia transaccional y tiempos de respuesta bajos para un universo real **igual o superior a 1,000 usuarios activos** (validado en este proyecto con **1,040 usuarios reales**: 912 estudiantes y 128 docentes, 208 proyectos y 432 obligaciones contables).

---

## 2. Descripción del Problema

El seguimiento tradicional de proyectos académicos y trámites de titulación mediante hojas de cálculo aisladas, correos electrónicos y recibos físicos genera cuatro problemas críticos para la gestión universitaria:

1. **Dispersión y redundancia de información académica**: Los datos de facultades, carreras, estudiantes, tutores, tribunales, temas y fechas se duplican en archivos independientes sin integridad referencial, provocando inconsistencias cuando cambia un docente, se actualiza un tema o se reasigna un jurado.
2. **Ausencia de trazabilidad en avances, versiones y evaluaciones**: Resulta difícil reconstruir qué versión del documento fue observada, qué entregas se presentaron con retraso, cómo se calculó la nota final ponderada del tribunal y qué usuario modificó el estado de un proyecto.
3. **Desconexión entre control académico y control contable de titulación**: Al llevar los aranceles y recibos en planillas separadas, se producen errores de cobro (sobrepagos o montos no acordes a la modalidad de graduación), falta de visibilidad sobre la cartera por cobrar y riesgo de programar defensas públicas de estudiantes con obligaciones obligatorias impagas o de omitir el registro de estipendios a jurados externos.
4. **Cuello de botella operativo al superar los 1,000 usuarios**: Sin índices adecuados, sin reutilización de conexiones ni paginación SQL, las búsquedas de estudiantes, obligaciones y proyectos se degradan rápidamente cuando la comunidad supera el millar de participantes activos.

---

## 3. Justificación

La implementación de un sistema relacional normalizado en Tercera Forma Normal (3FN) sobre MySQL 8.4 LTS, acoplado a una aplicación de escritorio clara y directa en Java 17 + Swing, resuelve de forma estructural las deficiencias identificadas:

| Problemática Detectada | Solución Implementada en la Base de Datos y Aplicación | Beneficio Medible |
| :--- | :--- | :--- |
| Dispersión y duplicidad de datos académicos y financieros | Modelo relacional de **19 tablas en 3FN** con claves primarias, foráneas (`RESTRICT` / `CASCADE`), restricciones `UNIQUE` y `CHECK`. | Eliminación de anomalías de inserción, actualización y borrado. |
| Falta de trazabilidad histórica de proyectos y pagos | **4 triggers automáticos** (`AFTER INSERT`/`UPDATE`) sobre `proyecto`, `evaluacion` y `pago_proyecto` hacia `auditoria_proyecto`. | Registro inmutable de quién, cuándo y qué cambió (`544+` eventos auditados). |
| Errores en aranceles por modalidad, sobrepagos y defensas con deuda | **Módulo contable de 4 tablas** (`concepto_contable`, `obligacion_pago`, `pago_proyecto`, `movimiento_contable`), SP ACID `sp_registrar_pago_proyecto` y bloqueo automático de `DEFENSA_PROGRAMADA`. | Cero sobrepagos, libro diario cuadrado y 100% de control de solvencia previa a defensa. |
| Riesgo de registros parciales o corrupción ante fallos | **Transacciones ACID** en procedimientos almacenados (TCL) y en `JdbcTransactionManager` (`setAutoCommit(false)` / `commit` / `rollback`). | Operaciones compuestas atómicas (alta de proyecto, evaluación con recálculo y cobro con asiento). |
| Degradación con ≥ 1,000 usuarios activos | **12 índices secundarios B-Tree**, pool de conexiones `SimpleConnectionPool` (10 conexiones) y paginación SQL (`LIMIT 25 OFFSET ?`). | Búsquedas indexadas (`range`/`ref`) verificadas con `EXPLAIN` sobre **1,040 usuarios**. |
| Complejidad excesiva de mantenimiento para 2.º semestre | Aplicación de escritorio Java Swing sin frameworks externos, con **5 pestañas limpias**, POO y principios SOLID/KISS. | Código legible, sostenible y verificable con **25/25 pruebas automatizadas**. |

---

## 4. Objetivos

### 4.1 Objetivo General

Diseñar, normalizar, implementar y validar un **Sistema de Control de Proyectos Académicos** con módulo integrado de **Contabilidad de Trámites de Titulación**, respaldado por una base de datos relacional en 3FN sobre MySQL 8.4 LTS capaz de soportar eficientemente **≥ 1,000 usuarios activos** y operado mediante una aplicación de escritorio clara y funcional en Java 17 + Swing.

### 4.2 Objetivos Específicos

1. **Modelar y normalizar el esquema relacional** aplicando formalmente `0FN → 1FN → 2FN → 3FN` hasta obtener **19 tablas** que integren relaciones jerárquicas (`facultad → carrera`), autorreferenciales (`area_tematica`), relaciones `N:M`, una relación ternaria (`proyecto_docente_rol`) y las 4 entidades del módulo contable.
2. **Garantizar la integridad académica y financiera** mediante claves foráneas con políticas diferenciadas, restricciones `CHECK` y `UNIQUE`, **4 triggers** de auditoría automática y **3 procedimientos almacenados transaccionales ACID** (incluyendo el cobro con generación automática de asiento contable y el bloqueo de defensa ante deuda pendiente).
3. **Implementar consultas analíticas y reportes complejos** a través de **6 vistas SQL** (4 académicas y 2 financieras), consultas jerárquicas `WITH RECURSIVE`, funciones agregadas, condicionales, de fechas, de sistema y subconsultas.
4. **Asegurar el control de acceso (DCL) y la escalabilidad real** definiendo **4 roles de mínimo privilegio** (`rol_coordinador`, `rol_docente`, `rol_estudiante` y `rol_contabilidad`) y validando el rendimiento sobre **1,040 usuarios reales** mediante `EXPLAIN`, `SHOW STATUS` y `PERFORMANCE_SCHEMA`.
5. **Construir una aplicación de escritorio Java 17 + Swing de nivel 2.º semestre** aplicando POO, SOLID, `SimpleConnectionPool` y paginación SQL, validada mediante una suite de **25 pruebas automatizadas** (unitarias y de integración real con MySQL 8.4).

---

## 5. Delimitación

El alcance del proyecto queda delimitado de la siguiente manera:

| Dimensión | Incluido en el Alcance | Excluido del Alcance |
| :--- | :--- | :--- |
| **Tipo de Aplicación** | Aplicación de escritorio en **Java 17 + Java Swing + JDBC** con diseño limpio y directo adecuado para 2.º semestre. | Plataforma web de seguimiento en línea, portal móvil o microservicios REST. |
| **Gestión Académica** | Facultades, carreras, modalidades, áreas temáticas recursivas, estudiantes, docentes, proyectos, roles, entregas, metadatos de documentos versionados, evaluaciones y auditoría. | Almacenamiento binario de archivos dentro de columnas `BLOB` (se registran rutas y metadatos versionados). |
| **Gestión Contable** | Conceptos contables, aranceles base por modalidad de graduación, obligaciones por proyecto/estudiante, cobros totales o en cuotas con recibo único, libro diario (ingresos y estipendios a jurados) y bloqueo de defensa con deuda. | Facturación electrónica integrada con impuestos nacionales o pasarelas bancarias externas en tiempo real. |
| **Escala y Rendimiento** | Carga validada de **1,040 usuarios** (912 estudiantes + 128 docentes), 12 índices B-Tree, pool JDBC y paginación de 25 registros por página. | Clústeres distribuidos multi-nodo o replicación geográfica. |

---

## 6. Relevancia

El proyecto posee una triple relevancia académica, institucional y profesional:

- **Relevancia Académica**: Consolida en un caso realista todos los fundamentos de **Base de Datos I** (modelado E-R, normalización formal hasta 3FN, DDL/DML/DQL/TCL/DCL, triggers, vistas, subconsultas y análisis de rendimiento con `EXPLAIN` y `PERFORMANCE_SCHEMA`) junto con programación orientada a objetos en Java.
- **Relevancia Institucional**: Aporta transparencia académica y financiera a la Universidad NUR al unificar en una sola fuente de verdad el progreso del estudiante, la carga real de los docentes tutores/jurados y el estado de solvencia de los trámites de titulación, evitando retrasos administrativos antes de las defensas públicas.
- **Relevancia de Escalabilidad**: Demuestra que, incluso con una arquitectura de escritorio sencilla de entender para 2.º semestre, la aplicación correcta de índices B-Tree, consultas paginadas y reutilización de conexiones permite sostener con holgura a más de 1,000 usuarios reales.

---

## 7. Herramientas Sugeridas

La siguiente tabla resume el ecosistema tecnológico utilizado para desarrollar, ejecutar y auditar el proyecto:

| Categoría | Herramienta / Tecnología | Versión / Detalle | Rol en el Proyecto |
| :--- | :--- | :--- | :--- |
| **Motor SGBD** | MySQL Server (Docker `mysql_container`) | MySQL **8.4.13 LTS** (InnoDB) | Almacenamiento relacional 3FN, transacciones ACID, triggers, vistas, SPs y roles DCL. |
| **Lenguaje y Runtime** | Java SE (JDK) | **Java 17 LTS** | Desarrollo de la capa de dominio POO, servicios, repositorios JDBC y pruebas. |
| **Conectividad BD** | MySQL Connector/J + `SimpleConnectionPool` | `mysql-connector-j-8.4.0.jar` | Driver JDBC oficial y pool propio basado en `ArrayBlockingQueue` (10 conexiones reutilizables). |
| **Interfaz Gráfica** | Java Swing (`javax.swing`) | Estándar JDK 17 | Interfaz de escritorio ligera y directa con 5 pestañas operativas y controles de paginación. |
| **IDE de Desarrollo** | IntelliJ IDEA | Community / Ultimate | Edición, compilación y ejecución directa mediante `App.xml` y `TestRunner.xml`. |
| **Diagnóstico y Rendimiento** | `EXPLAIN` (Tabular/TREE/JSON), `SHOW STATUS`, `PERFORMANCE_SCHEMA` | Integrado en MySQL 8.4 | Validación de planes de ejecución, uso de índices, aciertos del Buffer Pool y latencias I/O. |
| **Automatización y Pruebas** | PowerShell (`build.ps1`, `run.ps1`) y `TestRunner` | Sin dependencias externas | Compilación limpia y ejecución de 25 pruebas unitarias y de integración real. |

---

## 8. Tópicos Clave

### 8.1 Diagrama Entidad-Relación (19 Tablas con Todas sus Columnas)

El modelo relacional físico implementado en `sql/01_schema_ddl.sql` comprende **19 tablas** agrupadas en **5 módulos funcionales** cohesivos, todas bajo el motor transaccional `InnoDB` y codificación `utf8mb4_unicode_ci`. A continuación se inserta el diagrama Entidad-Relación completo con todas las columnas, claves primarias (`PK`), claves foráneas (`FK`) y cardinalidades de las 19 tablas:

[[DIAGRAMA_ER_19_TABLAS]]

#### Submodelo Entidad-Relación Separado: Módulo de Contabilidad (Trámites de Titulación)

Para facilitar el análisis y la exposición académica de las reglas financieras sin la carga visual del resto del esquema, el siguiente subdiagrama aísla exclusivamente las **4 tablas contables en 3FN** (`concepto_contable`, `obligacion_pago`, `pago_proyecto`, `movimiento_contable`) junto con las **4 entidades académicas ancla** (`modalidad_graduacion`, `proyecto`, `estudiante`, `docente`) y sus **8 líneas de relación con cardinalidad Crow's Foot**:

[[DIAGRAMA_ER_CONTABILIDAD]]

| # | Relación Contable | Cardinalidad | Clave Foránea y Política | Función en el Trámite de Titulación |
| :-: | :--- | :-: | :--- | :--- |
| 1 | `modalidad_graduacion → proyecto` | `1 : N` | `fk_proyecto_modalidad` (`RESTRICT`) | Define el `arancel_base_titulacion` (Bs. 2,500 a Bs. 3,800) que se cobrará al proyecto. |
| 2 | `concepto_contable → obligacion_pago` | `1 : N` | `fk_obligacion_concepto` (`RESTRICT`) | Tipifica cada cargo (`INSC_PERFIL`, `DER_TUTORIA`, `DER_DEFENSA`, `TRAM_TITULACION`) y si bloquea la defensa. |
| 3 | `proyecto → obligacion_pago` | `1 : N` | `fk_obligacion_proyecto` (`CASCADE`) | Agrupa todas las cuentas por cobrar generadas para el proyecto. |
| 4 | `estudiante → obligacion_pago` | `1 : N` | `fk_obligacion_estudiante` (`RESTRICT`) | Asigna la responsabilidad financiera al estudiante titular del proyecto. |
| 5 | `obligacion_pago → pago_proyecto` | `1 : N` | `fk_pago_obligacion` (`RESTRICT`) | Permite pagos totales o en múltiples cuotas, cada uno con `numero_recibo` único. |
| 6 | `pago_proyecto → movimiento_contable` | `0..1 : N` | `fk_movimiento_pago` (`SET NULL`) | Genera automáticamente el asiento `INGRESO` en la columna `debe` del Libro Diario. |
| 7 | `proyecto → movimiento_contable` | `1 : N` | `fk_movimiento_proyecto` (`CASCADE`) | Imputa cada ingreso o egreso financiero directamente al centro de costos del proyecto. |
| 8 | `docente → movimiento_contable` | `0..N` | `fk_movimiento_docente` (`RESTRICT`) | Registra estipendios pagados a jurados externos como `EGRESO` en la columna `haber`. |

#### Resumen de las 19 Entidades por Módulo Funcional

| Módulo | # | Tabla | Clave Primaria (PK) | Rol Funcional en el Sistema |
| :--- | :---: | :--- | :--- | :--- |
| **1. Catálogos Jerárquicos** | 1 | `facultad` | `id_facultad` | Unidades académicas mayores de la Universidad NUR. |
| **1. Catálogos Jerárquicos** | 2 | `carrera` | `id_carrera` | Carreras profesionales subordinadas a una facultad (`1:N`). |
| **1. Catálogos Jerárquicos** | 3 | `modalidad_graduacion` | `id_modalidad` | Modalidades reglamentadas con nota mínima y `arancel_base_titulacion`. |
| **1. Catálogos Jerárquicos** | 4 | `area_tematica` | `id_area` | Taxonomía jerárquica recursiva (`id_area_padre`) de 3 niveles. |
| **1. Catálogos Jerárquicos** | 5 | `rol_academico` | `id_rol` | Catálogo de roles docentes (tutor, co-tutor, jurados, revisor) y peso. |
| **2. Actores Académicos** | 6 | `estudiante` | `id_estudiante` | Postulantes habilitados a proyecto de grado (912 registros). |
| **2. Actores Académicos** | 7 | `docente` | `id_docente` | Docentes de planta y consultores externos (128 registros). |
| **2. Actores Académicos** | 8 | `docente_area` | `(id_docente, id_area)` | Especialidades temáticas de cada docente (`N:M`) con años de experiencia. |
| **3. Núcleo Proyecto** | 9 | `proyecto` | `id_proyecto` | Entidad central con ciclo de vida, fechas, estado y `nota_final`. |
| **3. Núcleo Proyecto** | 10 | `proyecto_estudiante` | `(id_proyecto, id_estudiante)` | Inscripción `N:M` de 1 o 2 estudiantes por proyecto. |
| **3. Núcleo Proyecto** | 11 | `proyecto_docente_rol` | `(id_proyecto, id_docente, id_rol)` | Relación ternaria proyecto–docente–rol académico con estado activo. |
| **4. Seguimiento y Evaluación** | 12 | `entrega` | `id_entrega` | Fases programadas (1 a 6) con fechas programadas, reales y estado. |
| **4. Seguimiento y Evaluación** | 13 | `documento` | `id_documento` | Archivos versionados (`version >= 1`) adjuntos a cada entrega. |
| **4. Seguimiento y Evaluación** | 14 | `evaluacion` | `id_evaluacion` | Calificaciones ponderadas emitidas por docentes sobre entregas. |
| **4. Seguimiento y Evaluación** | 15 | `auditoria_proyecto` | `id_auditoria` | Bitácora automática alimentada por los 4 triggers del sistema. |
| **5. Contabilidad (Obligatorio)** | 16 | `concepto_contable` | `id_concepto` | Catálogo de conceptos de ingreso/egreso, monto estándar y obligatoriedad. |
| **5. Contabilidad (Obligatorio)** | 17 | `obligacion_pago` | `id_obligacion` | Cuentas por cobrar por proyecto, estudiante y concepto (saldo y estado). |
| **5. Contabilidad (Obligatorio)** | 18 | `pago_proyecto` | `id_pago` | Cobros realizados (totales o cuotas) con `numero_recibo` único y método. |
| **5. Contabilidad (Obligatorio)** | 19 | `movimiento_contable` | `id_movimiento` | Libro diario de ingresos por cobros y egresos por estipendios a jurados. |

#### Estructuras Relacionales Especiales del Modelo

| Tipo de Estructura | Tablas Involucradas | Mecanismo Implementado | Propósito en el Dominio |
| :--- | :--- | :--- | :--- |
| **Jerarquía Institucional (`1:N`)** | `facultad → carrera → estudiante / proyecto` | FKs `fk_carrera_facultad`, `fk_estudiante_carrera`, `fk_proyecto_carrera` con `ON DELETE RESTRICT`. | Organiza estudiantes y proyectos bajo la estructura orgánica real de la NUR. |
| **Relación Recursiva (Autorreferencia)** | `area_tematica (id_area_padre → id_area)` | FK autorreferencial `fk_area_padre` y `nivel BETWEEN 1 AND 5`. | Modela árboles temáticos de profundidad flexible consultados con `WITH RECURSIVE`. |
| **Relaciones `N:M` con Clave Compuesta** | `proyecto_estudiante`, `docente_area` | PKs compuestas `(id_proyecto, id_estudiante)` y `(id_docente, id_area)`. | Evita asignaciones duplicadas y guarda atributos propios de la relación (`estado_participacion`, `anios_experiencia`). |
| **Relación Ternaria con Clave Compuesta** | `proyecto_docente_rol` | PK ternaria `(id_proyecto, id_docente, id_rol)`. | Permite que un docente participe con distintos roles académicos sin duplicar el mismo rol en el mismo proyecto. |
| **Integración Académico-Contable** | `modalidad_graduacion → proyecto → obligacion_pago → pago_proyecto → movimiento_contable` | FKs encadenadas + `uq_obligacion_proyecto_est_concepto` + `uq_pago_numero_recibo`. | Vincula cada arancel a su modalidad, cada recibo a su obligación y cada cobro/estipendio al libro diario. |

#### Reglas Formales de Negocio (`RN-01` a `RN-11`)

| Código | Regla Formal de Negocio | Capa de Cumplimiento |
| :--- | :--- | :--- |
| **RN-01** | Todo proyecto debe pertenecer a una carrera, modalidad y área temática válidas, con `fecha_limite >= fecha_inicio`. | BD (`FK`, `chk_proyecto_fechas`) y Java (`Proyecto`). |
| **RN-02** | Cada proyecto debe tener entre 1 y 2 estudiantes inscritos y al menos un docente con rol `TUTOR`. | Java (`ProyectoService`) y SP `sp_registrar_proyecto_completo`. |
| **RN-03** | Las entregas de un proyecto se numeran en fases únicas del 1 al 6 (`PERFIL` a `DEFENSA`). | BD (`uq_entrega_proyecto_fase`, `chk_entrega_numero_fase`). |
| **RN-04** | Cada entrega admite múltiples documentos versionados (`version >= 1`) sin repetir número de versión. | BD (`uq_documento_entrega_version`, `chk_documento_version`). |
| **RN-05** | Un docente solo puede emitir una evaluación por entrega; la nota oscila entre `0` y `100` y la ponderación entre `> 0` y `100`, sin exceder `100%` acumulado en una entrega. | BD (`uq_evaluacion_entrega_docente`, `CHECK`) y SP `sp_registrar_evaluacion_y_recalcular`. |
| **RN-06** | Un proyecto en estado terminal (`APROBADO` o `ANULADO`) no puede cambiar de estado académico. | Java (`ProyectoService.cambiarEstado`). |
| **RN-07** | Toda creación de proyecto, cambio de estado/nota, evaluación o pago debe dejar registro automático en `auditoria_proyecto`. | BD (4 triggers `AFTER INSERT`/`AFTER UPDATE`). |
| **RN-08** | **Arancel diferenciado por modalidad**: Al crear un proyecto se generan sus obligaciones de titulación adoptando el `arancel_base_titulacion` de `modalidad_graduacion` (Bs. 3,500 / 3,800 / 3,200 / 2,500) y los conceptos obligatorios activos. | BD (`modalidad_graduacion`, `concepto_contable`) y Java (`ContabilidadService`). |
| **RN-09** | **No sobrepago ni cobro en obligación cerrada**: Ningún abono puede ser `<= 0`, superar `saldo_pendiente` ni aplicarse a una obligación en estado `PAGADO`, `EXONERADO` o `ANULADO`. | BD (`chk_obligacion_pagado_le_total`, `chk_pago_monto_abonado`, SP `sp_registrar_pago_proyecto`) y Java (`ContabilidadService`). |
| **RN-10** | **Bloqueo de defensa con deuda pendiente**: Un proyecto NO puede pasar al estado `DEFENSA_PROGRAMADA` mientras existan saldos pendientes (`> 0.00`) en conceptos con `obligatorio_para_defensa = 1`. | BD (`vw_estado_cuenta_proyectos`) y Java (`ProyectoService` + `ContabilidadService.verificarSolvenciaParaDefensa`). |
| **RN-11** | **Partida contable consistente en libro diario**: Todo cobro genera un asiento `INGRESO` (`debe > 0`, `haber = 0`) con `numero_recibo` único, y todo estipendio a jurado externo genera un asiento `EGRESO` (`debe = 0`, `haber > 0`) vinculado al docente beneficiario. | BD (`chk_movimiento_monto_positivo`, `uq_pago_numero_recibo`, SP `sp_registrar_pago_proyecto`) y Java (`ContabilidadService`). |

---

### 8.2 Normalización Completa en Tablas (`0FN → 1FN → 2FN → 3FN`)

Para garantizar la eliminación absoluta de redundancias y anomalías tanto en la gestión académica como en el módulo de contabilidad de titulación, se partió de un registro monolítico sin normalizar (`0FN`) y se aplicaron secuencialmente las reglas formales de Primera, Segunda y Tercera Forma Normal.

#### Tabla 8.2.1 — Estado Inicial Sin Normalizar (`0FN`: Planilla Maestra Monolítica)

| cod_proy | titulo_y_carrera | modalidad_y_arancel | area_completa | estudiantes_grupo | docentes_y_roles | entregas_y_notas | obligaciones_pagos_y_recibos |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `PRY-2026-001` | Control Académico / Ing. Sistemas / Fac. Ingeniería | Proyecto de Grado (Min 51, Arancel Bs. 3,500) | Tecnología > Ing. Software > Arq. Web | Romina Mendoza (9821450-SC, Sem 9); Mateo Saucedo (9654321-SC, Sem 9) | Carlos Rojas (Tutor, Planta); María Torrez (Pres. Jurado 40%); Fernando Guzmán (Vocal 1 30%, Externo) | F1 Perfil 26/02 v1.pdf; F3 Avance2 02/06 v1.pdf, v2.pdf; F6 Defensa 10/07 (90, 88, 87.67 → 88.70) | Inscripción Bs. 450 (REC-001 QR); Tutoría Bs. 650 (REC-002 Transf); Titulación Bs. 3,500 (REC-003 Bs. 2,000 QR; REC-004 Bs. 1,500 Efec); Defensa Bs. 900 (REC-005); Egreso Jurado Guzmán Bs. 500 |
| `PRY-2026-004` | Gestión Financiera PyMEs / Ing. Comercial / Fac. Cs. Económicas | Trabajo Dirigido (Min 51, Arancel Bs. 3,200) | Gestión > Finanzas Corporativas | Valeria Añez (9633108-SC, Sem 8); Lucas Paredes (9418765-SC, Sem 8) | Patricia Velasco (Tutor); Roberto Zeballos (Co-Tutor); Carlos Rojas (Pres. Jurado) | F1 Perfil 18/08 v1.pdf; F5 Informe Final 14/11 (84, 82.50); F6 Defensa Pendiente 12/12 | Inscripción Bs. 450 Pagado; Titulación Bs. 3,200 Parcial (REC-012 Bs. 1,600 QR, Saldo Bs. 1,600); Defensa Bs. 900 Pendiente |

#### Tabla 8.2.2 — Anomalías Detectadas en el Estado `0FN`

| Tipo de Anomalía | Manifestación Académica en `0FN` | Manifestación Contable en `0FN` | Riesgo Operativo |
| :--- | :--- | :--- | :--- |
| **Anomalía de Atomicidad** | Celdas multivaluadas con listas de estudiantes, docentes, fases, documentos y notas separados por `;` o `,`. | Múltiples obligaciones, pagos en cuotas y números de recibo empaquetados en una sola cadena de texto. | Imposibilita ejecutar `SUM`, `AVG`, `JOIN`, filtros por índice o validaciones `CHECK`. |
| **Anomalía de Inserción** | No se puede registrar un estudiante nuevo, un docente externo o una nueva carrera sin crear antes un proyecto. | No se puede configurar un nuevo concepto contable ni un nuevo arancel de modalidad si aún no existe un proyecto asociado. | Bloquea el alta temprana de catálogos y de los más de 1,000 usuarios institucionales. |
| **Anomalía de Actualización** | Cambiar el correo del docente `Carlos Rojas` o el nombre de la facultad obliga a editar decenas de filas donde aparece repetido. | Modificar el arancel estándar de `Proyecto de Grado` o el nombre de un concepto contable genera valores contradictorios entre filas. | Inconsistencia grave en reportes académicos y estados de cuenta. |
| **Anomalía de Eliminación** | Al eliminar o anular un proyecto único de un estudiante o carrera se pierde la información del estudiante, del tutor y del área temática. | Al anular una obligación o borrar un proyecto de prueba se perdería el historial de recibos emitidos y el respaldo del libro diario. | Pérdida irreversible de información maestra y de respaldo contable auditable. |

#### Tabla 8.2.3 — Reglas Formales de `1FN` y Descomposición `0FN → 1FN`

| Regla Formal de `1FN` | Relación Resultante en `1FN` | Clave Primaria en `1FN` | Atributos Atómicos (Sin Grupos Repetitivos) | Dependencias Residuales a Resolver en `2FN`/`3FN` |
| :--- | :--- | :--- | :--- | :--- |
| **R1-1**: Eliminar grupos repetitivos de la cabecera del proyecto. | `proyecto_1fn` | `id_proyecto` | `codigo_proyecto`, `titulo`, `descripcion`, `id_carrera`, `nombre_carrera`, `id_facultad`, `nombre_facultad`, `id_modalidad`, `nombre_modalidad`, `arancel_base`, `id_area`, `nombre_area`, `gestion`, `fecha_inicio`, `fecha_limite`, `fecha_defensa`, `estado`, `nota_final` | Transitivas: carrera → facultad, modalidad → arancel, área → nombre. |
| **R1-2**: Separar la lista de estudiantes del grupo. | `proyecto_estudiante_1fn` | `(id_proyecto, id_estudiante)` | `ci`, `codigo_registro`, `nombres`, `apellidos`, `email`, `id_carrera`, `semestre_actual`, `fecha_inscripcion`, `estado_participacion` | Parciales: los datos del estudiante dependen solo de `id_estudiante`. |
| **R1-3**: Separar la lista de docentes y sus roles en el proyecto. | `proyecto_docente_rol_1fn` | `(id_proyecto, id_docente, id_rol)` | `ci_docente`, `nombres_doc`, `apellidos_doc`, `grado_academico`, `es_externo`, `codigo_rol`, `nombre_rol`, `es_jurado`, `peso_evaluacion`, `fecha_asignacion`, `activo` | Parciales: datos docentes dependen de `id_docente`; datos de rol dependen de `id_rol`. |
| **R1-4**: Separar especialidades de docentes. | `docente_area_1fn` | `(id_docente, id_area)` | `nombres_doc`, `nombre_area`, `anios_experiencia` | Parciales: `nombres_doc` depende de `id_docente`, `nombre_area` de `id_area`. |
| **R1-5**: Desanidar entregas, documentos y evaluaciones. | `entrega_1fn`, `documento_1fn`, `evaluacion_1fn` | `id_entrega`, `id_documento`, `id_evaluacion` | Fases atómicas (1..6), un documento por fila (`version`), una evaluación por fila (`nota_obtenida`, `porcentaje_ponderacion`). | Verificar ausencia de atributos duplicados de docente o proyecto en `3FN`. |
| **R1-6**: Desanidar las obligaciones contables por proyecto y estudiante. | `obligacion_pago_1fn` | `(id_proyecto, id_estudiante, id_concepto)` | `codigo_concepto`, `nombre_concepto`, `tipo_concepto`, `monto_estandar`, `obligatorio_para_defensa`, `monto_total`, `monto_pagado`, `saldo_pendiente`, `fecha_emision`, `fecha_vencimiento`, `estado_pago` | Parciales: los atributos del concepto dependen solo de `id_concepto`. |
| **R1-7**: Desanidar cada cuota pagada y cada movimiento contable. | `pago_proyecto_1fn`, `movimiento_contable_1fn` | `id_pago`, `id_movimiento` | Recibo atómico (`numero_recibo`, `monto_abonado`, `metodo_pago`, `fecha_pago`) y asiento atómico (`cuenta_contable`, `tipo_movimiento`, `concepto_glosa`, `debe`, `haber`). | Verificar transitivas sobre modalidad/proyecto/docente en `3FN`. |

#### Tabla 8.2.4 — Análisis de Dependencias Parciales vs. Completas (`1FN → 2FN`)

| Relación en `1FN` con Clave Compuesta | Clave Candidata Compuesta | Dependencia Parcial Detectada (Viola `2FN`) | Dependencia Funcional Completa (Se Mantiene) | Tablas Resultantes en `2FN` |
| :--- | :--- | :--- | :--- | :--- |
| `proyecto_estudiante_1fn` | `(id_proyecto, id_estudiante)` | `id_estudiante → {ci, codigo_registro, nombres, apellidos, email, telefono, id_carrera, semestre_actual, activo}` | `(id_proyecto, id_estudiante) → {fecha_inscripcion, estado_participacion}` | `estudiante` + `proyecto_estudiante` |
| `proyecto_docente_rol_1fn` | `(id_proyecto, id_docente, id_rol)` | `id_docente → {ci, nombres, apellidos, email, telefono, grado_academico, especialidad_principal, es_externo, activo}` y `id_rol → {codigo, nombre, es_jurado, peso_evaluacion}` | `(id_proyecto, id_docente, id_rol) → {fecha_asignacion, activo}` | `docente` + `rol_academico` + `proyecto_docente_rol` |
| `docente_area_1fn` | `(id_docente, id_area)` | `id_docente → {datos del docente}` y `id_area → {codigo, nombre, descripcion, nivel, id_area_padre}` | `(id_docente, id_area) → {anios_experiencia}` | `docente` + `area_tematica` + `docente_area` |
| `obligacion_pago_1fn` | `(id_proyecto, id_estudiante, id_concepto)` | `id_concepto → {codigo, nombre, tipo_concepto, monto_estandar, obligatorio_para_defensa, activo}` | `(id_proyecto, id_estudiante, id_concepto) → {monto_total, monto_pagado, saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago}` (con clave subrogada `id_obligacion` + `UNIQUE`) | `concepto_contable` + `obligacion_pago` |

#### Tabla 8.2.5 — Eliminación de Dependencias Transitivas (`2FN → 3FN`)

| Relación de Origen (`2FN`) | Cadena de Dependencia Transitiva (`A → B → C`) | Problema que Provoca | Descomposición Formal en `3FN` | Tablas Finales en `3FN` |
| :--- | :--- | :--- | :--- | :--- |
| `proyecto_2fn` | `id_proyecto → id_carrera → {nombre_carrera, duracion_semestres, id_facultad}` y `id_carrera → id_facultad → {codigo_facultad, nombre_facultad}` | Repetición de datos de carrera y facultad en cada proyecto y estudiante. | Extraer `carrera` referenciando a `facultad`; `proyecto` y `estudiante` solo guardan `id_carrera`. | `facultad`, `carrera`, `proyecto`, `estudiante` |
| `proyecto_2fn` | `id_proyecto → id_modalidad → {codigo, nombre, descripcion, nota_minima_aprobacion, arancel_base_titulacion}` | Repetir el arancel base (Bs. 3,500 / 3,800 / 3,200 / 2,500) y nota mínima en cada proyecto. | Mantener el arancel base en `modalidad_graduacion`; `proyecto` solo referencia `id_modalidad`. | `modalidad_graduacion`, `proyecto` |
| `proyecto_2fn` | `id_proyecto → id_area → {codigo, nombre, nivel, id_area_padre}` | Duplicar rutas de taxonomía temática en múltiples proyectos. | Separar `area_tematica` con autorreferencia `id_area_padre`; `proyecto` solo guarda `id_area`. | `area_tematica`, `proyecto` |
| `entrega_2fn` / `documento_2fn` / `evaluacion_2fn` | `id_documento → id_entrega → id_proyecto` y `id_evaluacion → id_docente → {grado_academico, especialidad}` | Mezclar jerarquía de entrega con proyecto y duplicar datos docentes en evaluaciones. | `documento` solo referencia `id_entrega`; `evaluacion` solo referencia `id_entrega` e `id_docente`. | `entrega`, `documento`, `evaluacion` |
| `obligacion_pago` | `id_obligacion → id_concepto → {nombre_concepto, obligatorio_para_defensa}` y `id_obligacion → id_proyecto → id_modalidad → arancel_base_titulacion` | Repetir la definición del concepto o modalidad dentro de cada obligación. | `obligacion_pago` referencia únicamente `id_proyecto`, `id_estudiante`, `id_concepto` y almacena su monto histórico pactado (`monto_total`) y estado de cobro. | `concepto_contable`, `obligacion_pago` |
| `pago_proyecto` | `id_pago → id_obligacion → {id_proyecto, id_estudiante, id_concepto}` | Repetir proyecto, estudiante y concepto en cada cuota pagada. | `pago_proyecto` guarda únicamente `id_obligacion`, `numero_recibo`, `monto_abonado`, `metodo_pago`, `fecha_pago` y `observacion`. | `obligacion_pago`, `pago_proyecto` |
| `movimiento_contable` | `id_movimiento → id_pago → {numero_recibo, metodo_pago}` y `id_movimiento → id_docente → {nombre_docente, es_externo}` | Duplicar datos del recibo o del jurado externo en el libro diario. | `movimiento_contable` enlaza `id_proyecto`, `id_pago` (nullable en egresos) e `id_docente` (nullable en ingresos), conservando solo los atributos contables propios (`cuenta_contable`, `tipo_movimiento`, `concepto_glosa`, `debe`, `haber`). | `movimiento_contable`, `pago_proyecto`, `docente` |

#### Tabla 8.2.6 — Matriz de Verificación Formal 3FN de las 19 Tablas

| # | Tabla | Clave Primaria (PK) | Cumple 1FN | Cumple 2FN | Cumple 3FN | Justificación Formal |
| :---: | :--- | :--- | :---: | :---: | :---: | :--- |
| 1 | `facultad` | `id_facultad` | Sí | Sí | Sí | Todos los atributos son atómicos y dependen únicamente de `id_facultad`. |
| 2 | `carrera` | `id_carrera` | Sí | Sí | Sí | Referencia `id_facultad` sin replicar nombre o código de facultad. |
| 3 | `modalidad_graduacion` | `id_modalidad` | Sí | Sí | Sí | Centraliza `nota_minima_aprobacion` y `arancel_base_titulacion` sin transitivas. |
| 4 | `area_tematica` | `id_area` | Sí | Sí | Sí | Jerarquía recursiva limpia vía `id_area_padre` sin duplicar nombres padre. |
| 5 | `rol_academico` | `id_rol` | Sí | Sí | Sí | Catálogo atómico de roles y peso de evaluación independiente de proyectos. |
| 6 | `estudiante` | `id_estudiante` | Sí | Sí | Sí | Atributos personales atómicos; referencia `id_carrera` por FK. |
| 7 | `docente` | `id_docente` | Sí | Sí | Sí | Atributos personales y académicos dependen solo de `id_docente`. |
| 8 | `docente_area` | `(id_docente, id_area)` | Sí | Sí | Sí | `anios_experiencia` depende funcionalmente de la clave compuesta completa. |
| 9 | `proyecto` | `id_proyecto` | Sí | Sí | Sí | Solo conserva FKs a `carrera`, `modalidad_graduacion` y `area_tematica`. |
| 10 | `proyecto_estudiante` | `(id_proyecto, id_estudiante)` | Sí | Sí | Sí | `fecha_inscripcion` y `estado_participacion` dependen de ambos componentes de la PK. |
| 11 | `proyecto_docente_rol` | `(id_proyecto, id_docente, id_rol)` | Sí | Sí | Sí | `fecha_asignacion` y `activo` dependen de la terna completa. |
| 12 | `entrega` | `id_entrega` | Sí | Sí | Sí | Cada fila representa una fase atómica única `(id_proyecto, numero_fase)`. |
| 13 | `documento` | `id_documento` | Sí | Sí | Sí | Referencia solo `id_entrega`; versión única por entrega sin redundancia de proyecto. |
| 14 | `evaluacion` | `id_evaluacion` | Sí | Sí | Sí | Referencia `id_entrega` e `id_docente`; calificación única por par `(id_entrega, id_docente)`. |
| 15 | `auditoria_proyecto` | `id_auditoria` | Sí | Sí | Sí | Registro histórico inmutable dependiente únicamente de `id_auditoria`. |
| 16 | `concepto_contable` | `id_concepto` | Sí | Sí | Sí | Catálogo independiente de conceptos, tipo, monto estándar y obligatoriedad de defensa. |
| 17 | `obligacion_pago` | `id_obligacion` | Sí | Sí | Sí | Clave natural única `(id_proyecto, id_estudiante, id_concepto)`; sin atributos de catálogo duplicados. |
| 18 | `pago_proyecto` | `id_pago` | Sí | Sí | Sí | Cada cuota depende de `id_pago` y enlaza a `id_obligacion` sin duplicar estudiante ni concepto. |
| 19 | `movimiento_contable` | `id_movimiento` | Sí | Sí | Sí | Asiento atómico de libro diario referenciando `id_proyecto`, `id_pago` e `id_docente` según tipo. |

> Nota técnica sobre `obligacion_pago.saldo_pendiente`: Se mantiene sincronizado de forma atómica exclusivamente mediante el procedimiento transaccional `sp_registrar_pago_proyecto`, `ContabilidadService` y las restricciones `CHECK (saldo_pendiente >= 0)` y `CHECK (monto_pagado <= monto_total)`, constituyendo una optimización controlada y justificada para consultas rápidas de cartera y solvencia a escala de ≥ 1,000 usuarios.

---

### 8.3 Claves Foráneas, Integridad Referencial, Restricciones, Índices y Triggers

#### Diccionario de Datos Completo de las 19 Tablas (`sql/01_schema_ddl.sql`)

##### 1. Tabla `facultad`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_facultad` | `INT AUTO_INCREMENT` | NO | `PK (pk_facultad)` | Identificador único de facultad. |
| `codigo` | `VARCHAR(20)` | NO | `UNIQUE (uq_facultad_codigo)` | Código institucional (ej. `FING`, `FCEE`, `FCHJ`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (uq_facultad_nombre)` | Nombre oficial de la facultad. |
| `activa` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activa IN (0, 1))` | Indicador de vigencia administrativa. |

##### 2. Tabla `carrera`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_carrera` | `INT AUTO_INCREMENT` | NO | `PK (pk_carrera)` | Identificador único de carrera. |
| `id_facultad` | `INT` | NO | `FK -> facultad(id_facultad)` | Facultad a la que pertenece la carrera. |
| `codigo` | `VARCHAR(20)` | NO | `UNIQUE (uq_carrera_codigo)` | Código académico (ej. `ING-SIS`, `ING-IND`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (id_facultad, nombre)` | Nombre único dentro de la facultad. |
| `duracion_semestres` | `TINYINT` | NO | `CHECK (BETWEEN 4 AND 12)` | Duración reglamentaria en semestres. |

##### 3. Tabla `modalidad_graduacion`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_modalidad` | `INT AUTO_INCREMENT` | NO | `PK (pk_modalidad_graduacion)` | Identificador único de modalidad. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_modalidad_codigo)` | Código normalizado de la modalidad. |
| `nombre` | `VARCHAR(80)` | NO | `UNIQUE (uq_modalidad_nombre)` | Nombre de la modalidad (Proyecto de Grado, Tesis, etc.). |
| `descripcion` | `VARCHAR(255)` | NO | `NOT NULL` | Descripción reglamentaria de la modalidad. |
| `nota_minima_aprobacion` | `DECIMAL(5,2)` | NO | `DEFAULT 51.00`, `CHECK (0..100)` | Calificación mínima requerida para aprobar. |
| `arancel_base_titulacion` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)` | Arancel base en Bolivianos (Bs.) del trámite de titulación. |

##### 4. Tabla `area_tematica`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_area` | `INT AUTO_INCREMENT` | NO | `PK (pk_area_tematica)` | Identificador único del área temática. |
| `id_area_padre` | `INT` | SÍ | `FK -> area_tematica(id_area)` | Referencia recursiva al nodo padre (`NULL` en nivel 1). |
| `codigo` | `VARCHAR(25)` | NO | `UNIQUE (uq_area_codigo)` | Código jerárquico (ej. `AREA-TEC-SW-WEB`). |
| `nombre` | `VARCHAR(120)` | NO | `NOT NULL` | Denominación del área o subárea temática. |
| `descripcion` | `VARCHAR(255)` | SÍ | Opcional | Alcance investigativo del área. |
| `nivel` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 5)` | Profundidad jerárquica en la taxonomía. |

##### 5. Tabla `rol_academico`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_rol` | `INT AUTO_INCREMENT` | NO | `PK (pk_rol_academico)` | Identificador único del rol académico. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_rol_codigo)` | Código (`TUTOR`, `CO_TUTOR`, `PRESIDENTE_JURADO`, etc.). |
| `nombre` | `VARCHAR(60)` | NO | `UNIQUE (uq_rol_nombre)` | Nombre legible del rol docente. |
| `es_jurado` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (IN (0, 1))` | Indica si el rol integra el tribunal calificador. |
| `peso_evaluacion` | `DECIMAL(5,2)` | NO | `DEFAULT 0.00`, `CHECK (0..100)` | Peso porcentual sugerido en defensa (40%, 30%, 30%). |

##### 6. Tabla `estudiante`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_estudiante` | `INT AUTO_INCREMENT` | NO | `PK (pk_estudiante)` | Identificador único del estudiante. |
| `ci` | `VARCHAR(20)` | NO | `UNIQUE (uq_estudiante_ci)` | Cédula de identidad única. |
| `codigo_registro` | `VARCHAR(25)` | NO | `UNIQUE (uq_estudiante_codigo_registro)` | Matrícula universitaria NUR. |
| `nombres` | `VARCHAR(80)` | NO | `INDEX idx_estudiante_busqueda` | Nombres del estudiante. |
| `apellidos` | `VARCHAR(80)` | NO | `INDEX idx_estudiante_busqueda` | Apellidos del estudiante. |
| `email` | `VARCHAR(120)` | NO | `UNIQUE (uq_estudiante_email)` | Correo institucional único. |
| `telefono` | `VARCHAR(25)` | SÍ | Opcional | Teléfono de contacto. |
| `id_carrera` | `INT` | NO | `FK -> carrera(id_carrera)`, `INDEX` | Carrera en la que cursa el estudiante. |
| `semestre_actual` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 14)` | Semestre cursado actualmente. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Estado de habilitación académica. |
| `fecha_registro` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de alta en el sistema. |

##### 7. Tabla `docente`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_docente` | `INT AUTO_INCREMENT` | NO | `PK (pk_docente)` | Identificador único del docente. |
| `ci` | `VARCHAR(20)` | NO | `UNIQUE (uq_docente_ci)` | Cédula de identidad única. |
| `nombres` | `VARCHAR(80)` | NO | `INDEX idx_docente_busqueda` | Nombres del docente. |
| `apellidos` | `VARCHAR(80)` | NO | `INDEX idx_docente_busqueda` | Apellidos del docente. |
| `email` | `VARCHAR(120)` | NO | `UNIQUE (uq_docente_email)` | Correo electrónico profesional único. |
| `telefono` | `VARCHAR(25)` | SÍ | Opcional | Teléfono de contacto. |
| `grado_academico` | `VARCHAR(60)` | NO | `NOT NULL` | Título de posgrado (`M.Sc.`, `Ph.D.`, `MBA`, `Mgr.`). |
| `especialidad_principal` | `VARCHAR(120)` | NO | `NOT NULL` | Línea principal de especialización. |
| `es_externo` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (IN (0, 1))` | Distingue docentes de planta (`0`) de consultores externos (`1`). |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Estado de disponibilidad académica. |
| `fecha_registro` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de alta en el sistema. |

##### 8. Tabla `docente_area`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_docente` | `INT` | NO | `PK`, `FK -> docente(id_docente)` | Docente especializado. |
| `id_area` | `INT` | NO | `PK`, `FK -> area_tematica(id_area)` | Área temática dominada. |
| `anios_experiencia` | `TINYINT` | NO | `DEFAULT 1`, `CHECK (>= 0)` | Años de experiencia acreditados en el área. |

##### 9. Tabla `proyecto`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT AUTO_INCREMENT` | NO | `PK (pk_proyecto)` | Identificador único del proyecto. |
| `codigo_proyecto` | `VARCHAR(30)` | NO | `UNIQUE (uq_proyecto_codigo)` | Código institucional único (ej. `PRY-2026-001`). |
| `titulo` | `VARCHAR(220)` | NO | `NOT NULL` | Título oficial del proyecto de graduación. |
| `descripcion` | `TEXT` | NO | `NOT NULL` | Resumen ejecutivo y alcance del proyecto. |
| `id_carrera` | `INT` | NO | `FK -> carrera(id_carrera)` | Carrera académica responsable. |
| `id_modalidad` | `INT` | NO | `FK -> modalidad_graduacion(id_modalidad)` | Modalidad de graduación y referencia de arancel base. |
| `id_area` | `INT` | NO | `FK -> area_tematica(id_area)` | Área temática principal del trabajo. |
| `gestion` | `VARCHAR(15)` | NO | `INDEX idx_proyecto_estado_gestion` | Gestión académica (ej. `1-2026`, `2-2026`). |
| `fecha_inicio` | `DATE` | NO | `NOT NULL` | Fecha formal de inicio. |
| `fecha_limite` | `DATE` | NO | `CHECK (fecha_limite >= fecha_inicio)`, `INDEX` | Fecha límite de conclusión. |
| `fecha_defensa` | `DATE` | SÍ | Opcional | Fecha programada o ejecutada de defensa pública. |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PROPUESTO'`, `INDEX` | Valores: `PROPUESTO`, `EN_DESARROLLO`, `EN_REVISION`, `DEFENSA_PROGRAMADA`, `APROBADO`, `REPROBADO`, `ANULADO`. |
| `nota_final` | `DECIMAL(5,2)` | SÍ | `CHECK (NULL OR 0..100)` | Calificación final consolidada del tribunal. |
| `creado_en` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Marca temporal de registro inicial. |

##### 10. Tabla `proyecto_estudiante`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK -> proyecto(id_proyecto)` | Proyecto académico asignado. |
| `id_estudiante` | `INT` | NO | `PK`, `FK -> estudiante(id_estudiante)` | Estudiante integrante del proyecto. |
| `fecha_inscripcion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de inscripción al proyecto. |
| `estado_participacion` | `ENUM(...)` | NO | `DEFAULT 'ACTIVO'` | Valores: `ACTIVO`, `RETIRADO`, `FINALIZADO`. |

##### 11. Tabla `proyecto_docente_rol`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK -> proyecto(id_proyecto)` | Proyecto académico supervisado o evaluado. |
| `id_docente` | `INT` | NO | `PK`, `FK -> docente(id_docente)` | Docente designado. |
| `id_rol` | `INT` | NO | `PK`, `FK -> rol_academico(id_rol)` | Rol desempeñado en el proyecto. |
| `fecha_asignacion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de nombramiento oficial. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Vigencia de la designación. |

##### 12. Tabla `entrega`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_entrega` | `INT AUTO_INCREMENT` | NO | `PK (pk_entrega)` | Identificador único de la entrega. |
| `id_proyecto` | `INT` | NO | `FK -> proyecto`, `UNIQUE (id_proyecto, numero_fase)` | Proyecto al que corresponde la entrega. |
| `numero_fase` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 6)` | Número secuencial de fase. |
| `tipo_entrega` | `ENUM(...)` | NO | `NOT NULL` | `PERFIL`, `AVANCE_1`, `AVANCE_2`, `BORRADOR_FINAL`, `DOCUMENTO_FINAL`, `DEFENSA`. |
| `titulo_entrega` | `VARCHAR(160)` | NO | `NOT NULL` | Denominación descriptiva de la entrega. |
| `fecha_programada` | `DATE` | NO | `INDEX idx_entrega_fecha_estado` | Fecha límite planificada. |
| `fecha_entrega_real` | `DATE` | SÍ | Opcional | Fecha efectiva de presentación del estudiante. |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PENDIENTE'`, `INDEX` | `PENDIENTE`, `ENTREGADA`, `CON_OBSERVACIONES`, `APROBADA`, `RECHAZADA`. |
| `observaciones` | `TEXT` | SÍ | Opcional | Retroalimentación de revisión. |

##### 13. Tabla `documento`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_documento` | `INT AUTO_INCREMENT` | NO | `PK (pk_documento)` | Identificador único del documento. |
| `id_entrega` | `INT` | NO | `FK -> entrega`, `UNIQUE (id_entrega, version)` | Entrega a la que pertenece el archivo. |
| `nombre_archivo` | `VARCHAR(180)` | NO | `NOT NULL` | Nombre del archivo entregado. |
| `ruta_almacenamiento` | `VARCHAR(255)` | NO | `NOT NULL` | Ruta lógica en el repositorio institucional. |
| `formato` | `VARCHAR(15)` | NO | `DEFAULT 'PDF'` | Extensión o formato (`PDF`, `DOCX`). |
| `version` | `SMALLINT` | NO | `DEFAULT 1`, `CHECK (>= 1)` | Número de versión del documento en la entrega. |
| `tamano_kb` | `INT` | NO | `CHECK (> 0)` | Tamaño del archivo en kilobytes. |
| `fecha_subida` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de carga del archivo. |

##### 14. Tabla `evaluacion`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_evaluacion` | `INT AUTO_INCREMENT` | NO | `PK (pk_evaluacion)` | Identificador único de la evaluación. |
| `id_entrega` | `INT` | NO | `FK -> entrega`, `UNIQUE (id_entrega, id_docente)` | Entrega evaluada. |
| `id_docente` | `INT` | NO | `FK -> docente`, `INDEX idx_evaluacion_docente` | Docente o miembro de jurado evaluador. |
| `nota_obtenida` | `DECIMAL(5,2)` | NO | `CHECK (BETWEEN 0 AND 100)` | Calificación asignada sobre 100 puntos. |
| `porcentaje_ponderacion` | `DECIMAL(5,2)` | NO | `CHECK (> 0 AND <= 100)` | Peso porcentual de la calificación. |
| `comentarios` | `TEXT` | SÍ | Opcional | Dictamen técnico del evaluador. |
| `fecha_evaluacion` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Marca temporal de calificación. |

##### 15. Tabla `auditoria_proyecto`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_auditoria` | `BIGINT AUTO_INCREMENT` | NO | `PK (pk_auditoria_proyecto)` | Identificador secuencial de auditoría. |
| `id_proyecto` | `INT` | NO | `FK -> proyecto`, `INDEX idx_auditoria_proyecto_fecha` | Proyecto auditado. |
| `tipo_evento` | `VARCHAR(40)` | NO | `NOT NULL` | `PROYECTO_CREADO`, `CAMBIO_ESTADO_O_NOTA`, `EVALUACION_REGISTRADA`, `PAGO_REGISTRADO`. |
| `detalle` | `VARCHAR(400)` | NO | `NOT NULL` | Descripción exacta del evento registrado. |
| `usuario_bd` | `VARCHAR(100)` | NO | `NOT NULL` | Usuario efectivo de MySQL (`CURRENT_USER()`). |
| `fecha_evento` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Fecha y hora de ejecución del evento. |

##### 16. Tabla `concepto_contable` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_concepto` | `INT AUTO_INCREMENT` | NO | `PK (pk_concepto_contable)` | Identificador único del concepto contable. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_concepto_codigo)` | Código (`INSC_PERFIL`, `DER_TUTORIA`, `DER_DEFENSA`, `TRAM_TITULACION`, `ESTIP_JURADO`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (uq_concepto_nombre)` | Denominación contable del arancel o estipendio. |
| `tipo_concepto` | `ENUM('INGRESO','EGRESO')` | NO | `DEFAULT 'INGRESO'` | Naturaleza financiera del concepto. |
| `monto_estandar` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Monto tarifario estándar (`0.00` en `TRAM_TITULACION` al tomarse de la modalidad). |
| `obligatorio_para_defensa` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Define si su saldo pendiente bloquea la programación de defensa. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Vigencia del concepto en la gestión actual. |

##### 17. Tabla `obligacion_pago` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_obligacion` | `INT AUTO_INCREMENT` | NO | `PK (pk_obligacion_pago)` | Identificador único de la cuenta por cobrar. |
| `id_proyecto` | `INT` | NO | `FK -> proyecto`, `UNIQUE (id_proyecto, id_estudiante, id_concepto)` | Proyecto asociado a la obligación. |
| `id_estudiante` | `INT` | NO | `FK -> estudiante` | Estudiante titular obligado al pago. |
| `id_concepto` | `INT` | NO | `FK -> concepto_contable` | Concepto arancelario facturado. |
| `monto_total` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Monto total exigible en Bolivianos (Bs.). |
| `monto_pagado` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0 AND <= monto_total)` | Importe acumulado abonado hasta la fecha. |
| `saldo_pendiente` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Saldo vigente por cobrar (`monto_total - monto_pagado`). |
| `fecha_emision` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de emisión de la obligación. |
| `fecha_vencimiento` | `DATE` | NO | `CHECK (>= fecha_emision)`, `INDEX` | Fecha límite de pago sin mora. |
| `estado_pago` | `ENUM(...)` | NO | `DEFAULT 'PENDIENTE'`, `INDEX` | `PENDIENTE`, `PARCIAL`, `PAGADO`, `EXONERADO`, `ANULADO`. |

##### 18. Tabla `pago_proyecto` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_pago` | `INT AUTO_INCREMENT` | NO | `PK (pk_pago_proyecto)` | Identificador único del pago/abono. |
| `id_obligacion` | `INT` | NO | `FK -> obligacion_pago` (`ON DELETE RESTRICT`) | Obligación contra la que se aplica el pago. |
| `numero_recibo` | `VARCHAR(35)` | NO | `UNIQUE (uq_pago_numero_recibo)` | Número de recibo oficial irrepetible (ej. `REC-2026-10001`). |
| `monto_abonado` | `DECIMAL(10,2)` | NO | `CHECK (> 0)` | Importe recibido en la transacción. |
| `metodo_pago` | `ENUM(...)` | NO | `DEFAULT 'QR'` | `EFECTIVO`, `TRANSFERENCIA`, `QR`, `TARJETA`. |
| `fecha_pago` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Fecha y hora exacta del cobro. |
| `observacion` | `VARCHAR(255)` | SÍ | Opcional | Referencia o glosa del comprobante. |

##### 19. Tabla `movimiento_contable` (Módulo de Contabilidad — Libro Diario)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_movimiento` | `BIGINT AUTO_INCREMENT` | NO | `PK (pk_movimiento_contable)` | Número correlativo del asiento contable. |
| `id_proyecto` | `INT` | NO | `FK -> proyecto` | Proyecto centro de costo del movimiento. |
| `id_pago` | `INT` | SÍ | `FK -> pago_proyecto` (`ON DELETE SET NULL`) | Pago origen en asientos `INGRESO` (`NULL` en egresos). |
| `id_docente` | `INT` | SÍ | `FK -> docente` (`ON DELETE RESTRICT`) | Docente jurado beneficiario en asientos `EGRESO` (`NULL` en ingresos). |
| `cuenta_contable` | `VARCHAR(80)` | NO | `NOT NULL` | Cuenta contable (`1101-Caja y Bancos...` o `5102-Honorarios y Estipendios...`). |
| `tipo_movimiento` | `ENUM('INGRESO','EGRESO')` | NO | `INDEX idx_movimiento_tipo_fecha` | Clasificación del asiento diario. |
| `concepto_glosa` | `VARCHAR(240)` | NO | `NOT NULL` | Glosa contable descriptiva del asiento. |
| `debe` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)` | Monto en el Debe (positivo en ingresos). |
| `haber` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)`, `CHECK (debe > 0 OR haber > 0)` | Monto en el Haber (positivo en egresos a jurados). |
| `fecha_movimiento` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Fecha y hora de contabilización. |
| `usuario_registro` | `VARCHAR(100)` | NO | `DEFAULT 'sistema'` | Usuario responsable de registrar el asiento. |

#### Políticas de Integridad Referencial (`ON DELETE` / `ON UPDATE`)

| Política Aplicada | Relaciones (Claves Foráneas) | Justificación de Diseño |
| :--- | :--- | :--- |
| **`ON DELETE RESTRICT`** + `ON UPDATE CASCADE` | `carrera → facultad`, `area_tematica → area_tematica`, `estudiante → carrera`, `docente_area → area_tematica`, `proyecto → carrera/modalidad/area`, `proyecto_estudiante → estudiante`, `proyecto_docente_rol → docente/rol`, `evaluacion → docente`, `obligacion_pago → estudiante/concepto`, `pago_proyecto → obligacion_pago`, `movimiento_contable → docente` | Impide borrar catálogos, estudiantes, docentes o obligaciones que posean historial académico o pagos emitidos, blindando la integridad histórica y contable. |
| **`ON DELETE CASCADE`** + `ON UPDATE CASCADE` | `docente_area → docente`, `proyecto_estudiante → proyecto`, `proyecto_docente_rol → proyecto`, `entrega → proyecto`, `documento → entrega`, `evaluacion → entrega`, `auditoria_proyecto → proyecto`, `obligacion_pago → proyecto`, `movimiento_contable → proyecto` | Garantiza limpieza dependiente en entidades subordinadas de composición fuerte (sujeta a `RESTRICT` en `pago_proyecto` si el proyecto ya tiene pagos recibidos). |
| **`ON DELETE SET NULL`** + `ON UPDATE CASCADE` | `movimiento_contable → pago_proyecto` | Preserva el registro del libro diario ante un eventual ajuste administrativo excepcional sobre el pago origen. |

#### Los 12 Índices Secundarios B-Tree (Académicos, Escala ≥ 1,000 Usuarios y Contabilidad)

| # | Nombre del Índice | Tabla | Columnas Indexadas | Categoría / Propósito |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `idx_proyecto_estado_gestion` | `proyecto` | `(estado, gestion)` | Filtrado compuesto de proyectos por estado y gestión académica. |
| 2 | `idx_proyecto_fecha_limite` | `proyecto` | `(fecha_limite)` | Ordenamiento cronológico y detección de proyectos por vencer. |
| 3 | `idx_entrega_fecha_estado` | `entrega` | `(fecha_programada, estado)` | Control de calendario de entregas pendientes o vencidas. |
| 4 | `idx_evaluacion_docente` | `evaluacion` | `(id_docente)` | Consulta rápida de calificaciones emitidas por cada docente/jurado. |
| 5 | `idx_auditoria_proyecto_fecha` | `auditoria_proyecto` | `(id_proyecto, fecha_evento)` | Trazabilidad cronológica por proyecto sin escaneo completo. |
| 6 | `idx_estudiante_busqueda` | `estudiante` | `(apellidos, nombres)` | **Escala ≥ 1,000 usuarios**: búsquedas por prefijo y paginación alfabética (`LIMIT 25`). |
| 7 | `idx_estudiante_carrera_activo` | `estudiante` | `(id_carrera, activo)` | **Escala ≥ 1,000 usuarios**: conteos y filtros de estudiantes activos por carrera. |
| 8 | `idx_docente_busqueda` | `docente` | `(apellidos, nombres)` | **Escala ≥ 1,000 usuarios**: covering index en listados y vistas de carga docente. |
| 9 | `idx_obligacion_estado_venc` | `obligacion_pago` | `(estado_pago, fecha_vencimiento)` | **Contabilidad**: gestión de cartera pendiente/parcial por fecha de vencimiento. |
| 10 | `idx_obligacion_proyecto` | `obligacion_pago` | `(id_proyecto, estado_pago)` | **Contabilidad**: verificación instantánea de solvencia previa a defensa. |
| 11 | `idx_pago_fecha` | `pago_proyecto` | `(fecha_pago)` | **Contabilidad**: arqueos diarios y reportes de recaudación por rango de fechas. |
| 12 | `idx_movimiento_tipo_fecha` | `movimiento_contable` | `(tipo_movimiento, fecha_movimiento)` | **Contabilidad**: consulta de libro diario separada por ingresos y egresos. |

#### Los 4 Triggers de Auditoría Automática

| # | Nombre del Trigger | Tabla y Momento | Evento Registrado en `auditoria_proyecto` | Comportamiento Verificado |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `trg_proyecto_after_insert` | `AFTER INSERT ON proyecto` | `PROYECTO_CREADO` | Registra código, gestión, estado inicial y `CURRENT_USER()` de cada nuevo proyecto. |
| 2 | `trg_proyecto_after_update` | `AFTER UPDATE ON proyecto` | `CAMBIO_ESTADO_O_NOTA` | Usa operador null-safe `<=>` para auditar exclusivamente cambios reales en `estado` o `nota_final`. |
| 3 | `trg_evaluacion_after_insert` | `AFTER INSERT ON evaluacion` | `EVALUACION_REGISTRADA` | Resuelve el proyecto vía `entrega` y registra docente, tipo de entrega, nota y ponderación. |
| 4 | `trg_pago_after_insert` | `AFTER INSERT ON pago_proyecto` | `PAGO_REGISTRADO` | Resuelve el proyecto vía `obligacion_pago` y audita número de recibo, monto en Bs. y método de pago. |

---

### 8.4 Consultas SQL, Funciones Agregadas/Agrupadas, Condicionales, Fechas, Sistema, Subconsultas y Reportes Complejos

El script `sql/03_consultas_reportes.sql` define **6 vistas oficiales** (100% compatibles con `sql_mode = ONLY_FULL_GROUP_BY`) y una batería completa de consultas analíticas avanzadas que son consumidas directamente por los reportes polimórficos de la aplicación Java.

#### Resumen de las 6 Vistas Analíticas y Contables

| # | Vista SQL | Módulo | Técnicas SQL Clave | Uso en la Aplicación |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `vw_reporte_calificaciones` | Académico | Subconsultas derivadas separadas (evita producto cartesiano), `GROUP_CONCAT`, `COUNT`, `AVG`, `MIN`, `MAX`, `CASE WHEN`. | Reporte 1: Calificaciones y resultado académico por proyecto. |
| 2 | `vw_reporte_tutores_carga` | Académico | `LEFT JOIN` a subconsulta agregada, `COUNT(DISTINCT CASE ...)`, `AVG`, clasificación de carga (`SIN_CARGA` a `CARGA_ALTA`). | Reporte 2: Carga académica de tutores y miembros de jurado. |
| 3 | `vw_reporte_fechas_entregas` | Académico | `DATEDIFF`, `CURDATE()`, `CASE WHEN` de puntualidad (`ANTICIPADA`, `A_TIEMPO`, `CON_RETRASO`, `VENCIDA`, `PENDIENTE_EN_PLAZO`). | Reporte 3: Control de puntualidad de entregas y documentos. |
| 4 | `vw_trazabilidad_proyectos` | Auditoría | `INNER JOIN` entre `auditoria_proyecto` y `proyecto` ordenado cronológicamente. | Reporte 4: Bitácora integral de auditoría y eventos. |
| 5 | `vw_estado_cuenta_proyectos` | **Contabilidad** | Subconsultas derivadas de estudiantes y obligaciones, `SUM(CASE ...)`, `COALESCE`, evaluación automática de `estado_solvencia` (`SOLVENTE_PARA_DEFENSA` vs `CON_DEUDA_PENDIENTE`). | Reporte 5 y verificación de solvencia previa a defensa. |
| 6 | `vw_resumen_contable_modalidad` | **Contabilidad** | Agregación por `modalidad` y `gestion` cruzando obligaciones y egresos de `movimiento_contable` para calcular `balance_neto`. | Reporte 6: Resumen contable ejecutivo por modalidad y gestión. |

#### Evidencia Real Ejecutada en MySQL 8.4 — Vista `vw_resumen_contable_modalidad` (208 Proyectos, 1,040 Usuarios)

| Modalidad | Gestión | Total Proyectos | Total Aranceles (Bs.) | Total Recaudado (Bs.) | Saldo por Cobrar (Bs.) | Egresos Jurados (Bs.) | Balance Neto (Bs.) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Excelencia Académica | `1-2026` | 26 | 89,500.00 | 61,750.00 | 27,750.00 | 8,000.00 | 53,750.00 |
| Excelencia Académica | `2-2026` | 25 | 85,000.00 | 57,250.00 | 27,750.00 | 0.00 | 57,250.00 |
| Proyecto de Grado | `1-2026` | 26 | 119,900.00 | 93,400.00 | 26,500.00 | 8,000.00 | 85,400.00 |
| Proyecto de Grado | `2-2026` | 27 | 119,450.00 | 86,350.00 | 33,100.00 | 0.00 | 86,350.00 |
| Tesis de Grado | `1-2026` | 26 | 123,300.00 | 85,800.00 | 37,500.00 | 8,000.00 | 77,800.00 |
| Tesis de Grado | `2-2026` | 26 | 126,000.00 | 81,900.00 | 44,100.00 | 0.00 | 81,900.00 |
| Trabajo Dirigido | `1-2026` | 26 | 102,950.00 | 69,950.00 | 33,000.00 | 7,500.00 | 62,450.00 |
| Trabajo Dirigido | `2-2026` | 26 | 111,800.00 | 76,250.00 | 35,550.00 | 0.00 | 76,250.00 |
| **TOTAL CONSOLIDADO** | **2026** | **208** | **877,900.00** | **612,650.00** | **265,250.00** | **31,500.00** | **581,150.00** |

#### Evidencia Real Ejecutada en MySQL 8.4 — Extracto de `vw_estado_cuenta_proyectos` (Muestra Base NUR)

| Código Proyecto | Modalidad | Arancel Base (Bs.) | Total Obligaciones (Bs.) | Total Pagado (Bs.) | Saldo Pendiente (Bs.) | Estado de Solvencia |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| `PRY-2026-001` | Proyecto de Grado | 3,500.00 | 9,900.00 | 9,900.00 | 0.00 | `SOLVENTE_PARA_DEFENSA` |
| `PRY-2026-002` | Excelencia Académica | 2,500.00 | 4,500.00 | 4,500.00 | 0.00 | `SOLVENTE_PARA_DEFENSA` |
| `PRY-2026-003` | Tesis de Grado | 3,800.00 | 5,800.00 | 5,800.00 | 0.00 | `SOLVENTE_PARA_DEFENSA` |
| `PRY-2026-004` | Trabajo Dirigido | 3,200.00 | 9,300.00 | 6,750.00 | 2,550.00 | `CON_DEUDA_PENDIENTE` |
| `PRY-2026-005` | Proyecto de Grado | 3,500.00 | 5,500.00 | 2,850.00 | 2,650.00 | `CON_DEUDA_PENDIENTE` |
| `PRY-2026-006` | Tesis de Grado | 3,800.00 | 8,500.00 | 1,900.00 | 6,600.00 | `CON_DEUDA_PENDIENTE` |
| `PRY-2026-007` | Proyecto de Grado | 3,500.00 | 3,950.00 | 0.00 | 3,950.00 | `CON_DEUDA_PENDIENTE` |
| `PRY-2026-008` | Trabajo Dirigido | 3,200.00 | 450.00 | 450.00 | 0.00 | `SOLVENTE_PARA_DEFENSA` |

#### Cobertura de Funciones SQL y Consultas Avanzadas (`sql/03_consultas_reportes.sql`)

| Categoría SQL | Funciones / Cláusulas Implementadas | Aplicación Concreta en el Proyecto |
| :--- | :--- | :--- |
| **Agregadas y Agrupadas** | `COUNT`, `COUNT(DISTINCT)`, `AVG`, `SUM`, `MIN`, `MAX`, `GROUP_CONCAT`, `GROUP BY`, `HAVING` | Estadísticas por facultad/carrera, volumen documental (`SUM(tamano_kb)`), recaudación por modalidad y carga docente. |
| **Condicionales** | `CASE WHEN`, `IF`, `COALESCE`, `IFNULL` | Semáforo ejecutivo de proyectos, resultado académico con distinción (`>= 90`), vinculación docente y solvencia para defensa. |
| **Funciones de Fechas** | `CURDATE()`, `NOW()`, `DATEDIFF`, `TIMESTAMPDIFF`, `DATE_ADD`, `DATE_FORMAT` | Cálculo de días de retraso/adelanto en entregas, duración en meses del proyecto y prórroga máxima de 30 días. |
| **Funciones de Sistema** | `VERSION()`, `DATABASE()`, `CURRENT_USER()`, `USER()`, `CONNECTION_ID()`, `LAST_INSERT_ID()` | Diagnóstico en vivo en la barra de estado de la app Swing, auditoría de usuario en triggers y encadenamiento en SPs. |
| **Subconsultas** | Escalares (`> AVG`), correlacionadas (`COUNT(*) > 1`), `IN`, `EXISTS`, `NOT EXISTS` y derivadas | Proyectos sobre el promedio, entregas multiversión, jurados de Ingeniería, estudiantes sin proyecto y proyectos ya evaluados. |
| **Consultas Recursivas** | `WITH RECURSIVE jerarquia_areas` (`UNION ALL`) | Construcción de la ruta completa de 3 niveles (ej. `Tecnología e Innovación Digital > Ingeniería de Software y Bases de Datos > Arquitectura Web y Sistemas Empresariales`). |

---

### 8.5 Transacciones (ACID / TCL / JDBC) y Seguridad de Acceso (DCL)

#### Procedimientos Almacenados Transaccionales (`sql/04_transacciones_seguridad.sql`)

| # | Procedimiento Almacenado | Operaciones Atómicas Dentro de `START TRANSACTION ... COMMIT` | Validaciones Fail-Fast y Manejo de Errores (`ROLLBACK`) |
| :---: | :--- | :--- | :--- |
| 1 | `sp_registrar_proyecto_completo` | 1) Inserta `proyecto`; 2) Inscribe en `proyecto_estudiante`; 3) Asigna tutor en `proyecto_docente_rol`; 4) Programa fase 1 (`PERFIL`) en `entrega`. | Valida `fecha_limite >= fecha_inicio` y existencia del rol `TUTOR`; `EXIT HANDLER FOR SQLEXCEPTION` ejecuta `ROLLBACK` y `RESIGNAL`. |
| 2 | `sp_registrar_evaluacion_y_recalcular` | 1) Bloquea entrega con `SELECT ... FOR UPDATE`; 2) Inserta en `evaluacion`; 3) Recalcula promedio ponderado; 4) Si es `DEFENSA` al 100%, cierra `nota_final` y estado (`APROBADO`/`REPROBADO`). | Valida nota `0..100`, ponderación `>0..100` y suma de ponderaciones `<= 100%`; `ROLLBACK` total ante error. |
| 3 | `sp_registrar_pago_proyecto` | 1) Bloquea `obligacion_pago` con `FOR UPDATE`; 2) Inserta recibo en `pago_proyecto` (dispara `trg_pago_after_insert`); 3) Actualiza `monto_pagado`, `saldo_pendiente` y `estado_pago` (`PARCIAL`/`PAGADO`); 4) Inserta asiento `INGRESO` en `movimiento_contable`. | Rechaza montos `<= 0`, recibo vacío, método inválido, obligación cerrada (`PAGADO`/`EXONERADO`/`ANULADO`) o sobrepago (`> saldo_pendiente`); `ROLLBACK` garantizado. |

#### Evidencia Real de `SAVEPOINT` y `ROLLBACK` Parcial/Total

El script `04_transacciones_seguridad.sql` ejecuta una demostración verificable con dos puntos de guardado (`sp_proyecto_insertado` y `sp_entrega_insertada`), aplicando `ROLLBACK TO SAVEPOINT sp_proyecto_insertado` (revierte la entrega conservando el proyecto dentro de la transacción activa) y finalmente `ROLLBACK` total para no contaminar los datos semilla:

```text
+------------------+------------------+
| codigo_proyecto  | entregas_activas |
+------------------+------------------+
| PRY-2026-DEMO-TX |                0 |
+------------------+------------------+
```

#### Garantías ACID en la Capa Java (`JdbcTransactionManager`)

| Propiedad ACID | Implementación en `JdbcTransactionManager` + MySQL InnoDB |
| :--- | :--- |
| **Atomicidad** | Desactiva `autoCommit` (`setAutoCommit(false)`), comparte la conexión vía `ThreadLocal<Connection>` entre todos los repositorios participantes y ejecuta `commit()` al terminar o `rollback()` ante cualquier excepción. |
| **Consistencia** | Combina validaciones fail-fast en servicios/entidades con restricciones `CHECK`, `UNIQUE`, `FK` y bloqueos `FOR UPDATE` en InnoDB. |
| **Aislamiento** | Usa el nivel transaccional InnoDB (`REPEATABLE READ` por defecto en MySQL 8.4) y bloqueos de fila `FOR UPDATE` en pagos y evaluaciones concurrentes. |
| **Durabilidad** | Una vez confirmado `commit()`, el registro queda persistido en los logs de redo de InnoDB y auditado automáticamente por triggers. |

#### Seguridad de Acceso Basada en Roles (DCL — Principio de Mínimo Privilegio)

| Rol DCL | Usuario MySQL Asignado | Privilegios Otorgados (`GRANT` / `REVOKE`) | Restricciones de Seguridad |
| :--- | :--- | :--- | :--- |
| **`rol_coordinador`** | `usr_coordinador@%` | `SELECT, INSERT, UPDATE, DELETE, EXECUTE` sobre `control_proyectos_academicos.*`. | Sin privilegios administrativos globales (`SUPER`, `DROP DATABASE`, `GRANT OPTION`). |
| **`rol_docente`** | `usr_docente@%` | `SELECT` en todo el esquema, `UPDATE` en `entrega`, `INSERT, UPDATE` en `evaluacion`, `EXECUTE` en `sp_registrar_evaluacion_y_recalcular`. | No puede modificar proyectos, eliminar documentos ni alterar tablas contables. |
| **`rol_estudiante`** | `usr_estudiante@%` | `SELECT` en catálogos, `proyecto`, `proyecto_estudiante`, `entrega`, `documento` y 2 vistas académicas; `INSERT` en `documento`. | `REVOKE DELETE ON documento` verificado explícitamente; sin acceso a evaluaciones ni a tablas contables. |
| **`rol_contabilidad`** | `usr_contabilidad@%` | `SELECT` en catálogos de soporte, actores, proyectos y las 2 vistas contables; `SELECT, INSERT, UPDATE` en `obligacion_pago`; `SELECT, INSERT` en `pago_proyecto` y `movimiento_contable`; `EXECUTE` en `sp_registrar_pago_proyecto`. | No puede borrar recibos ni asientos del libro diario (`DELETE` denegado) ni modificar notas o evaluaciones académicas. |

Extracto verificado de `SHOW GRANTS FOR 'usr_contabilidad'@'%' USING 'rol_contabilidad'` en MySQL 8.4.13:

```text
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`movimiento_contable` TO `usr_contabilidad`@`%`
GRANT SELECT, INSERT, UPDATE ON `control_proyectos_academicos`.`obligacion_pago` TO `usr_contabilidad`@`%`
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`pago_proyecto` TO `usr_contabilidad`@`%`
GRANT SELECT ON `control_proyectos_academicos`.`vw_estado_cuenta_proyectos` TO `usr_contabilidad`@`%`
GRANT SELECT ON `control_proyectos_academicos`.`vw_resumen_contable_modalidad` TO `usr_contabilidad`@`%`
GRANT EXECUTE ON PROCEDURE `control_proyectos_academicos`.`sp_registrar_pago_proyecto` TO `usr_contabilidad`@`%`
```

---

### 8.6 Rendimiento y Escalabilidad Real con ≥ 1,000 Usuarios (`EXPLAIN`, `SHOW STATUS`, `PERFORMANCE_SCHEMA`)

Mediante el script idempotente y transaccional `sql/06_seed_1000_usuarios.sql`, se pobló la base de datos con una comunidad universitaria superior a los 1,000 usuarios reales y se ejecutó `ANALYZE TABLE` seguido del diagnóstico integral `sql/05_analisis_rendimiento.sql`.

#### Volumetría Real Cargada y Verificada en MySQL 8.4.13

| Indicador de Escala | Registros Reales | Composición / Distribución |
| :--- | :---: | :--- |
| **Total Estudiantes** (`estudiante`) | **912** | 12 semilla base + 900 carga masiva en las 6 carreras NUR. |
| **Total Docentes** (`docente`) | **128** | 8 semilla base + 120 carga masiva (~20% jurados externos). |
| **TOTAL USUARIOS REALES** | **1,040** | **Supera el requisito de ≥ 1,000 usuarios activos.** |
| **Total Proyectos** (`proyecto`) | **208** | 8 semilla base + 200 proyectos distribuidos en gestiones `1-2026` y `2-2026`. |
| **Total Obligaciones** (`obligacion_pago`) | **432** | Distribución realista: ~60% pagadas, ~25% parciales, ~15% pendientes. |
| **Total Pagos / Recibos** (`pago_proyecto`) | **317** | Cobros por QR, Transferencia, Tarjeta y Efectivo con recibo único. |
| **Total Asientos Contables** (`movimiento_contable`) | **380** | Ingresos por recaudación + egresos de Bs. 500 por estipendios de jurados externos. |
| **Registros de Auditoría** (`auditoria_proyecto`) | **544** | Generados automáticamente por los 4 triggers durante la operación. |

#### Evidencia Real de Planes de Ejecución (`EXPLAIN` / `EXPLAIN FORMAT=TREE`)

| Consulta Evaluada (`05_analisis_rendimiento.sql`) | Tipo de Acceso (`type`) | Índice Utilizado (`key`) | Filas Estimadas (`rows`) | Interpretación Técnica |
| :--- | :---: | :--- | :---: | :--- |
| Proyectos por `estado = 'APROBADO'` y `gestion = '1-2026'` | `ref` | `idx_proyecto_estado_gestion` | 57 | Acceso directo compuesto sin escaneo completo de `proyecto`. |
| Búsqueda paginada de estudiantes `apellidos LIKE 'M%' LIMIT 25` | `range` | `idx_estudiante_busqueda` | 239 (corte en 25) | `Index range scan` + `Using index condition`; evita leer los 912 registros completos. |
| Obligaciones `estado_pago = 'PENDIENTE'` en rango de vencimiento | `range` | `idx_obligacion_estado_venc` | 115 | `Index range scan` sobre índice compuesto contable (`cost=52`). |
| Vista `vw_reporte_tutores_carga` sobre 128 docentes | `index` (covering) | `idx_docente_busqueda` | 128 | Covering index scan sobre docentes + lookup por FK en `proyecto_docente_rol`. |
| Vista `vw_estado_cuenta_proyectos` (top 25 con deuda) | `index` / `ref` / `eq_ref` | `uq_modalidad_nombre`, `fk_proyecto_modalidad`, `PRIMARY`, `fk_obligacion_concepto` | 25 (chunk limit) | Joins por claves indexadas con `Sort ... limit input to 25 row(s) per chunk`. |
| Vista `vw_resumen_contable_modalidad` | `index` / `ref` | `idx_obligacion_proyecto`, `fk_movimiento_proyecto`, `fk_proyecto_modalidad` | 432 / 380 | Agregación preagrupada sin producto cartesiano entre obligaciones y egresos. |
| Jerarquía recursiva `WITH RECURSIVE jerarquia_areas` | `ref` | `fk_area_padre` | 7.5 | Recorrido recursivo indexado por `id_area_padre` (`cost=6.31..8.55`). |

#### Evidencia Real de `SHOW STATUS` y `PERFORMANCE_SCHEMA`

| Métrica del Motor (`SHOW STATUS` / `PERFORMANCE_SCHEMA`) | Valor Medido en MySQL 8.4.13 | Diagnóstico |
| :--- | :---: | :--- |
| `Innodb_buffer_pool_read_requests` vs `Innodb_buffer_pool_reads` | **171,782** lógicas vs **1,105** físicas | **99.36% de tasa de aciertos (Hit Ratio)** en el Buffer Pool de InnoDB. |
| `Handler_read_key` / `Handler_read_next` (sesión de análisis) | **200** / **245** | Predominio de lecturas indexadas secuenciales y por clave. |
| `estudiante` — I/O total (`table_io_waits_summary_by_table`) | 2,970 ops (2,058 lecturas, 912 escrituras) — **99.809 ms** | Alta eficiencia en la tabla de mayor volumen (`idx_estudiante_carrera_activo`: 1,824 accesos en 0.168 ms). |
| `obligacion_pago` — I/O total (`table_io_waits_summary_by_table`) | 1,246 ops (814 lecturas, 432 escrituras) — **18.743 ms** | Latencia sub-20 ms sobre las 432 cuentas por cobrar. |
| `proyecto` — I/O total (`table_io_waits_summary_by_table`) | 807 ops (594 lecturas, 213 escrituras) — **27.712 ms** | Acceso indexado vía `uq_proyecto_codigo` (209 accesos, 0.693 ms) e `idx_proyecto_fecha_limite` (208 accesos, 0.022 ms). |
| `movimiento_contable` — I/O total (`table_io_waits_summary_by_table`) | 790 ops (410 lecturas, 380 escrituras) — **26.030 ms** | `fk_movimiento_proyecto` atendió 410 lecturas en 0.074 ms. |
| `pago_proyecto` — I/O total (`table_io_waits_summary_by_table`) | 634 ops (317 lecturas, 317 escrituras) — **12.580 ms** | `fk_pago_obligacion` atendió 317 lecturas en 0.031 ms. |

#### Optimizaciones en la Capa Java para Escala ≥ 1,000 Usuarios

1. **Reutilización de conexiones (`SimpleConnectionPool`)**: Pool implementado en Java puro con `ArrayBlockingQueue` (tamaño configurado: **10 conexiones** en `App`), validación `isValid(2)` y `Proxy` dinámico que retorna la conexión limpia al pool cuando los repositorios ejecutan `close()`, evitando el costo de abrir/cerrar sockets TCP en cada consulta.
2. **Paginación SQL nativa (`LIMIT 25 OFFSET ?`)**: Las pantallas de *Proyectos*, *Contabilidad y Titulación* y *Participantes (POO)* consultan exactamente **25 registros por página** mediante `PaginaResultadoDTO<T>`, manteniendo consumo mínimo de memoria RAM y respuesta instantánea en Swing incluso con 1,040 usuarios.

---

### 8.7 Aplicación de Escritorio Java 17 + Swing (Nivel 2.º Semestre) y Pruebas (25/25)

La aplicación fue diseñada deliberadamente con un **enfoque limpio y comprensible para 2.º semestre**: sin frameworks pesados (sin Spring ni Hibernate), utilizando Java 17 puro, JDBC con `PreparedStatement`, `SimpleConnectionPool` y una interfaz gráfica Swing ordenada en 5 pestañas directas.

[[DIAGRAMA_ARQUITECTURA_V2]]

#### Aplicación de los 4 Pilares de la POO

| Pilar POO | Implementación Concreta en el Proyecto | Beneficio |
| :--- | :--- | :--- |
| **Abstracción** | Clase abstracta `Persona` y contratos `GeneradorReporte`, `ConnectionProvider`, `TransactionManager` y repositorios (`ProyectoRepository`, `ContabilidadRepository`, etc.). | Oculta detalles JDBC y SQL detrás de contratos limpios del dominio. |
| **Encapsulamiento** | Atributos `private` con validación fail-fast en constructores y setters (`Persona`, `Estudiante`, `Proyecto`, `Entrega`, `Evaluacion`, `ObligacionPago`, `PagoProyecto`, `MovimientoContable`). | Impide crear objetos en estado inválido (ej. notas fuera de 0..100, fechas invertidas o montos negativos). |
| **Herencia** | `Estudiante extends Persona` y `Docente extends Persona`. | Reutiliza identidad común (`ci`, `nombres`, `apellidos`, `email`, `telefono`, `activo`) sin duplicar código. |
| **Polimorfismo** | `List<Persona>` en `ParticipanteService` (`getTipoParticipante()`, `getResumenPerfil()`) y `List<GeneradorReporte>` en `ReporteService` (6 reportes académicos y contables). | Permite procesar participantes y reportes de forma uniforme sin condicionales rígidos. |

#### Aplicación de los 5 Principios SOLID y KISS

| Principio | Aplicación Real en el Código Fuente |
| :--- | :--- |
| **SRP (Responsabilidad Única)** | Separación estricta por paquetes: `config` (conexión/pool), `model` (entidades/DTOs), `repository` (SQL JDBC), `service` (reglas de negocio) y `ui` (ventanas Swing). |
| **OCP (Abierto / Cerrado)** | Agregar los 2 reportes contables (`ReporteEstadoCuenta`, `ReporteContableModalidad`) requirió únicamente implementar `GeneradorReporte` sin modificar `ReporteService` ni `ReportesPanel`. |
| **LSP (Sustitución de Liskov)** | `Estudiante` y `Docente` sustituyen sin sorpresas a `Persona`; los 6 `GeneradorReporte` y `SimpleConnectionPool` sustituyen fielmente a sus interfaces base. |
| **ISP (Segregación de Interfaces)** | 8 interfaces de repositorio enfocadas por agregado (`CatalogoRepository`, `EstudianteRepository`, `DocenteRepository`, `ProyectoRepository`, `EntregaRepository`, `EvaluacionRepository`, `ReporteRepository`, `ContabilidadRepository`). |
| **DIP (Inversión de Dependencias)** | `App.java` actúa como *Composition Root* inyectando interfaces hacia los servicios y la UI; permite ejecutar 17 pruebas unitarias en memoria con fakes sin depender de MySQL. |
| **KISS (Simplicidad — Nivel 2.º Semestre)** | Cero dependencias externas aparte del driver JDBC, pantallas con flujos guiados en 2–3 clics, botones claros y tablas paginadas de lectura inmediata. |

#### Las 5 Pestañas de la Interfaz de Escritorio Java Swing (`MainFrame`)

| # | Pestaña en `MainFrame` | Clase Swing | Funcionalidades Principales (Enfoque Claro de 2.º Semestre) |
| :---: | :--- | :--- | :--- |
| 1 | **Proyectos** | `ProyectosPanel` + `NuevoProyectoDialog` | Búsqueda por código/título, filtro por estado, paginación (25/pág.), alta transaccional de proyecto (genera automáticamente sus obligaciones contables) y cambio de estado con bloqueo financiero antes de `DEFENSA_PROGRAMADA`. |
| 2 | **Contabilidad y Titulación** | `ContabilidadPanel` | **Módulo financiero integral**: 4 tarjetas KPI en vivo (*Total Recaudado*, *Saldo por Cobrar*, *Egresos a Jurados*, *Balance Neto*), tabla paginada de obligaciones filtrable por estado, diálogo de **Registrar Pago** (emite recibo único y asiento en libro diario), registro de **Estipendio a Jurado Externo** y visor del **Libro Diario**. |
| 3 | **Participantes (POO)** | `ParticipantesPanel` | Gestión paginada de los **912 estudiantes** y **128 docentes** (`1,040` usuarios) con búsqueda instantánea, altas rápidas y vista polimórfica de perfiles (`List<Persona>`). |
| 4 | **Entregas y Evaluaciones** | `EntregasEvaluacionesPanel` | Seguimiento de entregas por proyecto, carga de metadatos de documentos versionados y registro atómico de evaluaciones con recálculo automático de `nota_final`. |
| 5 | **Reportes** | `ReportesPanel` | Selector único para los **6 reportes complejos** (Calificaciones, Carga de Tutores, Fechas de Entregas, Trazabilidad, **Estado de Cuenta y Solvencia** y **Resumen Contable por Modalidad**), con vista tabular y exportación de texto formateado. |

#### Resultados de la Suite de Pruebas Automatizadas (`25/25 Aprobadas`)

| Suite de Pruebas (`src/test/java/edu/nur/proyectos/`) | Tipo | Casos | Resultado | Cobertura Verificada |
| :--- | :--- | :---: | :---: | :--- |
| `DominioPooTest` | Unitaria (sin BD) | **7** | **7/7 PASS** | Herencia/polimorfismo de `Persona`, encapsulamiento fail-fast de `Estudiante`, `Proyecto`, `Entrega`, `Evaluacion` y jerarquía `AreaTematica`. |
| `ServiciosTransaccionalesTest` | Unitaria con fakes (DIP) | **5** | **5/5 PASS** | Alta transaccional de proyecto, rechazo sin tutor/>2 estudiantes/código duplicado, bloqueo de estados terminales, recálculo ponderado y 4 reportes OCP/LSP. |
| `ContabilidadTest` | Unitaria con fakes (DIP) | **5** | **5/5 PASS** | Generación automática de obligaciones según arancel de modalidad, pago parcial/total con asientos `INGRESO`, rechazo fail-fast de sobrepago y obligación cerrada, bloqueo de `DEFENSA_PROGRAMADA` con deuda y habilitación al saldar, egreso a jurado externo y 2 reportes financieros. |
| `IntegracionMysqlTest` | Integración real MySQL 8.4 | **8** | **8/8 PASS** | Diagnóstico MySQL 8.4, catálogos y 12 áreas en 3 niveles, participantes/entregas de `PRY-2026-001`, 4 reportes académicos reales, `ROLLBACK` ACID en proyecto, **escala ≥ 1,000 usuarios (1,040) + paginación SQL + `SimpleConnectionPool`**, módulo contable real y **`ROLLBACK` ACID en pago contable**. |
| **TOTAL SUITE `TestRunner`** | **Completa** | **25** | **25/25 PASS (0 fallidas)** | **100% de reglas académicas, contables, ACID y de escala verificadas.** |

---

## Conclusiones

El **Sistema de Control de Proyectos Académicos** desarrollado para la asignatura **Base de Datos I** de la **Universidad NUR** demuestra la integración efectiva entre un diseño relacional riguroso (**19 tablas en 3FN**), reglas de negocio académicas y contables reforzadas directamente en el motor **MySQL 8.4.13 LTS** y una aplicación de escritorio clara, modular y mantenible en **Java 17 + Swing**.

La incorporación del **módulo obligatorio de Contabilidad de Titulación** (aranceles por modalidad, cuotas con recibo único, libro diario de ingresos/egresos y bloqueo automático de defensas con deuda), junto con la validación empírica sobre **1,040 usuarios reales** (99.36% de aciertos en InnoDB Buffer Pool, planes `EXPLAIN` indexados y paginación de 25 registros) y las **25/25 pruebas automatizadas aprobadas**, garantizan una solución íntegra, transparente y preparada para el entorno universitario real.
