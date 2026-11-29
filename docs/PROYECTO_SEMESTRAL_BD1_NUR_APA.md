# UNIVERSIDAD NUR

**Facultad de Ingeniería y Tecnología**
**Carrera de Ingeniería de Sistemas**
**Asignatura: Base de Datos I**

---

# Sistema de Control de Proyectos Académicos con Módulo Contable de Titulación, Auditoría y Seguridad Integral en MySQL

**Proyecto Semestral de Asignatura**
**Santa Cruz de la Sierra, Bolivia**
**Gestión Académica 2026**

---

**Tabla 1.** *Ficha Técnica Institucional del Proyecto Semestral*

| Parámetro Técnico | Especificación Verificada |
| :--- | :--- |
| **Institución** | Universidad NUR — Santa Cruz de la Sierra, Bolivia |
| **Facultad y Carrera** | Facultad de Ingeniería y Tecnología — Ingeniería de Sistemas |
| **Asignatura** | Base de Datos I (Nivel Formativo de 2.º Semestre) |
| **Motor de Base de Datos** | MySQL 8.4.13 LTS (Motor `InnoDB`, codificación `utf8mb4_unicode_ci`, Docker `mysql_container`) |
| **Esquema Relacional** | `control_proyectos_academicos` — **21 tablas normalizadas hasta BCNF** (15 académicas + 4 contables + 2 de seguridad y bitácora) |
| **Volumetría Validada** | **1,040 usuarios reales** (912 estudiantes + 128 docentes), 208 proyectos, 432 obligaciones, 317 pagos, 380 asientos contables y 544 eventos de auditoría |
| **Objetos SQL Implementados** | 21 tablas, 6 vistas analíticas/contables, 13 índices secundarios B-Tree, 4 triggers de auditoría, 3 procedimientos almacenados ACID, 4 roles DCL |
| **Seguridad y Respaldo** | Autenticación con `SHA-256` salado, cifrado `AES_ENCRYPT` / `AES_DECRYPT` de CI, bitácora `log_acceso_consulta` y respaldo automatizado `scripts/backup_mysql.ps1` |
| **Aplicación de Escritorio** | Java 17 LTS + Java Swing (`Graphics2D`) + JDBC (`mysql-connector-j-8.4.0.jar`) + `SimpleConnectionPool` (10 conexiones) |
| **Visualización Estadística** | 4 gráficos en vivo desde MySQL (Torta/Dona, Barras Agrupadas Contables, Histograma de Calificaciones y Barras Horizontales de Carga Docente) |
| **Verificación y Rendimiento** | **32/32 pruebas automatizadas aprobadas** (21 unitarias + 11 integración MySQL 8.4) y benchmark concurrente de **385.29 consultas/seg** (0 errores) |

---

## Título del Proyecto

**Sistema de Control de Proyectos Académicos con Módulo Contable de Titulación, Auditoría y Seguridad Integral en MySQL**

El presente proyecto abarca el análisis, modelado conceptual, normalización formal hasta la Forma Normal de Boyce-Codd (BCNF), diseño lógico y físico en **MySQL 8.4.13 LTS**, implementación de seguridad criptográfica y respaldos automatizados, evaluación de rendimiento a escala superior a 1,000 usuarios reales y desarrollo de una aplicación de escritorio clara y mantenible en **Java 17 + Swing + JDBC**. Su alcance integra en una única base de datos transaccional el seguimiento integral de trabajos de graduación, el control contable de los aranceles de titulación, la trazabilidad auditable de accesos y cambios, y la visualización analítica mediante gráficos estadísticos en tiempo real.

---

## Mini Mundo

En la Facultad de Ingeniería y Tecnología y unidades académicas de la **Universidad NUR** (Santa Cruz de la Sierra, Bolivia), la coordinación académica administra el ciclo de vida completo de los proyectos académicos y trabajos finales de graduación desarrollados por estudiantes de seis carreras: Ingeniería de Sistemas, Ingeniería Industrial, Ingeniería Comercial, Administración de Empresas, Derecho y Psicología. Cada proyecto pertenece a una carrera adscrita a una facultad, adopta una **modalidad de graduación** reglamentada y se clasifica dentro de una **área temática jerárquica** autorreferencial de tres niveles (macroárea, subárea y especialidad).

En la operación cotidiana participan cinco actores institucionales claramente diferenciados:

1. **Estudiantes**: postulantes habilitados que se inscriben de forma individual o en grupos de hasta dos integrantes para ejecutar su trabajo final, presentar entregas periódicas con documentos versionados y cancelar sus obligaciones arancelarias.
2. **Docentes (Tutores y Revisores)**: profesionales de planta o consultores externos que asesoran metodológica y técnicamente los proyectos, revisan avances y retroalimentan cada fase.
3. **Miembros de Jurado (Tribunal Calificador)**: docentes internos y consultores externos designados como *Presidente de Jurado*, *Primer Vocal* y *Segundo Vocal* con ponderaciones reglamentadas (40%, 30% y 30%) para emitir la calificación final de defensa.
4. **Coordinación Académica**: responsable de registrar proyectos, designar tribunales, monitorear fechas límite, supervisar indicadores de rendimiento, administrar usuarios del sistema y auditar el historial de eventos.
5. **Unidad de Contabilidad**: encargada de gestionar los conceptos arancelarios, emitir obligaciones de pago, cobrar cuotas totales o parciales emitiendo recibos únicos, registrar estipendios a jurados externos en el libro diario y verificar la solvencia financiera antes de autorizar una defensa pública.

El proceso académico se estructura en seis fases formales (*Perfil*, *Avance 1*, *Avance 2*, *Borrador Final*, *Documento Final* y *Defensa*), registrando fechas programadas, fechas reales de entrega, versiones sucesivas de archivos PDF/DOCX y evaluaciones ponderadas. De manera inseparable, el proceso contable vincula el arancel base de titulación directamente a la modalidad elegida por el estudiante, conforme al tarifario institucional resumido en la Tabla 2.

**Tabla 2.** *Modalidades de Graduación, Nota Mínima y Arancel Base de Titulación (Universidad NUR)*

| Modalidad de Graduación | Código Reglamentario | Nota Mínima de Aprobación | Arancel Base de Titulación (Bs.) |
| :--- | :--- | :---: | :---: |
| **Proyecto de Grado** | `PROYECTO_DE_GRADO` | 51.00 | Bs. 3,500.00 |
| **Tesis de Grado** | `TESIS_DE_GRADO` | 51.00 | Bs. 3,800.00 |
| **Trabajo Dirigido** | `TRABAJO_DIRIGIDO` | 51.00 | Bs. 3,200.00 |
| **Excelencia Académica** | `EXCELENCIA_ACADEMICA` | 85.00 | Bs. 2,500.00 |

Complementariamente, el reglamento contempla conceptos contables fijos obligatorios para habilitar la defensa pública: *Inscripción de Perfil de Proyecto* (Bs. 450.00), *Derecho de Tutoría Académica* (Bs. 650.00) y *Derecho de Defensa Pública* (Bs. 900.00), además del egreso por *Estipendio de Jurado Externo* (Bs. 500.00 por defensa). Ningún proyecto puede avanzar al estado `DEFENSA_PROGRAMADA` si presenta saldo pendiente mayor a Bs. 0.00 en conceptos obligatorios.

Debido al tamaño de la comunidad universitaria, el sistema está diseñado y validado para operar sobre una población igual o superior a 1,000 usuarios activos: concretamente **1,040 usuarios reales** (912 estudiantes y 128 docentes), 208 proyectos académicos distribuidos en las gestiones `1-2026` y `2-2026`, 432 obligaciones de pago, 317 recibos emitidos y 380 asientos contables. Las entidades principales del mini mundo abarcan catálogos institucionales (`facultad`, `carrera`, `modalidad_graduacion`, `area_tematica`, `rol_academico`), actores (`estudiante`, `docente`, `docente_area`), núcleo de gestión (`proyecto`, `proyecto_estudiante`, `proyecto_docente_rol`), seguimiento (`entrega`, `documento`, `evaluacion`, `auditoria_proyecto`), contabilidad (`concepto_contable`, `obligacion_pago`, `pago_proyecto`, `movimiento_contable`) y seguridad (`usuario_sistema`, `log_acceso_consulta`).

---

## Descripción del Problema

El control tradicional de trabajos de graduación y trámites financieros mediante hojas de cálculo independientes, formularios manuales, correos electrónicos y talonarios físicos ocasiona cinco deficiencias técnicas y administrativas críticas:

1. **Dispersión y redundancia estructural de datos**: la información de carreras, estudiantes, tutores, jurados, áreas temáticas y fechas se replica en archivos aislados sin integridad referencial. Cuando un docente cambia de correo, se reasigna un tribunal o se ajusta un arancel, surgen versiones contradictorias que invalidan los reportes institucionales.
2. **Falta de trazabilidad académica y documental**: resulta complejo auditar qué versión exacta de un borrador fue revisada, cuántos días de retraso acumuló una entrega, cómo se ponderó la calificación del tribunal y qué usuario alteró el estado o la nota final de un proyecto.
3. **Desconexión entre el seguimiento académico y el control contable de titulación**: la separación entre las planillas académicas y los registros de caja propicia errores en la aplicación del arancel por modalidad, sobrepagos sobre obligaciones ya canceladas, desbalance en el libro diario, omisión de egresos por estipendios a jurados externos y programación irregular de defensas públicas para estudiantes con deudas exigibles.
4. **Vulnerabilidad en seguridad, privacidad y continuidad operativa**: almacenar credenciales en texto plano, carecer de roles de mínimo privilegio en el motor de base de datos, no cifrar datos sensibles como la cédula de identidad, omitir una bitácora de accesos y consultas, y depender de copias manuales esporádicas expone a la universidad a accesos no autorizados y pérdida irreversible de información.
5. **Cuello de botella operativo al superar los 1,000 usuarios activos**: las consultas sin índices secundarios adecuados, la carga de tablas completas en memoria gráfica sin paginación SQL y la apertura repetitiva de conexiones JDBC degradan drásticamente los tiempos de respuesta cuando el volumen supera el millar de participantes y cientos de proyectos concurrentes.

---

## Justificación

La solución propuesta se fundamenta en criterios técnicos, operativos y sociales/institucionales que respaldan su pertinencia académica y viabilidad real en la Universidad NUR:

- **Justificación técnica**: la aplicación rigurosa del proceso de normalización desde `0FN` hasta **BCNF** produce un esquema de 21 tablas libres de anomalías de inserción, actualización y eliminación. Al reforzar las reglas de negocio directamente en **MySQL 8.4.13 LTS** mediante claves foráneas con políticas diferenciadas, restricciones `CHECK` y `UNIQUE`, 13 índices B-Tree, 4 triggers, 3 procedimientos almacenados ACID, 4 roles DCL, contraseñas saladas con `SHA-256`, cifrado `AES` y respaldos lógicos transaccionales (`mysqldump --single-transaction`), se garantiza integridad, confidencialidad y baja latencia incluso bajo carga concurrente.
- **Justificación operativa**: la aplicación de escritorio en **Java 17 + Swing + JDBC** proporciona una interfaz clara, rápida y de bajo consumo de recursos, adecuada para un proyecto formativo de segundo semestre sin dependencia de frameworks pesados. Mediante paginación SQL de 25 registros por vista, pool de 10 conexiones (`SimpleConnectionPool`), validación de solvencia automática antes de defensa y 4 gráficos estadísticos interactivos en tiempo real, reduce tiempos administrativos y elimina errores manuales en caja y coordinación.
- **Justificación social e institucional**: centralizar el historial académico y financiero brinda transparencia a los estudiantes sobre su avance y estado de cuenta, equilibra la carga de tutorías y tribunales entre docentes, provee a las autoridades indicadores confiables de aprobación y recaudación, y fortalece la calidad institucional de los procesos de titulación universitaria.

**Tabla 3.** *Matriz de Justificación: Problema Detectado, Solución Técnica e Impacto Medible*

| Problemática Identificada | Solución Implementada en MySQL 8.4 y Java 17 | Impacto Medible Verificado |
| :--- | :--- | :--- |
| Dispersión y duplicidad de información | Esquema relacional de **21 tablas en BCNF** con claves primarias, foráneas (`RESTRICT`, `CASCADE`, `SET NULL`), `UNIQUE` y `CHECK`. | Eliminación completa de redundancias y anomalías en datos académicos, contables y de seguridad. |
| Ausencia de trazabilidad de cambios y accesos | **4 triggers automáticos** hacia `auditoria_proyecto` + tabla `log_acceso_consulta` integrada en la aplicación y en el script de respaldo. | Registro inmutable de 544+ eventos de proyecto y 100% de logins, consultas, CRUD y backups auditados. |
| Errores en aranceles, sobrepagos y defensas con deuda | Módulo contable de 4 tablas, SP ACID `sp_registrar_pago_proyecto` con bloqueo `FOR UPDATE` y regla `RN-10` de bloqueo financiero. | Cero sobrepagos, libro diario cuadrado (Bs. 612,650 recaudados / Bs. 31,500 egresos) y 100% de control de solvencia. |
| Riesgos de seguridad y pérdida de datos | 4 roles DCL de mínimo privilegio, `SHA-256` con sal, `AES_ENCRYPT`/`AES_DECRYPT` en CI y `scripts/backup_mysql.ps1` con rotación de 7 copias. | Contraseñas irreversibles, CI cifrado en almacenamiento y respaldo íntegro de 518.68 KB en 864 ms. |
| Lentitud operativa con más de 1,000 usuarios | 13 índices B-Tree, `SimpleConnectionPool` (10 conexiones) y paginación SQL `LIMIT 25 OFFSET ?`. | 99.36% Buffer Pool Hit Ratio, búsquedas en 7.22 ms y **385.29 consultas/seg** en concurrencia (0 errores). |

---

## Objetivos

### Objetivo General

Diseñar, normalizar hasta BCNF, implementar y validar un **Sistema de Control de Proyectos Académicos con Módulo Contable de Titulación, Auditoría y Seguridad Integral en MySQL 8.4 LTS**, capaz de operar eficientemente con más de 1,000 usuarios reales e integrado a una aplicación de escritorio en Java 17 + Swing con reportes tabulares y gráficos estadísticos en vivo.

### Objetivos Específicos

1. **Analizar y modelar conceptualmente** el dominio académico, contable y de seguridad de la Universidad NUR mediante diagramas Entidad-Relación (esquema completo de 21 tablas y submodelo contable), diferenciando entidades fuertes, entidades débiles, atributos multivaluados resueltos, relaciones `N:M`, relación ternaria, relación recursiva y reglas formales de negocio (`RN-01` a `RN-13`).
2. **Aplicar formalmente el proceso de normalización (`0FN → 1FN → 2FN → 3FN → BCNF`)** sobre el conjunto completo de 21 tablas, documentando dependencias funcionales, claves candidatas y las decisiones justificadas de desnormalización controlada en campos de cierre histórico y saldo operativo.
3. **Implementar el modelo lógico y físico en MySQL 8.4 LTS** junto con una aplicación de escritorio modular en **Java 17 + Swing + JDBC** (POO y SOLID), cubriendo operaciones CRUD completas, 6 vistas analíticas/contables, consultas con álgebra relacional, `WITH RECURSIVE`, 3 procedimientos almacenados ACID y bloqueo automático de defensas con deuda.
4. **Desarrollar consultas estadísticas visuales desde la aplicación** mediante 4 gráficos en tiempo real dibujados con `Graphics2D` (Torta/Dona de proyectos por estado, Barras Agrupadas contables por modalidad, Histograma de frecuencia de calificaciones en 5 intervalos y Barras Horizontales de carga docente).
5. **Implementar mecanismos integrales de auditoría, seguridad y continuidad operativa**, combinando 4 roles DCL de mínimo privilegio, contraseñas saladas con `SHA-256`, cifrado simétrico `AES` de datos personales, bitácora `log_acceso_consulta`, 4 triggers de auditoría y respaldo lógico automatizado (`scripts/backup_mysql.ps1` y `scripts/restaurar_backup.ps1`).
6. **Validar la calidad funcional, escalabilidad y rendimiento del sistema** sobre 1,040 usuarios reales mediante una suite de 32 pruebas automatizadas (unitarias y de integración MySQL), análisis con `EXPLAIN`, `SHOW STATUS` y `PERFORMANCE_SCHEMA`, benchmarking concurrente (`BenchmarkRendimiento`) y propuestas documentadas de particionamiento, replicación y sharding.

---

## Delimitación del Proyecto

La delimitación funcional y temporal del proyecto corresponde a la **gestión académica 2026** (periodos `1-2026` y `2-2026`) de la Universidad NUR, priorizando una arquitectura de escritorio robusta, comprensible para segundo semestre y completamente verificable en entorno local con Docker y Java 17.

**Tabla 4.** *Delimitación del Alcance Funcional y Tecnológico*

| Dimensión | Incluido en el Alcance | Excluido del Alcance |
| :--- | :--- | :--- |
| **Plataforma y Nivel** | Aplicación de escritorio **Java 17 + Swing + JDBC** con diseño limpio, modular y sin frameworks externos pesados (nivel 2.º semestre). | Plataforma web pública, aplicación móvil nativa o arquitectura de microservicios REST. |
| **Módulo Académico** | Facultades, carreras, modalidades, áreas temáticas recursivas (3 niveles), estudiantes, docentes, proyectos, relación ternaria docente-rol, entregas, metadatos de documentos versionados y evaluaciones ponderadas. | Almacenamiento binario de archivos dentro de columnas `BLOB` en MySQL (se almacenan rutas lógicas, formato, versión y tamaño en KB). |
| **Módulo Contable** | Conceptos contables, aranceles diferenciados por modalidad, cuentas por cobrar (`obligacion_pago`), pagos totales o en cuotas con recibo único, libro diario de ingresos y egresos por estipendios a jurados, y bloqueo de defensa con deuda. | Facturación electrónica integrada en línea con el Servicio de Impuestos Nacionales o pasarelas bancarias externas. |
| **Seguridad, Auditoría y Respaldo** | Login Swing con `SHA-256` salado, cifrado `AES` de CI, 4 roles DCL, 4 triggers en `auditoria_proyecto`, bitácora `log_acceso_consulta`, y respaldo/restauración lógica vía `mysqldump`. | Integración con servidores LDAP/Active Directory o bóvedas de claves HSM externas. |
| **Rendimiento y Escala** | Carga validada de **1,040 usuarios**, 13 índices B-Tree, `SimpleConnectionPool` (10 conexiones), paginación de 25 registros, `EXPLAIN`, `PERFORMANCE_SCHEMA` y benchmark concurrente. | Despliegue físico de clústeres multi-nodo en producción (se presentan propuestas arquitectónicas documentadas de particionamiento, replicación y sharding). |

---

## Relevancia Académica y Técnica

El proyecto posee una relevancia directa porque articula en un sistema coherente y verificable todos los pilares teóricos y prácticos de la asignatura **Base de Datos I**:

- **Fundamentos teóricos del modelo relacional**: traduce formalmente consultas de negocio mediante **Álgebra Relacional** (selección `σ`, proyección `π`, reunión `⋈`, diferencia `−` y agrupación/agregación `γ`) hacia consultas SQL ejecutables sobre MySQL 8.4.
- **Diseño y normalización rigurosa**: recorre metódicamente las fases conceptual, lógica y física, demostrando el paso desde una planilla monolítica (`0FN`) hasta **21 tablas en BCNF**, distinguiendo además cuándo una desnormalización puntual es técnicamente justificable bajo control ACID.
- **Dominio integral del lenguaje SQL**: integra los cinco sublenguajes de SQL: DDL (esquema, restricciones, índices, triggers y vistas), DML (carga base, semilla masiva de 1,040 usuarios y operaciones CRUD), DQL (vistas, subconsultas, agregaciones y CTE recursivo), TCL (`START TRANSACTION`, `COMMIT`, `ROLLBACK`, `SAVEPOINT` y `FOR UPDATE`) y DCL (`CREATE ROLE`, `GRANT`, `REVOKE`).
- **Integración con programación orientada a objetos (Java 17 + JDBC)**: aplica los cuatro pilares de la POO (abstracción, encapsulamiento, herencia y polimorfismo) y los principios SOLID para desacoplar la interfaz gráfica Swing de la lógica de negocio y de las consultas parametrizadas (`PreparedStatement`).
- **Ingeniería de datos orientada a producción**: incorpora seguridad criptográfica (`SHA-256` y `AES`), auditoría dual (negocio y accesos), respaldo automatizado con rotación, medición empírica de planes de ejecución (`EXPLAIN`, `SHOW STATUS`, `PERFORMANCE_SCHEMA`) y benchmarking concurrente real.

---

## Herramientas Tecnológicas

La selección tecnológica responde a criterios de estabilidad LTS, estandarización académica, facilidad de auditoría y ausencia de dependencias complejas innecesarias.

**Tabla 5.** *Ecosistema de Herramientas Tecnológicas y Justificación de Uso*

| Categoría | Herramienta / Tecnología | Versión / Detalle | Justificación Técnica en el Proyecto |
| :--- | :--- | :--- | :--- |
| **Motor SGBD** | MySQL Server en Docker (`mysql_container`) | **MySQL 8.4.13 LTS** (`InnoDB`, `utf8mb4_unicode_ci`) | Motor relacional líder con soporte completo de ACID, `CHECK`, CTE recursivos, roles DCL, `SHA2`, `AES_ENCRYPT`, `EXPLAIN` y `PERFORMANCE_SCHEMA`. |
| **Lenguaje de Programación** | Java SE (JDK) | **Java 17 LTS** | Lenguaje tipado y multiplataforma ideal para implementar POO, principios SOLID, concurrencia y pruebas automatizadas sin dependencias externas. |
| **Conectividad y Pooling** | MySQL Connector/J + `SimpleConnectionPool` | `mysql-connector-j-8.4.0.jar` | Driver JDBC oficial combinado con un pool propio basado en `ArrayBlockingQueue` (10 conexiones reutilizables con proxy dinámico). |
| **Interfaz y Gráficos** | Java Swing + Java 2D (`Graphics2D`) | Estándar JDK 17 | Permite construir 5 pestañas operativas, `LoginDialog` modal y 4 gráficos estadísticos vectoriales en tiempo real sin librerías de terceros. |
| **Entorno de Desarrollo** | IntelliJ IDEA | Community / Ultimate | Configuración directa del módulo `ProyectoCalculo.iml` y lanzadores listos para `App` y `TestRunner`. |
| **Respaldo y Recuperación** | `mysqldump` + PowerShell | `scripts/backup_mysql.ps1` y `restaurar_backup.ps1` | Automatiza copias lógicas consistentes (`--single-transaction --routines --triggers --events`) con rotación de 7 archivos y registro en bitácora. |
| **Diagnóstico y Rendimiento** | `EXPLAIN`, `SHOW STATUS`, `PERFORMANCE_SCHEMA` y `BenchmarkRendimiento` | Integrado en MySQL 8.4 + Java 17 | Permite auditar índices, Buffer Pool, latencias I/O por tabla y throughput concurrente real sobre los 1,040 usuarios. |

---

## Alcance para Desarrollar en el Proyecto

### Modelado Conceptual

El modelo conceptual representa integralmente los dominios académico, financiero y de seguridad del sistema en **21 entidades** organizadas en siete grupos cromáticos cohesivos. A continuación se presentan el diagrama Entidad-Relación completo con todas las columnas y cardinalidades Crow's Foot, así como el submodelo dedicado exclusivamente al Módulo de Contabilidad de Titulación.

[[DIAGRAMA_ER_21_TABLAS]]

Para analizar con mayor claridad el flujo financiero desde el arancel de modalidad hasta el libro diario institucional, el siguiente submodelo aísla las **4 tablas contables** (`concepto_contable`, `obligacion_pago`, `pago_proyecto`, `movimiento_contable`) junto con las **4 entidades académicas ancla** (`modalidad_graduacion`, `proyecto`, `estudiante`, `docente`).

[[DIAGRAMA_ER_CONTABILIDAD]]

**Tabla 6.** *Leyenda de Colores del Diagrama Entidad-Relación (21 Tablas)*

| Color en el Diagrama | Módulo Funcional | Tablas Incluidas | Cantidad |
| :--- | :--- | :--- | :---: |
| **Azul Marino** | Catálogos Institucionales y Académicos | `facultad`, `carrera`, `modalidad_graduacion`, `area_tematica`, `rol_academico` | 5 |
| **Azul** | Actores Académicos y Especialidades | `estudiante`, `docente`, `docente_area` | 3 |
| **Morado** | Núcleo Central de Proyectos y Participación | `proyecto`, `proyecto_estudiante`, `proyecto_docente_rol` | 3 |
| **Teal (Verde Azulado)** | Seguimiento, Entregas, Documentos y Evaluaciones | `entrega`, `documento`, `evaluacion` | 3 |
| **Naranja / Dorado** | Auditoría Automática de Proyectos | `auditoria_proyecto` | 1 |
| **Verde Esmeralda** | Módulo de Contabilidad y Trámites de Titulación | `concepto_contable`, `obligacion_pago`, `pago_proyecto`, `movimiento_contable` | 4 |
| **Gris Pizarra** | Seguridad, Cifrado y Bitácora de Accesos | `usuario_sistema`, `log_acceso_consulta` | 2 |

**Tabla 7.** *Clasificación Conceptual: Entidades Fuertes, Entidades Débiles, Atributos Multivaluados y Relaciones Especiales*

| Categoría Conceptual | Elementos en el Modelo (21 Tablas) | Fundamentación en el Dominio Universitario |
| :--- | :--- | :--- |
| **Entidades Fuertes (Independientes)** | `facultad`, `carrera`, `modalidad_graduacion`, `area_tematica`, `rol_academico`, `estudiante`, `docente`, `proyecto`, `concepto_contable`, `movimiento_contable`, `usuario_sistema` | Poseen existencia administrativa e identidad propia independiente de eventos transitorios (incluso antes de inscribirse a un proyecto o ejecutar un pago). |
| **Entidades Débiles (Dependientes de Existencia)** | `entrega` (depende de `proyecto`), `documento` (depende de `entrega`), `evaluacion` (depende de `entrega` y `docente`), `auditoria_proyecto` (depende de `proyecto`), `obligacion_pago` (depende de `proyecto`, `estudiante` y `concepto_contable`), `pago_proyecto` (depende de `obligacion_pago`), `log_acceso_consulta` (depende funcionalmente del contexto de operación de `usuario_sistema`) | Carecen de sentido operativo aisladas de su entidad propietaria; su unicidad natural incorpora la clave de su entidad padre (ej. `(id_proyecto, numero_fase)`, `(id_entrega, version)`, `(id_entrega, id_docente)`, `(id_proyecto, id_estudiante, id_concepto)`). |
| **Atributos Multivaluados Resueltos** | Especialidades de cada docente → `docente_area`; integrantes del grupo → `proyecto_estudiante`; versiones de archivos por entrega → `documento`; cuotas pagadas por obligación → `pago_proyecto` | En lugar de almacenar listas separadas por comas en una columna, cada conjunto multivaluado se descompone en una tabla hija atómica en `1FN`. |
| **Relaciones `N:M` con Clave Compuesta** | `docente_area (id_docente, id_area)` y `proyecto_estudiante (id_proyecto, id_estudiante)` | Resuelven asociaciones muchos-a-muchos preservando atributos propios de la relación (`anios_experiencia`, `fecha_inscripcion`, `estado_participacion`). |
| **Relación Ternaria con Clave Compuesta** | `proyecto_docente_rol (id_proyecto, id_docente, id_rol)` | Asocia simultáneamente un proyecto, un docente y un rol académico específico, permitiendo que un docente participe con múltiples roles sin duplicar el mismo rol en el mismo proyecto. |
| **Relación Recursiva (Autorreferencial)** | `area_tematica (id_area_padre → id_area)` | Modela jerarquías temáticas de profundidad variable (niveles 1 a 5, implementados 3 niveles con 12 áreas) consultables mediante `WITH RECURSIVE`. |

**Tabla 8.** *Especificación de Claves Primarias, Claves Foráneas y Reglas Formales de Negocio (`RN-01` a `RN-13`)*

| Código | Regla Formal de Negocio | Claves / Restricciones SQL y Capa de Aplicación |
| :--- | :--- | :--- |
| **RN-01** | Todo proyecto debe vincularse a una carrera, modalidad y área temática válidas, con `fecha_limite >= fecha_inicio`. | `PK (id_proyecto)`, FKs `fk_proyecto_carrera/modalidad/area`, `chk_proyecto_fechas` y entidad Java `Proyecto`. |
| **RN-02** | Cada proyecto requiere entre 1 y 2 estudiantes inscritos y al menos un docente designado con rol `TUTOR`. | `PK (id_proyecto, id_estudiante)`, `PK (id_proyecto, id_docente, id_rol)`, `ProyectoService` y `sp_registrar_proyecto_completo`. |
| **RN-03** | Las entregas de un proyecto se numeran en fases únicas del 1 al 6 (`PERFIL` hasta `DEFENSA`). | `PK (id_entrega)`, `uq_entrega_proyecto_fase (id_proyecto, numero_fase)`, `chk_entrega_numero_fase`. |
| **RN-04** | Cada entrega admite documentos versionados (`version >= 1`, `tamano_kb > 0`) sin duplicar versión. | `PK (id_documento)`, `FK fk_documento_entrega`, `uq_documento_entrega_version (id_entrega, version)`. |
| **RN-05** | Un docente solo califica una vez cada entrega; nota en `0..100`, ponderación en `(0, 100]` y suma acumulada `<= 100%`. | `PK (id_evaluacion)`, `uq_evaluacion_entrega_docente`, `CHECK` y `sp_registrar_evaluacion_y_recalcular`. |
| **RN-06** | Los proyectos en estado terminal (`APROBADO` o `ANULADO`) son inmutables respecto a edición o cambio de estado. | Validación fail-fast en `ProyectoService.actualizarProyecto` y `ProyectoService.cambiarEstado`. |
| **RN-07** | Toda creación de proyecto, cambio de estado/nota, evaluación o pago genera un registro automático en auditoría. | `PK (id_auditoria)`, `FK fk_auditoria_proyecto` y 4 triggers `AFTER INSERT` / `AFTER UPDATE`. |
| **RN-08** | Al registrar un proyecto se generan automáticamente sus obligaciones adoptando el `arancel_base_titulacion` de su modalidad (Bs. 3,500 / 3,800 / 3,200 / 2,500) y los conceptos activos obligatorios. | `modalidad_graduacion`, `concepto_contable`, `uq_obligacion_proyecto_est_concepto` y `ContabilidadService`. |
| **RN-09** | Ningún abono puede ser `<= 0`, superar `saldo_pendiente` ni aplicarse sobre obligaciones `PAGADO`, `EXONERADO` o `ANULADO`. | `chk_pago_monto_abonado`, `chk_obligacion_pagado_le_total`, `sp_registrar_pago_proyecto` y `ContabilidadService`. |
| **RN-10** | Un proyecto no puede pasar a `DEFENSA_PROGRAMADA` mientras registre saldo `> 0.00` en conceptos con `obligatorio_para_defensa = 1`. | Vista `vw_estado_cuenta_proyectos` y `ContabilidadService.verificarSolvenciaParaDefensa`. |
| **RN-11** | Cada cobro emite un `numero_recibo` único y genera un asiento `INGRESO` (`debe > 0, haber = 0`); cada estipendio a jurado externo genera un asiento `EGRESO` (`debe = 0, haber > 0`). | `uq_pago_numero_recibo`, `chk_movimiento_monto_positivo`, `sp_registrar_pago_proyecto` y `ContabilidadService`. |
| **RN-12** | El acceso a la aplicación exige usuario activo con contraseña robusta (longitud `>= 8`, mayúscula, minúscula y dígito) verificada mediante `SHA-256` con sal y almacenamiento cifrado `AES` de la CI. | `PK (id_usuario)`, `uq_usuario_sistema_username`, `usuario_sistema` y `SeguridadService`. |
| **RN-13** | Todo inicio de sesión (exitoso o fallido), consulta de reportes, operación CRUD relevante y respaldo `mysqldump` debe quedar trazado con duración en milisegundos en la bitácora de accesos. | `PK (id_log)`, `FK fk_log_acceso_usuario`, `log_acceso_consulta`, `SeguridadService` y `backup_mysql.ps1`. |

---

### Normalización (`0FN → 1FN → 2FN → 3FN → BCNF`)

El esquema físico de **21 tablas** se obtuvo aplicando metódicamente las reglas formales de normalización a partir de una planilla maestra monolítica (`0FN`) que concentraba datos académicos, contables y de usuarios en un solo registro sin estructurar.

**Tabla 9.** *Estado Inicial Sin Normalizar (`0FN`: Planilla Maestra Monolítica)*

| cod_proy | titulo_carrera_facultad | modalidad_y_arancel | area_completa | estudiantes_grupo | docentes_y_roles | entregas_docs_notas | obligaciones_pagos_recibos | usuario_y_accesos |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `PRY-2026-001` | Control Académico / Ing. Sistemas / Fac. Ingeniería | Proyecto de Grado (Min 51, Arancel Bs. 3,500) | Tecnología > Ing. Software > Arq. Web | Romina Mendoza (9821450-SC, Sem 9); Mateo Saucedo (9654321-SC, Sem 9) | Carlos Rojas (Tutor); María Torrez (Pres. Jurado 40%); Fernando Guzmán (Vocal 1 30%, Externo) | F1 Perfil v1.pdf; F3 Avance2 v1.pdf, v2.pdf; F6 Defensa (90, 88, 87.67 → 88.70) | Inscripción Bs. 450 (REC-001); Tutoría Bs. 650 (REC-002); Titulación Bs. 3,500 (REC-003, REC-004); Defensa Bs. 900 (REC-005); Egreso Guzmán Bs. 500 | coordinador (CI 4500101-SC): LOGIN_OK 08:30; BACKUP 09:45 |
| `PRY-2026-004` | Gestión Financiera PyMEs / Ing. Comercial / Fac. Cs. Económicas | Trabajo Dirigido (Min 51, Arancel Bs. 3,200) | Gestión > Finanzas Corporativas | Valeria Añez (9633108-SC, Sem 8); Lucas Paredes (9418765-SC, Sem 8) | Patricia Velasco (Tutor); Roberto Zeballos (Co-Tutor); Carlos Rojas (Pres. Jurado) | F1 Perfil v1.pdf; F5 Informe Final (84, 82.50); F6 Defensa Pendiente | Inscripción Bs. 450 Pagado; Titulación Bs. 3,200 Parcial (REC-018 Bs. 2,000, Saldo Bs. 1,200); Defensa Bs. 900 Parcial | contabilidad (CI 4500202-SC): CONSULTA_REPORTE 09:05 |

**Tabla 10.** *Anomalías Estructurales Detectadas en el Estado `0FN`*

| Tipo de Anomalía | Manifestación en `0FN` | Riesgo Técnico y Operativo |
| :--- | :--- | :--- |
| **Atomicidad** | Celdas multivaluadas con múltiples estudiantes, docentes, fases, documentos, cuotas de pago y logs concatenados con `;` o `,`. | Impide aplicar índices B-Tree, operadores de agregación (`SUM`, `AVG`), joins relacionales y validaciones `CHECK`. |
| **Inserción** | Resulta imposible registrar un nuevo estudiante, docente externo, concepto contable o usuario de sistema sin crear previamente un proyecto. | Bloquea el registro anticipado de catálogos y de los 1,040 usuarios institucionales. |
| **Actualización** | Cambiar el correo de un docente, el arancel base de una modalidad o el rol de un usuario obliga a modificar múltiples filas dispersas. | Produce inconsistencias en reportes académicos, saldos de cartera y permisos de acceso. |
| **Eliminación** | Anular o eliminar el único proyecto de una carrera, estudiante o concepto borraría la existencia maestra de la carrera, el estudiante y los comprobantes históricos. | Pérdida irreversible de información institucional y ruptura de la trazabilidad contable y de auditoría. |

**Tabla 11.** *Criterios Formales y Descomposición `0FN → 1FN` (Eliminación de Grupos Repetitivos y Atomicidad)*

| Criterio `1FN` Aplicado | Relación Resultante en `1FN` | Clave Primaria en `1FN` | Atributos Atómicos Resultantes | Dependencias Residuales por Resolver |
| :--- | :--- | :--- | :--- | :--- |
| **R1-1**: Separar cabecera de proyecto con valores simples. | `proyecto_1fn` | `id_proyecto` | `codigo_proyecto`, `titulo`, `descripcion`, `id_carrera`, `nombre_carrera`, `id_facultad`, `nombre_facultad`, `id_modalidad`, `arancel_base`, `id_area`, `nombre_area`, `gestion`, `fecha_inicio`, `fecha_limite`, `fecha_defensa`, `estado`, `nota_final` | Dependencias transitivas hacia `carrera`, `facultad`, `modalidad_graduacion` y `area_tematica`. |
| **R1-2**: Desanidar estudiantes del proyecto. | `proyecto_estudiante_1fn` | `(id_proyecto, id_estudiante)` | `ci`, `codigo_registro`, `nombres`, `apellidos`, `email`, `telefono`, `id_carrera`, `semestre_actual`, `fecha_inscripcion`, `estado_participacion` | Dependencias parciales: atributos personales dependen solo de `id_estudiante`. |
| **R1-3**: Desanidar docentes y roles por proyecto. | `proyecto_docente_rol_1fn` | `(id_proyecto, id_docente, id_rol)` | `ci_docente`, `nombres_doc`, `apellidos_doc`, `grado_academico`, `es_externo`, `codigo_rol`, `nombre_rol`, `es_jurado`, `peso_evaluacion`, `fecha_asignacion`, `activo` | Dependencias parciales sobre `id_docente` e `id_rol`. |
| **R1-4**: Desanidar especialidades de docentes. | `docente_area_1fn` | `(id_docente, id_area)` | `nombres_doc`, `nombre_area`, `anios_experiencia` | Dependencias parciales sobre `id_docente` e `id_area`. |
| **R1-5**: Desanidar entregas, versiones y evaluaciones. | `entrega_1fn`, `documento_1fn`, `evaluacion_1fn`, `auditoria_proyecto_1fn` | `id_entrega`, `id_documento`, `id_evaluacion`, `id_auditoria` | Una fase por fila, una versión de documento por fila, una nota por evaluador y un evento por fila. | Verificar dependencias transitivas de docente/proyecto en `3FN`. |
| **R1-6**: Desanidar obligaciones, pagos y libro diario. | `obligacion_pago_1fn`, `pago_proyecto_1fn`, `movimiento_contable_1fn` | `(id_proyecto, id_estudiante, id_concepto)`, `id_pago`, `id_movimiento` | Conceptos atómicos, montos exigibles, recibo individual y asiento diario individual (`debe`, `haber`). | Dependencia parcial sobre `id_concepto` y transitivas en pagos/asientos. |
| **R1-7**: Desanidar usuarios del sistema y eventos de acceso. | `usuario_sistema_1fn`, `log_acceso_consulta_1fn` | `id_usuario`, `id_log` | Credencial atómica (`username`, `salt_seguridad`, `password_hash`, `ci_cifrado`) y un evento de log por fila (`tipo_evento`, `modulo`, `duracion_ms`). | Separar la relación `1:N` entre usuario y bitácora sin repetir datos de perfil en cada log. |

**Tabla 12.** *Análisis Formal de Dependencias Parciales vs. Completas (`1FN → 2FN`)*

| Relación en `1FN` con Clave Compuesta | Clave Candidata Compuesta | Dependencia Parcial Eliminada (Viola `2FN`) | Dependencia Funcional Completa Conservada | Tablas Resultantes en `2FN` |
| :--- | :--- | :--- | :--- | :--- |
| `proyecto_estudiante_1fn` | `(id_proyecto, id_estudiante)` | `id_estudiante → {ci, codigo_registro, nombres, apellidos, email, telefono, id_carrera, semestre_actual, activo}` | `(id_proyecto, id_estudiante) → {fecha_inscripcion, estado_participacion}` | `estudiante` + `proyecto_estudiante` |
| `proyecto_docente_rol_1fn` | `(id_proyecto, id_docente, id_rol)` | `id_docente → {ci, nombres, apellidos, email, telefono, grado_academico, especialidad_principal, es_externo, activo}` y `id_rol → {codigo, nombre, es_jurado, peso_evaluacion}` | `(id_proyecto, id_docente, id_rol) → {fecha_asignacion, activo}` | `docente` + `rol_academico` + `proyecto_docente_rol` |
| `docente_area_1fn` | `(id_docente, id_area)` | `id_docente → {datos del docente}` y `id_area → {codigo, nombre, descripcion, nivel, id_area_padre}` | `(id_docente, id_area) → {anios_experiencia}` | `docente` + `area_tematica` + `docente_area` |
| `obligacion_pago_1fn` | `(id_proyecto, id_estudiante, id_concepto)` | `id_concepto → {codigo, nombre, tipo_concepto, monto_estandar, obligatorio_para_defensa, activo}` | `(id_proyecto, id_estudiante, id_concepto) → {monto_total, monto_pagado, saldo_pendiente, fecha_emision, fecha_vencimiento, estado_pago}` (con PK subrogada `id_obligacion` + `UNIQUE`) | `concepto_contable` + `obligacion_pago` |

**Tabla 13.** *Eliminación Formal de Dependencias Transitivas (`2FN → 3FN`)*

| Relación de Origen (`2FN`) | Cadena de Dependencia Transitiva (`A → B → C`) | Efecto Negativo Eliminado | Descomposición Formal en `3FN` | Tablas Finales |
| :--- | :--- | :--- | :--- | :--- |
| `proyecto_2fn` / `estudiante_2fn` | `id_proyecto → id_carrera → {codigo, nombre, duracion_semestres, id_facultad}` y `id_carrera → id_facultad → {codigo_facultad, nombre_facultad}` | Repetición de nombres de carrera y facultad en 208 proyectos y 912 estudiantes. | Separar `facultad` y `carrera`; `proyecto` y `estudiante` almacenan únicamente `id_carrera`. | `facultad`, `carrera`, `proyecto`, `estudiante` |
| `proyecto_2fn` | `id_proyecto → id_modalidad → {codigo, nombre, descripcion, nota_minima_aprobacion, arancel_base_titulacion}` | Repetir el tarifario de titulación y nota mínima en cada proyecto. | Centralizar en `modalidad_graduacion`; `proyecto` referencia `id_modalidad`. | `modalidad_graduacion`, `proyecto` |
| `proyecto_2fn` | `id_proyecto → id_area → {codigo, nombre, nivel, id_area_padre}` | Duplicar rutas temáticas jerárquicas en múltiples registros. | Separar `area_tematica` recursiva; `proyecto` referencia `id_area`. | `area_tematica`, `proyecto` |
| `documento_2fn` / `evaluacion_2fn` | `id_documento → id_entrega → id_proyecto` y `id_evaluacion → id_docente → {grado_academico, especialidad}` | Redundancia de proyecto en archivos y de datos docentes en notas. | `documento` referencia solo `id_entrega`; `evaluacion` referencia `id_entrega` e `id_docente`. | `entrega`, `documento`, `evaluacion` |
| `obligacion_pago` / `pago_proyecto` | `id_pago → id_obligacion → {id_proyecto, id_estudiante, id_concepto}` | Repetir proyecto, estudiante y concepto en cada cuota cobrada. | `pago_proyecto` enlaza únicamente a `id_obligacion` con su recibo, monto y método. | `obligacion_pago`, `pago_proyecto` |
| `movimiento_contable` | `id_movimiento → id_pago → {numero_recibo, metodo_pago}` y `id_movimiento → id_docente → {nombre_docente, es_externo}` | Duplicación de metadatos de recibo o de jurado externo en el libro diario. | `movimiento_contable` enlaza `id_proyecto`, `id_pago` (opcional) e `id_docente` (opcional). | `movimiento_contable` |
| `log_acceso_consulta` | `id_log → id_usuario → {nombre_completo, rol_sistema, ci_cifrado}` | Repetir datos personales y cifrados del usuario en cada línea del log de accesos. | `log_acceso_consulta` referencia `id_usuario` (nullable en intentos fallidos) y guarda solo el evento y su latencia (`duracion_ms`). | `usuario_sistema`, `log_acceso_consulta` |

#### Verificación Formal en Forma Normal de Boyce-Codd (`BCNF`)

Una relación `R` se encuentra en **BCNF** si, y solo si, para toda dependencia funcional no trivial `X → Y` válida en `R`, el determinante `X` es una **superclave** de `R`. A diferencia de `3FN`, BCNF elimina incluso anomalías derivadas de claves candidatas compuestas superpuestas donde un atributo no primo determina parte de una clave candidata. La Tabla 14 demuestra el cumplimiento de BCNF para las **21 tablas** del esquema.

**Tabla 14.** *Matriz Formal de Verificación `BCNF` de las 21 Tablas del Esquema*

| # | Tabla | Clave Primaria (PK) | Claves Candidatas Adicionales (`UNIQUE`) | Dependencias Funcionales No Triviales (`X → Y`) | ¿Todo Determinante `X` es Superclave? | Estado BCNF |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: |
| 1 | `facultad` | `id_facultad` | `codigo`, `nombre` | `id_facultad → resto`; `codigo → resto`; `nombre → resto` | Sí | **BCNF** |
| 2 | `carrera` | `id_carrera` | `codigo`, `(id_facultad, nombre)` | `id_carrera → resto`; `codigo → resto`; `(id_facultad, nombre) → resto` | Sí | **BCNF** |
| 3 | `modalidad_graduacion` | `id_modalidad` | `codigo`, `nombre` | `id_modalidad → resto`; `codigo → resto`; `nombre → resto` | Sí | **BCNF** |
| 4 | `area_tematica` | `id_area` | `codigo` | `id_area → resto`; `codigo → resto` | Sí | **BCNF** |
| 5 | `rol_academico` | `id_rol` | `codigo`, `nombre` | `id_rol → resto`; `codigo → resto`; `nombre → resto` | Sí | **BCNF** |
| 6 | `estudiante` | `id_estudiante` | `ci`, `codigo_registro`, `email` | Cada clave candidata (`id_estudiante`, `ci`, `codigo_registro`, `email`) determina unívocamente todos los demás atributos sin determinantes externos. | Sí | **BCNF** |
| 7 | `docente` | `id_docente` | `ci`, `email` | `id_docente → resto`; `ci → resto`; `email → resto` (sin determinantes no superclave). | Sí | **BCNF** |
| 8 | `docente_area` | `(id_docente, id_area)` | Ninguna adicional | `(id_docente, id_area) → anios_experiencia`; ningún atributo no primo determina parte de la clave compuesta. | Sí | **BCNF** |
| 9 | `proyecto` | `id_proyecto` | `codigo_proyecto` | `id_proyecto → resto`; `codigo_proyecto → resto`; ninguna columna no clave determina otra columna no clave. | Sí | **BCNF** |
| 10 | `proyecto_estudiante` | `(id_proyecto, id_estudiante)` | Ninguna adicional | `(id_proyecto, id_estudiante) → {fecha_inscripcion, estado_participacion}`; clave compuesta indivisible. | Sí | **BCNF** |
| 11 | `proyecto_docente_rol` | `(id_proyecto, id_docente, id_rol)` | Ninguna adicional | `(id_proyecto, id_docente, id_rol) → {fecha_asignacion, activo}`; relación ternaria pura sin dependencias parciales ni superpuestas. | Sí | **BCNF** |
| 12 | `entrega` | `id_entrega` | `(id_proyecto, numero_fase)` | `id_entrega → resto`; `(id_proyecto, numero_fase) → resto`. | Sí | **BCNF** |
| 13 | `documento` | `id_documento` | `(id_entrega, version)` | `id_documento → resto`; `(id_entrega, version) → resto`. | Sí | **BCNF** |
| 14 | `evaluacion` | `id_evaluacion` | `(id_entrega, id_docente)` | `id_evaluacion → resto`; `(id_entrega, id_docente) → resto`. | Sí | **BCNF** |
| 15 | `auditoria_proyecto` | `id_auditoria` | Ninguna adicional | `id_auditoria → {id_proyecto, tipo_evento, detalle, usuario_bd, fecha_evento}`. | Sí | **BCNF** |
| 16 | `concepto_contable` | `id_concepto` | `codigo`, `nombre` | `id_concepto → resto`; `codigo → resto`; `nombre → resto`. | Sí | **BCNF** |
| 17 | `obligacion_pago` | `id_obligacion` | `(id_proyecto, id_estudiante, id_concepto)` | `id_obligacion → resto`; `(id_proyecto, id_estudiante, id_concepto) → resto`. | Sí | **BCNF** |
| 18 | `pago_proyecto` | `id_pago` | `numero_recibo` | `id_pago → resto`; `numero_recibo → resto`. | Sí | **BCNF** |
| 19 | `movimiento_contable` | `id_movimiento` | Ninguna adicional | `id_movimiento → {id_proyecto, id_pago, id_docente, cuenta_contable, tipo_movimiento, concepto_glosa, debe, haber, fecha_movimiento, usuario_registro}`. | Sí | **BCNF** |
| 20 | `usuario_sistema` | `id_usuario` | `username` | `id_usuario → resto`; `username → {nombre_completo, rol_sistema, salt_seguridad, password_hash, ci_cifrado, activo, ultimo_acceso, creado_en}`. | Sí | **BCNF** |
| 21 | `log_acceso_consulta` | `id_log` | Ninguna adicional | `id_log → {id_usuario, usuario_app, tipo_evento, modulo, detalle_consulta, duracion_ms, fecha_hora}` (`usuario_app` conserva el literal ingresado incluso cuando `id_usuario` es `NULL` en intentos fallidos). | Sí | **BCNF** |

#### Decisiones de Diseño: Desnormalización Controlada y Justificada

En ingeniería de bases de datos, alcanzar BCNF no impide conservar columnas derivadas puntuales cuando existen razones reglamentarias de inmutabilidad histórica o requisitos estrictos de rendimiento bajo concurrencia, siempre que la consistencia quede garantizada mediante transacciones ACID y restricciones del motor.

**Tabla 15.** *Justificación Formal de Decisiones de Desnormalización Controlada*

| Tabla y Columnas | Naturaleza del Dato | Justificación Técnica y de Negocio | Mecanismo de Blindaje de Integridad |
| :--- | :--- | :--- | :--- |
| `proyecto.nota_final` | Calificación final consolidada al cerrar la defensa pública | Representa el **acta oficial cerrada e inmutable** tras completarse el 100% de ponderación del tribunal. Recalcularla dinámicamente en cada lectura de reportes o histogramas sobre cientos de proyectos penalizaría las consultas y expondría el acta oficial a variaciones históricas. | Calculada y persistida atómicamente en `sp_registrar_evaluacion_y_recalcular` (`FOR UPDATE`), validada por `chk_proyecto_nota_final (0..100)` y auditada por `trg_proyecto_after_update`. |
| `obligacion_pago.monto_pagado` y `obligacion_pago.saldo_pendiente` | Acumulados derivados de `pago_proyecto` (`saldo_pendiente = monto_total - monto_pagado`) | Acelera drásticamente las verificaciones de solvencia previa a defensa (`RN-10`), los filtros paginados de cartera morosa (`idx_obligacion_estado_venc`) y las tarjetas KPI sobre más de 1,000 usuarios sin ejecutar subconsultas `SUM(monto_abonado)` sobre todo el historial de recibos en cada transacción. | Actualizados exclusivamente dentro de transacciones ACID con bloqueo pesimista `SELECT ... FOR UPDATE` en `sp_registrar_pago_proyecto` y `ContabilidadService`, protegidos por `chk_obligacion_pagado_le_total` y `chk_obligacion_saldo_pendiente`. |

---

### Modelo Lógico y Físico

El modelo físico se encuentra implementado en `sql/01_schema_ddl.sql` bajo el motor transaccional **InnoDB** con soporte Unicode completo (`utf8mb4_unicode_ci`). A continuación se documenta el diccionario de datos exhaustivo de las **21 tablas**.

#### Diccionario de Datos Completo (21 Tablas)

##### 1. Tabla `facultad`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_facultad` | `INT AUTO_INCREMENT` | NO | `PK (pk_facultad)` | Identificador único de la facultad. |
| `codigo` | `VARCHAR(20)` | NO | `UNIQUE (uq_facultad_codigo)` | Código institucional (ej. `FING`, `FCEE`, `FCHJ`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (uq_facultad_nombre)` | Nombre oficial de la facultad. |
| `activa` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activa IN (0, 1))` | Estado de vigencia administrativa. |

##### 2. Tabla `carrera`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_carrera` | `INT AUTO_INCREMENT` | NO | `PK (pk_carrera)` | Identificador único de la carrera. |
| `id_facultad` | `INT` | NO | `FK → facultad(id_facultad)` | Facultad a la que pertenece la carrera. |
| `codigo` | `VARCHAR(20)` | NO | `UNIQUE (uq_carrera_codigo)` | Código académico (ej. `ING-SIS`, `ING-IND`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (id_facultad, nombre)` | Nombre único de carrera dentro de su facultad. |
| `duracion_semestres` | `TINYINT` | NO | `CHECK (BETWEEN 4 AND 12)` | Duración reglamentaria en semestres. |

##### 3. Tabla `modalidad_graduacion`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_modalidad` | `INT AUTO_INCREMENT` | NO | `PK (pk_modalidad_graduacion)` | Identificador único de la modalidad. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_modalidad_codigo)` | Código reglamentario de modalidad. |
| `nombre` | `VARCHAR(80)` | NO | `UNIQUE (uq_modalidad_nombre)` | Nombre de la modalidad (Proyecto de Grado, Tesis, etc.). |
| `descripcion` | `VARCHAR(255)` | NO | `NOT NULL` | Descripción normativa de la modalidad. |
| `nota_minima_aprobacion` | `DECIMAL(5,2)` | NO | `DEFAULT 51.00`, `CHECK (0..100)` | Nota mínima requerida para aprobación. |
| `arancel_base_titulacion` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)` | Arancel base de titulación en Bolivianos (Bs.). |

##### 4. Tabla `area_tematica`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_area` | `INT AUTO_INCREMENT` | NO | `PK (pk_area_tematica)` | Identificador único del área temática. |
| `id_area_padre` | `INT` | SÍ | `FK → area_tematica(id_area)` | Referencia recursiva al área superior (`NULL` en nivel 1). |
| `codigo` | `VARCHAR(25)` | NO | `UNIQUE (uq_area_codigo)` | Código jerárquico único del área. |
| `nombre` | `VARCHAR(120)` | NO | `NOT NULL` | Nombre del área, subárea o especialidad. |
| `descripcion` | `VARCHAR(255)` | SÍ | Opcional | Alcance temático de investigación. |
| `nivel` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 5)` | Nivel de profundidad dentro de la taxonomía. |

##### 5. Tabla `rol_academico`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_rol` | `INT AUTO_INCREMENT` | NO | `PK (pk_rol_academico)` | Identificador único del rol académico. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_rol_codigo)` | Código (`TUTOR`, `CO_TUTOR`, `PRESIDENTE_JURADO`, etc.). |
| `nombre` | `VARCHAR(60)` | NO | `UNIQUE (uq_rol_nombre)` | Nombre descriptivo del rol docente. |
| `es_jurado` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (IN (0, 1))` | Indica si el rol forma parte del tribunal evaluador. |
| `peso_evaluacion` | `DECIMAL(5,2)` | NO | `DEFAULT 0.00`, `CHECK (0..100)` | Peso porcentual de calificación en defensa. |

##### 6. Tabla `estudiante`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_estudiante` | `INT AUTO_INCREMENT` | NO | `PK (pk_estudiante)` | Identificador único del estudiante. |
| `ci` | `VARCHAR(20)` | NO | `UNIQUE (uq_estudiante_ci)` | Cédula de identidad única. |
| `codigo_registro` | `VARCHAR(25)` | NO | `UNIQUE (uq_estudiante_codigo_registro)` | Código de matrícula universitaria NUR. |
| `nombres` | `VARCHAR(80)` | NO | `INDEX idx_estudiante_busqueda` | Nombres del estudiante. |
| `apellidos` | `VARCHAR(80)` | NO | `INDEX idx_estudiante_busqueda` | Apellidos del estudiante. |
| `email` | `VARCHAR(120)` | NO | `UNIQUE (uq_estudiante_email)` | Correo electrónico institucional único. |
| `telefono` | `VARCHAR(25)` | SÍ | Opcional | Número telefónico de contacto. |
| `id_carrera` | `INT` | NO | `FK → carrera(id_carrera)`, `INDEX` | Carrera en la que se encuentra inscrito. |
| `semestre_actual` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 14)` | Semestre académico vigente. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Indicador de habilitación (soporta borrado lógico). |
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
| `grado_academico` | `VARCHAR(60)` | NO | `NOT NULL` | Grado académico (`M.Sc.`, `Ph.D.`, `MBA`, `Mgr.`). |
| `especialidad_principal` | `VARCHAR(120)` | NO | `NOT NULL` | Especialidad profesional principal. |
| `es_externo` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (IN (0, 1))` | Distingue docentes de planta (`0`) de consultores externos (`1`). |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Estado de disponibilidad (soporta borrado lógico). |
| `fecha_registro` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de registro. |

##### 8. Tabla `docente_area`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_docente` | `INT` | NO | `PK`, `FK → docente(id_docente)` | Docente especializado. |
| `id_area` | `INT` | NO | `PK`, `FK → area_tematica(id_area)` | Área temática dominada por el docente. |
| `anios_experiencia` | `TINYINT` | NO | `DEFAULT 1`, `CHECK (>= 0)` | Años acreditados de experiencia en el área. |

##### 9. Tabla `proyecto`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT AUTO_INCREMENT` | NO | `PK (pk_proyecto)` | Identificador único del proyecto. |
| `codigo_proyecto` | `VARCHAR(30)` | NO | `UNIQUE (uq_proyecto_codigo)` | Código institucional único (ej. `PRY-2026-001`). |
| `titulo` | `VARCHAR(220)` | NO | `NOT NULL` | Título oficial del trabajo de graduación. |
| `descripcion` | `TEXT` | NO | `NOT NULL` | Descripción y alcance del proyecto. |
| `id_carrera` | `INT` | NO | `FK → carrera(id_carrera)` | Carrera académica responsable. |
| `id_modalidad` | `INT` | NO | `FK → modalidad_graduacion(id_modalidad)` | Modalidad elegida y referencia del arancel base. |
| `id_area` | `INT` | NO | `FK → area_tematica(id_area)` | Área temática asignada. |
| `gestion` | `VARCHAR(15)` | NO | `INDEX idx_proyecto_estado_gestion` | Gestión académica (`1-2026`, `2-2026`). |
| `fecha_inicio` | `DATE` | NO | `NOT NULL` | Fecha de inicio del proyecto. |
| `fecha_limite` | `DATE` | NO | `CHECK (fecha_limite >= fecha_inicio)`, `INDEX` | Fecha límite planificada. |
| `fecha_defensa` | `DATE` | SÍ | Opcional | Fecha programada o ejecutada de defensa pública. |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PROPUESTO'`, `INDEX` | `PROPUESTO`, `EN_DESARROLLO`, `EN_REVISION`, `DEFENSA_PROGRAMADA`, `APROBADO`, `REPROBADO`, `ANULADO`. |
| `nota_final` | `DECIMAL(5,2)` | SÍ | `CHECK (NULL OR 0..100)` | Nota final consolidada del tribunal. |
| `creado_en` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Marca temporal de creación. |

##### 10. Tabla `proyecto_estudiante`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK → proyecto(id_proyecto)` | Proyecto académico. |
| `id_estudiante` | `INT` | NO | `PK`, `FK → estudiante(id_estudiante)` | Estudiante participante del proyecto. |
| `fecha_inscripcion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de inscripción al equipo del proyecto. |
| `estado_participacion` | `ENUM(...)` | NO | `DEFAULT 'ACTIVO'` | `ACTIVO`, `RETIRADO` o `FINALIZADO`. |

##### 11. Tabla `proyecto_docente_rol`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK → proyecto(id_proyecto)` | Proyecto académico supervisado o evaluado. |
| `id_docente` | `INT` | NO | `PK`, `FK → docente(id_docente)` | Docente designado. |
| `id_rol` | `INT` | NO | `PK`, `FK → rol_academico(id_rol)` | Rol académico asignado en el proyecto. |
| `fecha_asignacion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha oficial de nombramiento. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Vigencia de la designación. |

##### 12. Tabla `entrega`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_entrega` | `INT AUTO_INCREMENT` | NO | `PK (pk_entrega)` | Identificador único de la entrega. |
| `id_proyecto` | `INT` | NO | `FK → proyecto`, `UNIQUE (id_proyecto, numero_fase)` | Proyecto propietario de la entrega. |
| `numero_fase` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 6)` | Número de fase secuencial (1 a 6). |
| `tipo_entrega` | `ENUM(...)` | NO | `NOT NULL` | `PERFIL`, `AVANCE_1`, `AVANCE_2`, `BORRADOR_FINAL`, `DOCUMENTO_FINAL`, `DEFENSA`. |
| `titulo_entrega` | `VARCHAR(160)` | NO | `NOT NULL` | Título descriptivo del entregable. |
| `fecha_programada` | `DATE` | NO | `INDEX idx_entrega_fecha_estado` | Fecha límite planificada. |
| `fecha_entrega_real` | `DATE` | SÍ | Opcional | Fecha efectiva en que entregó el estudiante. |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PENDIENTE'`, `INDEX` | `PENDIENTE`, `ENTREGADA`, `CON_OBSERVACIONES`, `APROBADA`, `RECHAZADA`. |
| `observaciones` | `TEXT` | SÍ | Opcional | Observaciones emitidas por el tutor o revisor. |

##### 13. Tabla `documento`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_documento` | `INT AUTO_INCREMENT` | NO | `PK (pk_documento)` | Identificador único del archivo registrado. |
| `id_entrega` | `INT` | NO | `FK → entrega`, `UNIQUE (id_entrega, version)` | Entrega a la que pertenece el documento. |
| `nombre_archivo` | `VARCHAR(180)` | NO | `NOT NULL` | Nombre del archivo adjunto. |
| `ruta_almacenamiento` | `VARCHAR(255)` | NO | `NOT NULL` | Ruta lógica en el repositorio documental. |
| `formato` | `VARCHAR(15)` | NO | `DEFAULT 'PDF'` | Formato del archivo (`PDF`, `DOCX`). |
| `version` | `SMALLINT` | NO | `DEFAULT 1`, `CHECK (>= 1)` | Número de versión del documento dentro de la entrega. |
| `tamano_kb` | `INT` | NO | `CHECK (> 0)` | Tamaño del archivo en kilobytes. |
| `fecha_subida` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de carga. |

##### 14. Tabla `evaluacion`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_evaluacion` | `INT AUTO_INCREMENT` | NO | `PK (pk_evaluacion)` | Identificador único de la evaluación. |
| `id_entrega` | `INT` | NO | `FK → entrega`, `UNIQUE (id_entrega, id_docente)` | Entrega calificada. |
| `id_docente` | `INT` | NO | `FK → docente`, `INDEX idx_evaluacion_docente` | Docente o miembro de jurado evaluador. |
| `nota_obtenida` | `DECIMAL(5,2)` | NO | `CHECK (BETWEEN 0 AND 100)` | Calificación asignada sobre 100 puntos. |
| `porcentaje_ponderacion` | `DECIMAL(5,2)` | NO | `CHECK (> 0 AND <= 100)` | Peso porcentual de la calificación. |
| `comentarios` | `TEXT` | SÍ | Opcional | Dictamen técnico del evaluador. |
| `fecha_evaluacion` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de calificación. |

##### 15. Tabla `auditoria_proyecto`
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_auditoria` | `BIGINT AUTO_INCREMENT` | NO | `PK (pk_auditoria_proyecto)` | Identificador correlativo de auditoría. |
| `id_proyecto` | `INT` | NO | `FK → proyecto`, `INDEX idx_auditoria_proyecto_fecha` | Proyecto auditado. |
| `tipo_evento` | `VARCHAR(40)` | NO | `NOT NULL` | `PROYECTO_CREADO`, `CAMBIO_ESTADO_O_NOTA`, `EVALUACION_REGISTRADA`, `PAGO_REGISTRADO`. |
| `detalle` | `VARCHAR(400)` | NO | `NOT NULL` | Detalle completo del evento ocurrido. |
| `usuario_bd` | `VARCHAR(100)` | NO | `NOT NULL` | Usuario efectivo de MySQL (`CURRENT_USER()`). |
| `fecha_evento` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Marca temporal del evento. |

##### 16. Tabla `concepto_contable` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_concepto` | `INT AUTO_INCREMENT` | NO | `PK (pk_concepto_contable)` | Identificador único del concepto contable. |
| `codigo` | `VARCHAR(30)` | NO | `UNIQUE (uq_concepto_codigo)` | Código (`INSC_PERFIL`, `DER_TUTORIA`, `DER_DEFENSA`, `TRAM_TITULACION`, `ESTIP_JURADO`). |
| `nombre` | `VARCHAR(120)` | NO | `UNIQUE (uq_concepto_nombre)` | Nombre oficial del concepto arancelario o egreso. |
| `tipo_concepto` | `ENUM('INGRESO','EGRESO')` | NO | `DEFAULT 'INGRESO'` | Naturaleza financiera del concepto. |
| `monto_estandar` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Monto estándar en Bs. (`0.00` en `TRAM_TITULACION` al tomarse de la modalidad). |
| `obligatorio_para_defensa` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Determina si bloquea el paso a `DEFENSA_PROGRAMADA`. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Vigencia administrativa del concepto. |

##### 17. Tabla `obligacion_pago` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_obligacion` | `INT AUTO_INCREMENT` | NO | `PK (pk_obligacion_pago)` | Identificador único de la cuenta por cobrar. |
| `id_proyecto` | `INT` | NO | `FK → proyecto`, `UNIQUE (id_proyecto, id_estudiante, id_concepto)` | Proyecto asociado a la obligación. |
| `id_estudiante` | `INT` | NO | `FK → estudiante` | Estudiante obligado al pago. |
| `id_concepto` | `INT` | NO | `FK → concepto_contable` | Concepto arancelario facturado. |
| `monto_total` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Importe total exigible en Bs. |
| `monto_pagado` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0 AND <= monto_total)` | Monto acumulado abonado. |
| `saldo_pendiente` | `DECIMAL(10,2)` | NO | `CHECK (>= 0)` | Saldo vigente por cobrar. |
| `fecha_emision` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de emisión de la obligación. |
| `fecha_vencimiento` | `DATE` | NO | `CHECK (>= fecha_emision)`, `INDEX` | Fecha límite de pago. |
| `estado_pago` | `ENUM(...)` | NO | `DEFAULT 'PENDIENTE'`, `INDEX` | `PENDIENTE`, `PARCIAL`, `PAGADO`, `EXONERADO`, `ANULADO`. |

##### 18. Tabla `pago_proyecto` (Módulo de Contabilidad)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_pago` | `INT AUTO_INCREMENT` | NO | `PK (pk_pago_proyecto)` | Identificador único del abono/pago. |
| `id_obligacion` | `INT` | NO | `FK → obligacion_pago` (`ON DELETE RESTRICT`) | Obligación amortizada. |
| `numero_recibo` | `VARCHAR(35)` | NO | `UNIQUE (uq_pago_numero_recibo)` | Número correlativo irrepetible de recibo oficial. |
| `monto_abonado` | `DECIMAL(10,2)` | NO | `CHECK (> 0)` | Importe recibido en Bs. |
| `metodo_pago` | `ENUM(...)` | NO | `DEFAULT 'QR'` | `EFECTIVO`, `TRANSFERENCIA`, `QR` o `TARJETA`. |
| `fecha_pago` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Fecha y hora exacta del cobro. |
| `observacion` | `VARCHAR(255)` | SÍ | Opcional | Referencia o glosa del comprobante. |

##### 19. Tabla `movimiento_contable` (Módulo de Contabilidad — Libro Diario)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_movimiento` | `BIGINT AUTO_INCREMENT` | NO | `PK (pk_movimiento_contable)` | Correlativo del asiento del libro diario. |
| `id_proyecto` | `INT` | NO | `FK → proyecto` | Proyecto centro de costos. |
| `id_pago` | `INT` | SÍ | `FK → pago_proyecto` (`ON DELETE SET NULL`) | Pago origen en ingresos (`NULL` en egresos). |
| `id_docente` | `INT` | SÍ | `FK → docente` (`ON DELETE RESTRICT`) | Docente jurado beneficiario en egresos (`NULL` en ingresos). |
| `cuenta_contable` | `VARCHAR(80)` | NO | `NOT NULL` | Cuenta contable institucional (`1101-...` o `5102-...`). |
| `tipo_movimiento` | `ENUM('INGRESO','EGRESO')` | NO | `INDEX idx_movimiento_tipo_fecha` | Clasificación del asiento diario. |
| `concepto_glosa` | `VARCHAR(240)` | NO | `NOT NULL` | Glosa contable descriptiva. |
| `debe` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)` | Importe en el Debe (positivo en ingresos). |
| `haber` | `DECIMAL(10,2)` | NO | `DEFAULT 0.00`, `CHECK (>= 0)`, `CHECK (debe > 0 OR haber > 0)` | Importe en el Haber (positivo en egresos a jurados). |
| `fecha_movimiento` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Marca temporal de contabilización. |
| `usuario_registro` | `VARCHAR(100)` | NO | `DEFAULT 'sistema'` | Usuario responsable del asiento. |

##### 20. Tabla `usuario_sistema` (Módulo de Seguridad y Cifrado)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_usuario` | `INT AUTO_INCREMENT` | NO | `PK (pk_usuario_sistema)` | Identificador único de la cuenta de aplicación. |
| `username` | `VARCHAR(40)` | NO | `UNIQUE (uq_usuario_sistema_username)` | Nombre de usuario único para inicio de sesión. |
| `nombre_completo` | `VARCHAR(120)` | NO | `NOT NULL` | Nombre y grado del titular de la cuenta. |
| `rol_sistema` | `ENUM(...)` | NO | `NOT NULL` | `COORDINADOR`, `CONTABILIDAD`, `DOCENTE` o `ESTUDIANTE`. |
| `salt_seguridad` | `VARCHAR(32)` | NO | `NOT NULL` | Sal criptográfica individual concatenada antes del hash. |
| `password_hash` | `CHAR(64)` | NO | `NOT NULL` | Resumen hexadecimal de 256 bits (`SHA2(CONCAT(salt, pass), 256)`). |
| `ci_cifrado` | `VARBINARY(255)` | NO | `NOT NULL` | Cédula de identidad cifrada en binario con `AES_ENCRYPT`. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (IN (0, 1))` | Estado de habilitación de la cuenta. |
| `ultimo_acceso` | `DATETIME` | SÍ | Opcional | Fecha y hora del último inicio de sesión verificado. |
| `creado_en` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de creación de la cuenta. |

##### 21. Tabla `log_acceso_consulta` (Módulo de Bitácora de Accesos y Consultas)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `id_log` | `BIGINT AUTO_INCREMENT` | NO | `PK (pk_log_acceso_consulta)` | Identificador correlativo del evento registrado. |
| `id_usuario` | `INT` | SÍ | `FK → usuario_sistema(id_usuario)` (`ON DELETE SET NULL`) | Usuario autenticado (`NULL` en intentos fallidos o usuarios inexistentes). |
| `usuario_app` | `VARCHAR(60)` | NO | `NOT NULL` | Identificador textual del usuario o script ejecutor (`backup_mysql.ps1`). |
| `tipo_evento` | `ENUM(...)` | NO | `INDEX idx_log_tipo_fecha` | `LOGIN_OK`, `LOGIN_FALLIDO`, `CONSULTA_REPORTE`, `OPERACION_CRUD` o `BACKUP`. |
| `modulo` | `VARCHAR(60)` | NO | `NOT NULL` | Módulo de origen (`Autenticación`, `Reportes`, `Proyectos`, `Participantes`, `Respaldo MySQL`). |
| `detalle_consulta` | `VARCHAR(300)` | NO | `NOT NULL` | Descripción exacta de la consulta, operación o respaldo ejecutado. |
| `duracion_ms` | `INT` | NO | `DEFAULT 0`, `CHECK (duracion_ms >= 0)` | Latencia medida en milisegundos. |
| `fecha_hora` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `INDEX` | Fecha y hora exacta del evento. |

#### Scripts Físicos, Políticas de Integridad, Índices y Triggers

**Tabla 16.** *Inventario de Scripts SQL y de Respaldo Automatizado*

| Orden | Archivo | Sublenguaje / Tipo | Propósito Principal |
| :---: | :--- | :--- | :--- |
| 1 | `sql/01_schema_ddl.sql` | DDL | Crea la BD, las **21 tablas en BCNF**, restricciones, **13 índices B-Tree** y **4 triggers** de auditoría. |
| 2 | `sql/02_seed_dml.sql` | DML | Inserta catálogos NUR, proyectos base, entregas, evaluaciones, obligaciones, pagos, asientos, 4 usuarios (`SHA-256` + `AES`) y logs iniciales. |
| 3 | `sql/03_consultas_reportes.sql` | DQL / DDL | Crea las **6 vistas oficiales**, la consulta recursiva `WITH RECURSIVE`, agregaciones, condicionales, fechas, funciones de sistema y subconsultas. |
| 4 | `sql/04_transacciones_seguridad.sql` | TCL / DCL | Implementa los **3 SPs ACID**, demostración `SAVEPOINT`/`ROLLBACK`, **4 roles DCL** (`GRANT`/`REVOKE`), `SHOW GRANTS` y verificación `SHA-256`/`AES_DECRYPT`. |
| 5 | `sql/06_seed_1000_usuarios.sql` | DML masivo | Carga idempotente hasta **1,040 usuarios** (912 estudiantes + 128 docentes), 208 proyectos, 432 obligaciones, 317 pagos y 380 asientos contables. |
| 6 | `sql/05_analisis_rendimiento.sql` | Diagnóstico | Ejecuta planes `EXPLAIN` (tabular, `TREE`, `JSON`), `SHOW INDEX`, `SHOW STATUS` y consultas sobre `PERFORMANCE_SCHEMA`. |
| 7 | `scripts/backup_mysql.ps1` | Automatización | Genera respaldo lógico `mysqldump --single-transaction`, rota los últimos 7 archivos y registra el evento `BACKUP` en `log_acceso_consulta`. |
| 8 | `scripts/restaurar_backup.ps1` | Recuperación | Valida integridad no vacía de un `.sql` y ejecuta la restauración limpia sobre `mysql_container` midiendo duración total. |

**Tabla 17.** *Políticas de Integridad Referencial (`ON DELETE` / `ON UPDATE`)*

| Política Referencial | Relaciones Cubiertas | Justificación de Diseño |
| :--- | :--- | :--- |
| **`ON DELETE RESTRICT`** + `ON UPDATE CASCADE` | `carrera → facultad`, `area_tematica → area_tematica`, `estudiante → carrera`, `docente_area → area_tematica`, `proyecto → carrera/modalidad/area`, `proyecto_estudiante → estudiante`, `proyecto_docente_rol → docente/rol`, `evaluacion → docente`, `obligacion_pago → estudiante/concepto`, `pago_proyecto → obligacion_pago`, `movimiento_contable → docente` | Impide eliminar catálogos, estudiantes, docentes u obligaciones con historial académico o financiero, preservando la integridad histórica y contable. |
| **`ON DELETE CASCADE`** + `ON UPDATE CASCADE` | `docente_area → docente`, `proyecto_estudiante → proyecto`, `proyecto_docente_rol → proyecto`, `entrega → proyecto`, `documento → entrega`, `evaluacion → entrega`, `auditoria_proyecto → proyecto`, `obligacion_pago → proyecto`, `movimiento_contable → proyecto` | Mantiene limpieza coherente en entidades de composición fuerte (protegida por `RESTRICT` en `pago_proyecto` si existen cobros registrados). |
| **`ON DELETE SET NULL`** + `ON UPDATE CASCADE` | `movimiento_contable → pago_proyecto`, `log_acceso_consulta → usuario_sistema` | Preserva el libro diario y la bitácora de seguridad incluso ante la depuración administrativa de un registro origen. |

**Tabla 18.** *Los 13 Índices Secundarios B-Tree Optimizados para Escala ≥ 1,000 Usuarios*

| # | Nombre del Índice | Tabla | Columnas Indexadas | Propósito Técnico |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `idx_proyecto_estado_gestion` | `proyecto` | `(estado, gestion)` | Filtrado compuesto por estado académico y gestión. |
| 2 | `idx_proyecto_fecha_limite` | `proyecto` | `(fecha_limite)` | Ordenamiento cronológico y alertas de vencimiento. |
| 3 | `idx_entrega_fecha_estado` | `entrega` | `(fecha_programada, estado)` | Control de calendario de entregas pendientes o vencidas. |
| 4 | `idx_evaluacion_docente` | `evaluacion` | `(id_docente)` | Consulta de calificaciones emitidas por docente/jurado. |
| 5 | `idx_auditoria_proyecto_fecha` | `auditoria_proyecto` | `(id_proyecto, fecha_evento)` | Trazabilidad cronológica por proyecto sin full scan. |
| 6 | `idx_estudiante_busqueda` | `estudiante` | `(apellidos, nombres)` | Búsqueda por prefijo y paginación alfabética sobre 912 estudiantes. |
| 7 | `idx_estudiante_carrera_activo` | `estudiante` | `(id_carrera, activo)` | Conteos y filtros de matrícula activa por carrera. |
| 8 | `idx_docente_busqueda` | `docente` | `(apellidos, nombres)` | Covering index para listados de 128 docentes y vistas de carga. |
| 9 | `idx_obligacion_estado_venc` | `obligacion_pago` | `(estado_pago, fecha_vencimiento)` | Cartera morosa/pendiente filtrada por rango de fechas. |
| 10 | `idx_obligacion_proyecto` | `obligacion_pago` | `(id_proyecto, estado_pago)` | Verificación instantánea de solvencia previa a defensa. |
| 11 | `idx_pago_fecha` | `pago_proyecto` | `(fecha_pago)` | Arqueos diarios y recaudación por rango temporal. |
| 12 | `idx_movimiento_tipo_fecha` | `movimiento_contable` | `(tipo_movimiento, fecha_movimiento)` | Libro diario segregado por `INGRESO` y `EGRESO`. |
| 13 | `idx_log_tipo_fecha` | `log_acceso_consulta` | `(tipo_evento, fecha_hora)` | Filtrado rápido de auditoría de logins, consultas, CRUD y backups. |

**Tabla 19.** *Los 4 Triggers de Auditoría Automática Implementados*

| # | Nombre del Trigger | Evento y Tabla | `tipo_evento` en `auditoria_proyecto` | Lógica Verificada |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `trg_proyecto_after_insert` | `AFTER INSERT ON proyecto` | `PROYECTO_CREADO` | Registra código, gestión, estado inicial y `CURRENT_USER()`. |
| 2 | `trg_proyecto_after_update` | `AFTER UPDATE ON proyecto` | `CAMBIO_ESTADO_O_NOTA` | Emplea el operador null-safe `<=>` para auditar solo cambios efectivos en `estado` o `nota_final`. |
| 3 | `trg_evaluacion_after_insert` | `AFTER INSERT ON evaluacion` | `EVALUACION_REGISTRADA` | Resuelve `id_proyecto` y `tipo_entrega` vía `entrega` y registra docente, nota y ponderación. |
| 4 | `trg_pago_after_insert` | `AFTER INSERT ON pago_proyecto` | `PAGO_REGISTRADO` | Resuelve `id_proyecto` vía `obligacion_pago` y audita recibo, monto en Bs. y método de pago. |

---

### Consultas SQL y Álgebra Relacional

Para vincular el fundamento formal de Base de Datos I con su ejecución práctica en MySQL 8.4, la Tabla 20 expresa las consultas representativas del sistema en **Álgebra Relacional** (utilizando los operadores estándar `σ` selección, `π` proyección, `⋈` reunión, `−` diferencia y `γ` agrupación/agregación) junto con su equivalencia SQL real.

**Tabla 20.** *Correspondencia Formal entre Álgebra Relacional y Consultas SQL del Proyecto*

| Operación Relacional | Expresión Formal en Álgebra Relacional | Consulta SQL Equivalente en `control_proyectos_academicos` |
| :--- | :--- | :--- |
| **Selección y Proyección (`σ`, `π`)** | `π_{id_proyecto, codigo_proyecto, titulo, nota_final} (σ_{estado = 'APROBADO' ∧ gestion = '1-2026'} (proyecto))` | `SELECT id_proyecto, codigo_proyecto, titulo, nota_final FROM proyecto WHERE estado = 'APROBADO' AND gestion = '1-2026';` |
| **Reunión Equijoin (`⋈`)** | `π_{codigo_proyecto, titulo, nombre_carrera, nombre_modalidad} ((proyecto ⋈_{proyecto.id_carrera = carrera.id_carrera} carrera) ⋈_{proyecto.id_modalidad = modalidad_graduacion.id_modalidad} modalidad_graduacion)` | `SELECT p.codigo_proyecto, p.titulo, c.nombre, m.nombre FROM proyecto p INNER JOIN carrera c ON c.id_carrera = p.id_carrera INNER JOIN modalidad_graduacion m ON m.id_modalidad = p.id_modalidad;` |
| **Diferencia / Antijoin (`−`)** | `π_{id_estudiante} (σ_{activo = 1} (estudiante)) − π_{id_estudiante} (proyecto_estudiante)` | `SELECT e.id_estudiante FROM estudiante e WHERE e.activo = 1 AND NOT EXISTS (SELECT 1 FROM proyecto_estudiante pe WHERE pe.id_estudiante = e.id_estudiante);` |
| **Agrupación y Agregación (`γ`)** | `_{facultad.nombre, carrera.nombre} γ_{COUNT(id_proyecto), AVG(nota_final), MIN(nota_final), MAX(nota_final)} (facultad ⋈ carrera ⟕ proyecto)` | `SELECT f.nombre, c.nombre, COUNT(p.id_proyecto), ROUND(AVG(p.nota_final), 2), MIN(p.nota_final), MAX(p.nota_final) FROM facultad f INNER JOIN carrera c ON c.id_facultad = f.id_facultad LEFT JOIN proyecto p ON p.id_carrera = c.id_carrera GROUP BY f.id_facultad, f.nombre, c.id_carrera, c.nombre;` |
| **Selección de Solvencia Contable (`σ`, `γ`, `⋈`)** | `σ_{saldo_obligatorio = 0} (_{id_proyecto} γ_{SUM(saldo_pendiente) → saldo_obligatorio} (σ_{obligatorio_para_defensa = 1 ∧ estado_pago ∉ {'ANULADO','EXONERADO'}} (obligacion_pago ⋈ concepto_contable)))` | Implementada en la vista `vw_estado_cuenta_proyectos` para clasificar cada proyecto como `SOLVENTE_PARA_DEFENSA` o `CON_DEUDA_PENDIENTE`. |

#### Las 6 Vistas Oficiales y Evidencia Real Ejecutada en MySQL 8.4.13

Todas las vistas definidas en `sql/03_consultas_reportes.sql` son 100% compatibles con `sql_mode = ONLY_FULL_GROUP_BY` y evitan productos cartesianos mediante subconsultas derivadas preagrupadas.

**Tabla 21.** *Catálogo de las 6 Vistas SQL Consumidas por la Aplicación Java*

| # | Vista SQL | Módulo | Técnicas SQL Aplicadas | Reporte en la Aplicación |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `vw_reporte_calificaciones` | Académico | Subconsultas derivadas independientes, `GROUP_CONCAT`, `COUNT`, `AVG`, `MIN`, `MAX`, `CASE WHEN`. | Reporte 1: Calificaciones y Resultado Académico. |
| 2 | `vw_reporte_tutores_carga` | Académico | `LEFT JOIN` a agregación docente, `COUNT(DISTINCT CASE ...)`, `AVG`, semáforo `nivel_carga`. | Reporte 2: Carga Académica de Tutores y Jurados. |
| 3 | `vw_reporte_fechas_entregas` | Académico | `DATEDIFF`, `CURDATE()`, `CASE WHEN` de puntualidad (`ANTICIPADA` a `VENCIDA`), conteo documental. | Reporte 3: Control de Fechas de Entrega. |
| 4 | `vw_trazabilidad_proyectos` | Auditoría | `INNER JOIN` entre `auditoria_proyecto` y `proyecto` ordenado cronológicamente. | Reporte 4: Trazabilidad y Auditoría de Proyectos. |
| 5 | `vw_estado_cuenta_proyectos` | Contabilidad | Subconsultas derivadas de estudiantes y obligaciones, `SUM(CASE ...)`, estado `SOLVENTE_PARA_DEFENSA`. | Reporte 5: Estado de Cuenta y Solvencia para Defensa. |
| 6 | `vw_resumen_contable_modalidad` | Contabilidad | Agregación por modalidad y gestión cruzando cartera (`obligacion_pago`) y egresos (`movimiento_contable`). | Reporte 6: Resumen Contable por Modalidad y Gestión. |

**Tabla 22.** *Evidencia Real Ejecutada en MySQL 8.4.13 — Vista `vw_resumen_contable_modalidad` (208 Proyectos)*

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

**Tabla 23.** *Evidencia Real Ejecutada en MySQL 8.4.13 — Extracto de `vw_estado_cuenta_proyectos` (Muestra Base NUR)*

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

**Tabla 24.** *Cobertura de Operadores, Funciones SQL, Subconsultas y CTE Recursivo (`sql/03_consultas_reportes.sql`)*

| Categoría SQL | Operadores / Funciones Implementadas | Aplicación Real en el Proyecto |
| :--- | :--- | :--- |
| **Operadores de Comparación y Lógicos** | `=`, `<>`, `<`, `<=`, `>`, `>=`, `BETWEEN`, `IN`, `NOT IN`, `LIKE`, `IS NULL`, `IS NOT NULL`, `<=>` (null-safe) | Filtros de fechas, validación de rangos de nota, búsquedas por prefijo en estudiantes y detección exacta de cambios en `trg_proyecto_after_update`. |
| **Funciones Agregadas y Agrupadas** | `COUNT`, `COUNT(DISTINCT)`, `AVG`, `SUM`, `MIN`, `MAX`, `GROUP_CONCAT`, `GROUP BY`, `HAVING` | Estadísticas por facultad/carrera, volumen documental (`SUM(tamano_kb)`), histograma de calificaciones y balance contable por modalidad. |
| **Funciones Condicionales** | `CASE WHEN`, `IF`, `COALESCE`, `IFNULL` | Semáforo ejecutivo de proyectos, resultado con distinción (`>= 90`), vinculación docente y clasificación `SOLVENTE_PARA_DEFENSA`. |
| **Funciones de Fechas** | `CURDATE()`, `NOW()`, `DATEDIFF`, `TIMESTAMPDIFF`, `DATE_ADD`, `DATE_FORMAT` | Días de adelanto/retraso en entregas, duración en meses del proyecto y cálculo automático de prórroga máxima de 30 días. |
| **Funciones de Sistema** | `VERSION()`, `DATABASE()`, `CURRENT_USER()`, `USER()`, `CONNECTION_ID()`, `LAST_INSERT_ID()` | Diagnóstico en vivo en `MainFrame`, trazabilidad automática de usuario en triggers y encadenamiento en procedimientos almacenados. |
| **Subconsultas** | Escalares (`> AVG`), correlacionadas (`COUNT(*) > 1`), `IN`, `EXISTS`, `NOT EXISTS` y tablas derivadas | Proyectos sobre la media, entregas multiversión, jurados de Ingeniería, estudiantes sin proyecto y proyectos evaluados. |
| **Consulta Jerárquica Recursiva** | `WITH RECURSIVE jerarquia_areas` (`UNION ALL`) | Reconstrucción de rutas completas de 3 niveles sobre las 12 áreas temáticas (ej. `Tecnología e Innovación Digital > Ingeniería de Software y Bases de Datos > Arquitectura Web y Sistemas Empresariales`). |

---

### Consultas desde Lenguaje de Programación (Java 17 + JDBC + Swing)

La capa de aplicación fue construida en **Java 17 LTS** sin frameworks complejos, manteniendo una arquitectura en capas limpia y comprensible para segundo semestre, donde `App.java` funciona como *Composition Root* ensamblando el pool de conexiones, el gestor transaccional, nueve repositorios JDBC, ocho servicios de negocio y la interfaz Swing con inicio de sesión obligatorio (`LoginDialog`).

[[DIAGRAMA_ARQUITECTURA_V3]]

#### Gestión de Conexiones, Transacciones y Seguridad contra Inyección SQL

- **Pool de Conexiones (`SimpleConnectionPool`)**: implementa `ConnectionProvider` utilizando una cola concurrente `ArrayBlockingQueue<Connection>` con tamaño máximo de **10 conexiones** configuradas desde `resources/db.properties`. Cada conexión se entrega envuelta en un `Proxy` dinámico que intercepta `close()` para devolverla limpia al pool previa verificación `isValid(2)`, reduciendo drásticamente el costo de handshake TCP ante carga concurrente.
- **Transacciones ACID en Java (`JdbcTransactionManager`)**: mantiene la conexión activa por hilo mediante `ThreadLocal<Connection>`, desactiva `autoCommit` (`setAutoCommit(false)`), ejecuta múltiples repositorios bajo la misma transacción y aplica `commit()` o `rollback()` automático ante cualquier excepción.
- **Prevención de Inyección SQL y Manejo de Errores**: el 100% de las sentencias JDBC emplea `PreparedStatement` con parámetros ligados (`?`). Las excepciones se estructuran en una jerarquía semántica clara (`SistemaProyectosException` → `ReglaNegocioException`, `EntidadNoEncontradaException`, `PersistenciaException`), traduciendo fallos de dominio en mensajes comprensibles en la UI sin exponer trazas técnicas al usuario final.

**Tabla 25.** *Cobertura de Operaciones CRUD Completas desde Java 17 + JDBC*

| Entidad / Agregado | `CREATE` (Alta) | `READ` (Consulta / Paginación) | `UPDATE` (Modificación) | `DELETE` (Borrado Lógico / Anulación) |
| :--- | :--- | :--- | :--- | :--- |
| **Proyecto** (`ProyectosPanel` / `JdbcProyectoRepository`) | Alta transaccional de proyecto + grupo (1–2 estudiantes) + tutor + fase 1 `PERFIL` + obligaciones contables. | Búsqueda paginada (`LIMIT 25 OFFSET ?`) por código, título, gestión y estado; detalle de participantes. | Edición de título, descripción, carrera, modalidad, área, gestión y fecha límite (bloqueada en `APROBADO`/`ANULADO`); cambio de estado con verificación de solvencia. | Transición controlada al estado `ANULADO` (preservando historial y auditoría sin pérdida de integridad referencial). |
| **Estudiante** (`ParticipantesPanel` / `JdbcEstudianteRepository`) | Registro con validación fail-fast de CI, matrícula, correo y carrera. | Listado paginado (`LIMIT 25`) por apellido/CI/código y vista polimórfica `List<Persona>`. | Edición de nombres, apellidos, correo, teléfono, carrera y semestre actual. | **Borrado lógico** (`activo = 0`) mediante botón *Desactivar*, protegiendo proyectos y obligaciones históricas. |
| **Docente** (`ParticipantesPanel` / `JdbcDocenteRepository`) | Alta de docente interno o consultor externo con grado y especialidad. | Listado paginado (`LIMIT 25`) y consulta de carga académica como tutor/jurado. | Actualización de datos personales, grado académico, especialidad y vinculación externa. | **Borrado lógico** (`activo = 0`) mediante botón *Desactivar*, conservando evaluaciones y estipendios. |
| **Entrega, Documento y Evaluación** (`EntregasEvaluacionesPanel`) | Programación de entregas (fases 1–6), carga de documentos versionados y registro atómico de evaluaciones. | Consulta de entregas, versiones documentales y evaluaciones por proyecto. | Actualización automática de estado de entrega y recálculo ponderado de `proyecto.nota_final` al completar 100% en `DEFENSA`. | Integridad preservada (sin borrado físico de actas o versiones aprobadas). |
| **Contabilidad** (`ContabilidadPanel` / `JdbcContabilidadRepository`) | Generación de obligaciones por modalidad, cobro con recibo único (`pago_proyecto`) y registro de estipendios (`EGRESO`). | KPIs globales en vivo, obligaciones paginadas por estado y libro diario cronológico. | Actualización atómica de `monto_pagado`, `saldo_pendiente` y `estado_pago` (`PARCIAL`/`PAGADO`) con `FOR UPDATE`. | Estados `EXONERADO` / `ANULADO` controlados; prohibición de `DELETE` en recibos y asientos contables. |
| **Seguridad y Logs** (`LoginDialog` / `JdbcSeguridadRepository`) | Registro automático de `LOGIN_OK`, `LOGIN_FALLIDO`, `CONSULTA_REPORTE`, `OPERACION_CRUD` y `BACKUP`. | Autenticación verificando `SHA-256` salado + descifrado `AES_DECRYPT` de CI; visor de los últimos 100 logs en `ReportesPanel`. | Actualización de `usuario_sistema.ultimo_acceso` tras cada autenticación exitosa. | Bitácora de solo inserción (`append-only`), garantizando no repudio. |

**Tabla 26.** *Aplicación de los 4 Pilares de la POO y los Principios SOLID/KISS en Java 17*

| Principio / Pilar | Implementación Concreta en `src/main/java/edu/nur/proyectos/` | Beneficio Técnico |
| :--- | :--- | :--- |
| **Abstracción** | Clase abstracta `Persona`; interfaces `Identificable`, `ConnectionProvider`, `TransactionManager`, `GeneradorReporte` y 9 interfaces de repositorio. | Desacopla el dominio universitario de los detalles de JDBC y Swing. |
| **Encapsulamiento** | Campos `private` con validación fail-fast en constructores y setters de todas las entidades académicas, contables y de seguridad. | Evita objetos en estado inconsistente antes de llegar a la base de datos. |
| **Herencia** | `Estudiante extends Persona` y `Docente extends Persona`; `AbstractGeneradorReporte` para los 6 reportes. | Elimina duplicación de atributos comunes y formateo tabular. |
| **Polimorfismo** | `List<Persona>` en `ParticipantesPanel` (`getTipoParticipante()`, `getResumenPerfil()`) y `List<GeneradorReporte>` en `ReportesPanel`. | Permite procesar participantes y reportes uniformemente sin condicionales rígidos. |
| **SRP** | Separación estricta en paquetes `config`, `exception`, `model`, `repository`, `service`, `ui` y `ui.graficos`. | Cada clase posee una única razón de cambio. |
| **OCP** | Extender de 4 a 6 reportes (incorporando los 2 contables) solo requirió implementar `GeneradorReporte` sin alterar `ReporteService`. | Escalabilidad funcional limpia sin riesgo de regresión. |
| **LSP** | `Estudiante`/`Docente` sustituyen a `Persona`; `SimpleConnectionPool` sustituye a `ConnectionProvider`; fakes de prueba sustituyen a repositorios JDBC. | Intercambiabilidad garantizada en ejecución y pruebas. |
| **ISP** | 9 interfaces de repositorio cohesivas por agregado (`CatalogoRepository`, `EstudianteRepository`, `DocenteRepository`, `ProyectoRepository`, `EntregaRepository`, `EvaluacionRepository`, `ReporteRepository`, `ContabilidadRepository`, `SeguridadRepository`). | Ningún servicio depende de métodos que no utiliza. |
| **DIP + KISS** | `App.java` inyecta todas las dependencias por constructor; cero frameworks pesados y 5 pestañas directas comprensibles para 2.º semestre. | Permite ejecutar 21 pruebas unitarias puras sin MySQL y 11 pruebas reales en MySQL 8.4. |

**Tabla 27.** *Resultados Verificados de la Suite de Pruebas Automatizadas (`32/32 Aprobadas`)*

| Suite (`src/test/java/edu/nur/proyectos/`) | Tipo de Prueba | Casos | Resultado | Cobertura Verificada |
| :--- | :--- | :---: | :---: | :--- |
| `DominioPooTest` | Unitaria (memoria) | 7 | **7/7 PASS** | Herencia/polimorfismo de `Persona`, encapsulamiento fail-fast de entidades y jerarquía `AreaTematica`. |
| `ServiciosTransaccionalesTest` | Unitaria con fakes (DIP) | 5 | **5/5 PASS** | Alta transaccional de proyecto, validaciones de grupo/tutor, estados terminales, recálculo ponderado y reportes OCP/LSP. |
| `ContabilidadTest` | Unitaria con fakes (DIP) | 5 | **5/5 PASS** | Generación de obligaciones por modalidad, cobros parciales/totales, rechazo de sobrepago, bloqueo de defensa con deuda, estipendios y 2 reportes financieros. |
| `SeguridadYCrudTest` | Unitaria con fakes (DIP) | 4 | **4/4 PASS** | Política de fortaleza de contraseñas, eventos `LOGIN_OK`/`LOGIN_FALLIDO`, registro de `CONSULTA_REPORTE`/`OPERACION_CRUD` con `usuarioActual`, y `UPDATE` de proyecto con bloqueo en estados terminales. |
| `IntegracionMysqlTest` | Integración real MySQL 8.4 | 11 | **11/11 PASS** | Diagnóstico MySQL 8.4, catálogos y 12 áreas en 3 niveles, participantes/entregas reales, reportes complejos, `ROLLBACK` ACID en proyecto, escala 1,040 usuarios + paginación + pool, módulo contable real, `ROLLBACK` ACID en pago, autenticación `SHA-256` + `AES_DECRYPT` + log real, histograma de 5 intervalos con promedio `> 0`, y CRUD `UPDATE` en `PRY-2026-005` con `ROLLBACK` ACID. |
| **TOTAL `TestRunner`** | **Completa** | **32** | **32/32 PASS (0 fallidas)** | **100% de reglas académicas, contables, de seguridad, CRUD, histograma y ACID verificadas.** |

---

### Consultas desde la Aplicación (Gráficos Estadísticos)

Dentro de la primera pestaña de la aplicación (**Reportes** → subpestaña *Gráficos Estadísticos*), el componente `PanelGraficosEstadisticos` consulta en vivo a MySQL 8.4 y renderiza una grilla `2 × 2` con **4 gráficos vectoriales nativos** en Java Swing (`Graphics2D` con antialiasing), cumpliendo los tres formatos gráficos exigidos por la consigna (**Torta**, **Barras** e **Histograma**) más el indicador complementario de **Carga Docente**.

[[GRAFICOS_APLICACION_SWING]]

**Tabla 28.** *Especificación de los 4 Gráficos Estadísticos en Vivo desde la Aplicación Swing*

| # | Formato Exigido | Componente Swing | Consulta SQL / Fuente en MySQL 8.4 | Datos Reales Visualizados |
| :---: | :--- | :--- | :--- | :--- |
| 1 | **Distribución en Torta (Dona)** | `GraficoDonaEstadosPanel` | `SELECT estado, COUNT(*) FROM proyecto GROUP BY estado` | Distribución porcentual y absoluta de los **208 proyectos** a través de sus 7 estados (`PROPUESTO`, `EN_DESARROLLO`, `EN_REVISION`, `DEFENSA_PROGRAMADA`, `APROBADO`, `REPROBADO`, `ANULADO`), con total central y leyenda cromática. |
| 2 | **Distribución en Barras Agrupadas** | `GraficoBarrasContabilidadPanel` | Agregación sobre `vw_resumen_contable_modalidad` por modalidad | Comparativa visual en Bolivianos (Bs.) de **Total Recaudado** (Bs. 612,650.00) frente a **Saldo por Cobrar** (Bs. 265,250.00) en las 4 modalidades de graduación (*Proyecto de Grado*, *Tesis de Grado*, *Trabajo Dirigido* y *Excelencia Académica*). |
| 3 | **Distribución en Histograma** | `GraficoHistogramaNotasPanel` | Agrupación `CASE WHEN` sobre `proyecto.nota_final IS NOT NULL` en 5 intervalos contiguos + `AVG(nota_final)` | Distribución de frecuencias de los **93 proyectos calificados** en 5 barras contiguas sin separación: **`0-50`: 19**, **`51-65`: 11**, **`66-80`: 18**, **`81-90`: 23** y **`91-100`: 22**, destacando con línea vertical punteada el **umbral mínimo de aprobación en 51 puntos** y mostrando el promedio general en la cabecera. |
| 4 | **Distribución en Barras Horizontales** | `GraficoCargaTutoresPanel` | Top 6 de `vw_reporte_tutores_carga` ordenado por `total_asignaciones DESC` | Ranking de los **6 docentes con mayor carga académica**, diferenciando gráficamente asignaciones como tutor frente a participaciones como jurado evaluador. |

---

### Auditoría y Seguridad

La seguridad del sistema se articula en cinco capas complementarias: control de acceso DCL por roles de mínimo privilegio, protección criptográfica de contraseñas y datos personales, auditoría dual (negocio y accesos), respaldo lógico automatizado con recuperación probada y monitoreo de desempeño del motor.

#### 1. Control de Acceso Basado en Roles (DCL — Principio de Mínimo Privilegio)

**Tabla 29.** *Roles y Permisos Efectivos Verificados con `SHOW GRANTS` en MySQL 8.4.13*

| Rol DCL | Usuario MySQL | Privilegios Otorgados (`GRANT`) | Restricciones Verificadas (`REVOKE` / Omisión) |
| :--- | :--- | :--- | :--- |
| **`rol_coordinador`** | `usr_coordinador@%` | `SELECT, INSERT, UPDATE, DELETE, EXECUTE` sobre `control_proyectos_academicos.*`. | Sin privilegios globales de servidor (`SUPER`, `DROP DATABASE`, `GRANT OPTION`). |
| **`rol_docente`** | `usr_docente@%` | `SELECT` en todo el esquema; `UPDATE` en `entrega`; `INSERT, UPDATE` en `evaluacion`; `EXECUTE` en `sp_registrar_evaluacion_y_recalcular`. | No puede modificar proyectos, eliminar documentos ni escribir en tablas contables. |
| **`rol_estudiante`** | `usr_estudiante@%` | `SELECT` en catálogos, `proyecto`, `proyecto_estudiante`, `entrega`, `documento`, `vw_reporte_calificaciones` y `vw_reporte_fechas_entregas`; `INSERT` en `documento`. | **`REVOKE DELETE ON documento`** ejecutado y verificado; sin acceso a evaluaciones ni módulo contable. |
| **`rol_contabilidad`** | `usr_contabilidad@%` | `SELECT` en catálogos, actores, proyectos y 2 vistas contables; `SELECT, INSERT, UPDATE` en `obligacion_pago`; `SELECT, INSERT` en `pago_proyecto` y `movimiento_contable`; `EXECUTE` en `sp_registrar_pago_proyecto`. | Prohibición de `DELETE` sobre pagos y libro diario; sin permisos de escritura académica. |

Evidencia literal capturada de `SHOW GRANTS` en `sql/04_transacciones_seguridad.sql`:

```text
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON `control_proyectos_academicos`.* TO `usr_coordinador`@`%`
GRANT UPDATE ON `control_proyectos_academicos`.`entrega` TO `usr_docente`@`%`
GRANT INSERT, UPDATE ON `control_proyectos_academicos`.`evaluacion` TO `usr_docente`@`%`
GRANT EXECUTE ON PROCEDURE `control_proyectos_academicos`.`sp_registrar_evaluacion_y_recalcular` TO `usr_docente`@`%`
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`documento` TO `usr_estudiante`@`%`
GRANT SELECT, INSERT, UPDATE ON `control_proyectos_academicos`.`obligacion_pago` TO `usr_contabilidad`@`%`
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`pago_proyecto` TO `usr_contabilidad`@`%`
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`movimiento_contable` TO `usr_contabilidad`@`%`
GRANT EXECUTE ON PROCEDURE `control_proyectos_academicos`.`sp_registrar_pago_proyecto` TO `usr_contabilidad`@`%`
```

#### 2. Contraseñas Seguras (`SHA-256` con Sal) y Cifrado de Columnas (`AES`)

Ninguna contraseña se almacena en texto plano. En `usuario_sistema`, cada cuenta posee una sal única (`salt_seguridad`) y un resumen criptográfico `SHA2(CONCAT(salt_seguridad, password), 256)` de 64 caracteres hexadecimales. Asimismo, el documento de identidad se protege en reposo con `AES_ENCRYPT(ci, clave_simetrica)` en una columna `VARBINARY(255)` y solo se descifra bajo autenticación válida mediante `AES_DECRYPT`. La Tabla 30 reproduce la salida real obtenida en MySQL 8.4.13.

**Tabla 30.** *Evidencia Real de Hash `SHA-256` y Cifrado `AES_ENCRYPT` / `AES_DECRYPT` en `usuario_sistema`*

| `username` | `rol_sistema` | `sha256_prefijo` (16 hex iniciales) | `ci_aes_hex` (Binario Cifrado en BD) | `ci_descifrado` (`AES_DECRYPT`) |
| :--- | :--- | :--- | :--- | :--- |
| `coordinador` | `COORDINADOR` | `3b11d7dfe28e1073` | `5AEEBC0E3DC680C102258DA77B2BE427` | `4500101-SC` |
| `contabilidad` | `CONTABILIDAD` | `9f4b0ca36bb9ab16` | `C80139F3F6EFF6FE5BF0CF9A7B2C8B66` | `4500202-SC` |
| `docente` | `DOCENTE` | `890f57de1aa7f350` | `A1DCC73BAE9C9255570C0906BB85F54D` | `4521890-SC` |
| `estudiante` | `ESTUDIANTE` | `78bda7c02480b47b` | `AFE47BEBD1C2B61E2C127D377BE9FE41` | `9821450-SC` |

#### 3. Registro Dual de Logs de Acceso, Consultas y Triggers de Auditoría

La trazabilidad se implementa en dos niveles independientes: los **4 triggers automáticos** sobre `auditoria_proyecto` (Tabla 19, con **544 eventos** registrados automáticamente durante la carga y operación) y la tabla `log_acceso_consulta`, consultable en vivo desde el botón *Logs de Acceso y Consultas* en `ReportesPanel`.

**Tabla 31.** *Eventos Auditados en la Bitácora `log_acceso_consulta`*

| `tipo_evento` | Origen de Disparo | Información Almacenada | Utilidad de Auditoría |
| :--- | :--- | :--- | :--- |
| `LOGIN_OK` | `LoginDialog` → `SeguridadService` | `id_usuario`, `usuario_app`, latencia y timestamp. | Confirma accesos legítimos y actualiza `ultimo_acceso`. |
| `LOGIN_FALLIDO` | `LoginDialog` → `SeguridadService` | `usuario_app` intentado (`id_usuario = NULL` si no existe) y detalle del rechazo. | Detecta intentos de intrusión o fuerza bruta. |
| `CONSULTA_REPORTE` | `ReportesPanel` | Título del reporte generado y tiempo exacto en `duracion_ms`. | Monitorea qué usuario consultó información académica o financiera y su latencia. |
| `OPERACION_CRUD` | `ProyectosPanel`, `ParticipantesPanel` | Entidad afectada, tipo de operación (`CREATE`, `UPDATE`, `DESACTIVAR`) y detalle. | Complementa los triggers a nivel de usuario de aplicación. |
| `BACKUP` | `scripts/backup_mysql.ps1` | Nombre del archivo `.sql`, tamaño en KB y `duracion_ms` de `mysqldump`. | Certifica el cumplimiento periódico de la política de respaldos. |

#### 4. Respaldo Automatizado y Recuperación (`mysqldump`)

Para garantizar continuidad operativa ante fallos de disco o errores humanos, se implementaron los scripts PowerShell `scripts/backup_mysql.ps1` y `scripts/restaurar_backup.ps1`:

- **Consistencia transaccional sin bloqueo**: ejecuta `mysqldump --single-transaction --routines --triggers --events --default-character-set=utf8mb4` contra `mysql_container`, capturando en un solo snapshot consistente las 21 tablas, 6 vistas, 4 triggers y 3 procedimientos almacenados.
- **Rotación automática**: conserva los últimos **7 respaldos** (`backup_nur_YYYYMMDD_HHMMSS.sql`) en la carpeta `backups/`, eliminando automáticamente los archivos obsoletos para evitar saturación de disco.
- **Evidencia real ejecutada**: en la prueba de verificación se generó el archivo `backups/backup_nur_20261129_120457.sql` con un tamaño de **518.68 KB**, completado en **864 ms** e insertando automáticamente su registro `BACKUP` en `log_acceso_consulta`.
- **Programación periódica en Windows**: el script admite ejecución desatendida desde el **Programador de Tareas de Windows** (Task Scheduler) mediante una tarea diaria a las 02:00 horas invocando `powershell.exe -NoProfile -ExecutionPolicy Bypass -File "C:\Users\Romina\OneDrive\ProyectoCalculo\scripts\backup_mysql.ps1"`, complementada con restauración probada mediante `scripts/restaurar_backup.ps1 -ArchivoSql "backups\backup_nur_20261129_120457.sql"`.

#### 5. Análisis de Rendimiento con `EXPLAIN`, `SHOW STATUS` y `PERFORMANCE_SCHEMA`

Sobre el volumen completo de **1,040 usuarios reales** (912 estudiantes + 128 docentes), 208 proyectos, 432 obligaciones, 317 pagos y 380 asientos, se ejecutó `sql/05_analisis_rendimiento.sql` tras actualizar estadísticas con `ANALYZE TABLE`.

**Tabla 32.** *Planes de Ejecución Verificados con `EXPLAIN` y `EXPLAIN FORMAT=TREE` (1,040 Usuarios)*

| Consulta Analizada | Tipo (`type`) | Índice Usado (`key`) | Filas Estimadas | Interpretación Técnica |
| :--- | :---: | :--- | :---: | :--- |
| Proyectos `estado = 'APROBADO'` y `gestion = '1-2026'` | `ref` | `idx_proyecto_estado_gestion` | 57 | Acceso compuesto directo sin escaneo completo de `proyecto`. |
| Estudiantes `apellidos LIKE 'M%' LIMIT 25 OFFSET 0` | `range` | `idx_estudiante_busqueda` | 239 (corte 25) | `Index range scan` + `Using index condition`; evita leer los 912 registros. |
| Obligaciones `estado_pago = 'PENDIENTE'` por vencimiento | `range` | `idx_obligacion_estado_venc` | 115 | `Index range scan` sobre índice compuesto contable (`cost=52`). |
| Vista `vw_reporte_tutores_carga` (128 docentes) | `index` | `idx_docente_busqueda` | 128 | Covering index scan sobre docentes + lookup por FK en `proyecto_docente_rol`. |
| Vista `vw_estado_cuenta_proyectos` (top 25 con deuda) | `index` / `ref` / `eq_ref` | `uq_modalidad_nombre`, `fk_proyecto_modalidad`, `PRIMARY`, `fk_obligacion_concepto` | 25 (chunk) | Joins indexados con ordenamiento limitado a 25 filas por lote. |
| Vista `vw_resumen_contable_modalidad` | `index` / `ref` | `idx_obligacion_proyecto`, `fk_movimiento_proyecto`, `fk_proyecto_modalidad` | 432 / 380 | Preagregación independiente de cartera y egresos sin producto cartesiano. |
| Jerarquía `WITH RECURSIVE jerarquia_areas` | `ref` | `fk_area_padre` | 7.5 | Recorrido jerárquico indexado por `id_area_padre` (`cost=6.31..8.55`). |

**Tabla 33.** *Métricas Reales de `SHOW STATUS` y `PERFORMANCE_SCHEMA` en MySQL 8.4.13*

| Métrica Inspeccionada | Valor Real Medido | Diagnóstico Técnico |
| :--- | :--- | :--- |
| `Innodb_buffer_pool_read_requests` vs `Innodb_buffer_pool_reads` | **171,782** lógicas vs **1,105** físicas | **99.36% de tasa de aciertos (Hit Ratio)** en memoria caché InnoDB. |
| `Handler_read_key` / `Handler_read_next` | **200** / **245** (sesión de análisis) | Predominio claro de recorridos indexados sobre lecturas secuenciales completas. |
| `estudiante` (`table_io_waits_summary_by_table`) | 2,970 ops (2,058 lecturas, 912 escrituras) — **99.809 ms** | Alta eficiencia en la tabla más grande (`idx_estudiante_carrera_activo`: 1,824 accesos en 0.168 ms). |
| `obligacion_pago` (`table_io_waits_summary_by_table`) | 1,246 ops (814 lecturas, 432 escrituras) — **18.743 ms** | Latencia total sub-20 ms sobre las 432 obligaciones contables. |
| `proyecto` (`table_io_waits_summary_by_table`) | 807 ops (594 lecturas, 213 escrituras) — **27.712 ms** | Acceso indexado vía `uq_proyecto_codigo` (0.693 ms) e `idx_proyecto_fecha_limite` (0.022 ms). |
| `movimiento_contable` y `pago_proyecto` | 790 ops (**26.030 ms**) y 634 ops (**12.580 ms**) | `fk_movimiento_proyecto` (0.074 ms) y `fk_pago_obligacion` (0.031 ms). |

---

### Escalabilidad y Buenas Prácticas

Además de las optimizaciones implementadas y verificadas hoy (13 índices B-Tree, pool de 10 conexiones y paginación SQL de 25 registros), se diseñó una hoja de ruta arquitectónica de escalabilidad para escenarios de crecimiento multi-gestión (10,000+ estudiantes o múltiples sedes universitarias) y se ejecutó un benchmark concurrente real sobre la base de datos actual.

**Tabla 34.** *Propuestas Arquitectónicas de Escalabilidad para la Universidad NUR*

| Estrategia de Escalabilidad | Diseño Propuesto sobre `control_proyectos_academicos` | Ventajas Operativas | Requisitos y Aplicabilidad en NUR |
| :--- | :--- | :--- | :--- |
| **Particionamiento (`PARTITION BY RANGE`)** | Particionar por año/mes (`YEAR(fecha) * 100 + MONTH(fecha)`) las tablas históricas de crecimiento continuo: `auditoria_proyecto`, `log_acceso_consulta` y `movimiento_contable`. | Habilita *partition pruning* en consultas por gestión, acelera respaldos selectivos y permite archivar o depurar gestiones cerradas (`DROP PARTITION`) sin bloquear tablas activas. | Incluir la columna temporal en la clave primaria compuesta exigida por MySQL para tablas particionadas; aplicable inmediatamente al superar 3–5 gestiones acumuladas. |
| **Replicación Primario–Réplica (Read Replicas)** | Configurar un nodo Primario InnoDB (binlog en modo `ROW` + GTID) dedicado a escrituras ACID (`Proyectos`, `Pagos`, `Evaluaciones`) y una o más Réplicas de solo lectura para las 6 vistas, gráficos Swing y auditorías. | Aísla la carga analítica pesada de las operaciones transaccionales de caja y coordinación, proporcionando alta disponibilidad y respaldos desde la réplica sin impacto en el primario. | Enrutar consultas `SELECT` de `JdbcReporteRepository` hacia un segundo `ConnectionProvider` de lectura; altamente recomendable para periodos pico de defensas y cierre de semestre. |
| **Sharding Horizontal (Particionamiento Distribuido)** | Fragmentar horizontalmente por `id_facultad` o por sede regional universitaria (Santa Cruz, sedes futuras), manteniendo catálogos replicados globalmente y enrutando cada facultad a su shard dedicado. | Escalabilidad casi lineal en almacenamiento y escrituras simultáneas cuando una sola instancia supera decenas de miles de usuarios concurrentes. | Requiere capa de enrutamiento (ej. ProxySQL o MySQL Router) y agregador externo para reportes globales multi-facultad; recomendado solo en expansión multi-campus de gran escala. |

#### Benchmarking Real de Rendimiento y Concurrencia (`BenchmarkRendimiento`)

Para validar empíricamente el comportamiento del sistema con **1,040 usuarios**, **208 proyectos** y el pool `SimpleConnectionPool` de **10 conexiones**, se ejecutó la clase `edu.nur.proyectos.BenchmarkRendimiento` directamente contra MySQL 8.4.13. La Tabla 35 presenta las métricas exactas obtenidas.

**Tabla 35.** *Resultados Reales de Benchmarking y Concurrencia en MySQL 8.4.13 (1,040 Usuarios)*

| Escenario de Prueba (`BenchmarkRendimiento`) | Carga Ejecutada | Mínimo (ms) | Promedio (ms) | Percentil 95 (ms) | Máximo (ms) | Resultado / Hallazgo Verificado |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **1. Búsqueda paginada de estudiantes** (`LIMIT 25 OFFSET 0`, filtro `'M'`) | 20 iteraciones | 3.66 | **7.22** | 9.84 | 15.91 | 505 coincidencias indexadas sobre 912 estudiantes en menos de 8 ms promedio. |
| **2. Vistas contables** (`vw_estado_cuenta_proyectos` + `vw_resumen_contable_modalidad`) | 15 iteraciones | 9.27 | **11.68** | 18.79 | 18.79 | 100 filas de estado de cuenta y 8 filas por modalidad/gestión sin producto cartesiano. |
| **3. Analítica agregada** (Histograma + Proyectos por Estado + Top Tutores) | 15 iteraciones | 8.02 | **13.10** | 21.09 | 21.09 | Alimenta los 4 gráficos Swing (5 rangos, 7 estados, 10 top tutores) en 13.10 ms promedio. |
| **4. Prueba de concurrencia paralela** (`10 hilos × 5 consultas = 50 consultas`) | 50 consultas simultáneas | — | **129.77 ms total** | — | — | **Throughput: 385.29 consultas/seg**, **50/50 completadas**, **0 errores**, **10/10 conexiones disponibles** tras la carga. |

---

## Conclusiones

El desarrollo del **Sistema de Control de Proyectos Académicos con Módulo Contable de Titulación, Auditoría y Seguridad Integral en MySQL** demostró que el rigor metodológico en bases de datos relacionales es la base determinante para construir sistemas universitarios confiables, seguros y escalables.

En primer lugar, la normalización formal desde `0FN` hasta **BCNF** sobre **21 tablas** eliminó las anomalías estructurales propias del manejo en planillas aisladas, integrando en un mismo modelo relaciones jerárquicas, autorreferenciales (`WITH RECURSIVE`), `N:M`, una relación ternaria (`proyecto_docente_rol`), el flujo financiero de titulación y el módulo de seguridad. Al mismo tiempo, el análisis técnico permitió justificar y blindar transaccionalmente dos decisiones puntuales de desnormalización controlada (`proyecto.nota_final` y los saldos de `obligacion_pago`), equilibrando pureza teórica con rendimiento práctico.

En segundo lugar, la integración del **módulo contable ACID** (aranceles por modalidad de Bs. 2,500 a Bs. 3,800, cobros parciales/totales con recibo único, libro diario con Bs. 612,650.00 recaudados y Bs. 31,500.00 en estipendios, y bloqueo automático de defensas con deuda) probó que las reglas críticas de negocio deben garantizarse conjuntamente en el motor SQL (`CHECK`, `UNIQUE`, `FOR UPDATE`, triggers y procedimientos almacenados) y en los servicios de dominio en Java.

En tercer lugar, la incorporación de **4 roles DCL**, contraseñas saladas con `SHA-256`, cifrado simétrico `AES` de cédulas de identidad, bitácora dual (`auditoria_proyecto` + `log_acceso_consulta`) y respaldo automatizado (`scripts/backup_mysql.ps1` en 864 ms) elevó la solución a estándares reales de auditoría y continuidad operativa.

Finalmente, la validación empírica sobre **1,040 usuarios reales** —reflejada en el **99.36% de aciertos en el InnoDB Buffer Pool**, tiempos medios de **7.22 a 13.10 ms**, un rendimiento concurrente de **385.29 consultas/seg con cero errores**, **4 gráficos estadísticos en vivo** y **32/32 pruebas automatizadas aprobadas**— confirma que una arquitectura clara de segundo semestre en Java 17 + Swing + MySQL 8.4 puede satisfacer con solvencia las exigencias reales de la gestión académica universitaria.

---

## Bibliografía

Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley Professional.

Date, C. J. (2012). *SQL and relational theory: How to write accurate SQL code* (2.ª ed.). O'Reilly Media.

Elmasri, R., & Navathe, S. B. (2016). *Fundamentals of database systems* (7.ª ed.). Pearson Education.

Martin, R. C. (2017). *Clean architecture: A craftsman's guide to software structure and design*. Prentice Hall.

Oracle Corporation. (2024). *MySQL 8.4 reference manual: Including MySQL NDB Cluster 8.4*. Oracle Corporation. https://dev.mysql.com/doc/refman/8.4/en/

Oracle Corporation. (2024). *MySQL Connector/J 8.4 developer guide*. Oracle Corporation. https://dev.mysql.com/doc/connector-j/en/

Silberschatz, A., Korth, H. F., & Sudarshan, S. (2020). *Database system concepts* (7.ª ed.). McGraw-Hill Education.

Universidad NUR. (2026). *Guía metodológica y reglamento de modalidades de graduación — Facultad de Ingeniería y Tecnología*. Universidad NUR.

---

## Anexo: Manual de Usuario

### 1. Requisitos Previos y Puesta en Marcha

Para ejecutar el sistema en un equipo con Windows se requiere:

1. **Java 17 LTS** instalado y disponible en el `PATH` (`java -version` y `javac -version`).
2. **Docker Desktop** con el contenedor `mysql_container` ejecutando **MySQL 8.4 LTS** en `localhost:3306`.
3. **Archivo `resources/db.properties`** configurado con las credenciales de acceso a `control_proyectos_academicos` (tomando como plantilla `resources/db.properties.example`).
4. **Carga de los 6 scripts SQL** en orden desde PowerShell en la raíz del proyecto (`01_schema_ddl.sql`, `02_seed_dml.sql`, `03_consultas_reportes.sql`, `04_transacciones_seguridad.sql`, `06_seed_1000_usuarios.sql` y `05_analisis_rendimiento.sql`).
5. **Compilación y arranque**: ejecute `.\run.ps1` desde PowerShell o seleccione la configuración **`App (Escritorio Swing)`** dentro de IntelliJ IDEA.

### 2. Inicio de Sesión Seguro (`LoginDialog`)

Al iniciar la aplicación se despliega la ventana modal **Iniciar Sesión — Universidad NUR**. Ingrese su usuario y contraseña (verificados mediante `SHA-256` salado en `usuario_sistema`) y presione **Ingresar**. Todo intento exitoso o fallido queda registrado automáticamente en `log_acceso_consulta`.

**Tabla 36.** *Credenciales de Demostración Configuradas en `sql/02_seed_dml.sql`*

| Usuario | Contraseña Demo | Rol en la Aplicación | Nombre del Titular | CI Protegido con AES |
| :--- | :--- | :--- | :--- | :--- |
| `coordinador` | `Nur2026!` | `COORDINADOR` | M.Sc. Carlos Alberto Rojas | `4500101-SC` |
| `contabilidad` | `Cont2026!` | `CONTABILIDAD` | Lic. Patricia Elena Velasco | `4500202-SC` |
| `docente` | `Doc2026!` | `DOCENTE` | Ph.D. María Fernanda Torrez | `4521890-SC` |
| `estudiante` | `Est2026!` | `ESTUDIANTE` | Romina Alejandra Mendoza | `9821450-SC` |

Una vez autenticado, la barra inferior de `MainFrame` muestra en tiempo real la versión de MySQL 8.4, el esquema activo, el total de usuarios (`1,040 usuarios activos`) y la sesión iniciada (`Sesión: coordinador [COORDINADOR]`).

### 3. Uso de las 5 Pestañas de la Aplicación (Orden Exacto de Navegación)

1. **Pestaña 1 — Reportes (Tablas y Gráficos Estadísticos)**:
   - En la subpestaña **Tablas de Reportes (6)**, elija en el selector cualquiera de los 6 reportes académicos o contables y haga clic en **Generar Reporte** (registra automáticamente el tiempo de ejecución en `log_acceso_consulta`).
   - Utilice **Ver Formato Texto** para inspección imprimible, **Diagnóstico BD** para verificar versión y conexión, y **Logs de Acceso y Consultas** para auditar los últimos 100 eventos de seguridad y consultas.
   - Cambie a la subpestaña **Gráficos Estadísticos (4: Torta, Barras, Histograma)** o presione **Ver Gráficos** para visualizar en vivo los 4 paneles (`Barras de Contabilidad`, `Torta de Estados`, `Histograma de Calificaciones` y `Carga Docente`) y presione **Actualizar Gráficos** para refrescar desde MySQL.
2. **Pestaña 2 — Proyectos**:
   - Filtre proyectos por texto (código, título o gestión) o por estado, navegando en páginas de 25 registros con **Anterior** y **Siguiente**.
   - Presione **Nuevo Proyecto** para registrar un proyecto completo con 1 o 2 estudiantes, docente tutor, fase inicial `PERFIL` y obligaciones contables automáticas según la modalidad elegida.
   - Seleccione una fila para usar **Editar Proyecto** (disponible en proyectos no terminales), **Ver Participantes (POO)** o **Cambiar Estado** (si elige `DEFENSA_PROGRAMADA` y existe deuda obligatoria pendiente, el sistema bloqueará la operación informando el saldo exacto).
3. **Pestaña 3 — Contabilidad y Titulación**:
   - Consulte en la parte superior las 4 tarjetas KPI en vivo (*Total Recaudado*, *Saldo por Cobrar*, *Egresos a Jurados* y *Balance Neto*).
   - Filtre las cuentas por cobrar por código/estudiante o por estado (`PENDIENTE`, `PARCIAL`, `PAGADO`, `EXONERADO`, `ANULADO`) con paginación de 25 filas.
   - Seleccione una obligación con saldo mayor a cero y pulse **Registrar Pago** para abonar total o parcialmente (el sistema genera un recibo único, actualiza el saldo y crea el asiento `INGRESO` en el libro diario).
   - Use **Registrar Estipendio Jurado** para contabilizar un egreso de honorarios a un docente externo y **Ver Libro Diario** para inspeccionar los asientos ordenados cronológicamente.
4. **Pestaña 4 — Participantes**:
   - Alterne en el selector *Vista* entre **Todos (Polimorfismo Persona)**, **Solo Estudiantes** y **Solo Docentes**, buscando rápidamente entre los 1,040 usuarios mediante los índices B-Tree.
   - Utilice **Nuevo Estudiante**, **Nuevo Docente**, **Editar** y **Desactivar** (borrado lógico `activo = 0`) con trazabilidad directa en `log_acceso_consulta`.
5. **Pestaña 5 — Entregas y Evaluaciones**:
   - Seleccione un proyecto para listar sus entregas programadas por fase (1 a 6), documentos adjuntos versionados y evaluaciones emitidas.
   - Registre nuevas entregas, agregue nuevas versiones de documentos (PDF/DOCX) o ingrese calificaciones de docentes/jurados; al completar el 100% de ponderación en la fase `DEFENSA`, el sistema recalcula automáticamente `nota_final` y actualiza el estado del proyecto a `APROBADO` o `REPROBADO`.

### 4. Ejecución de Respaldo Automatizado y Pruebas

- **Generar respaldo lógico con rotación (últimos 7 archivos) y registro en bitácora**:

```powershell
.\scripts\backup_mysql.ps1 -DbPassword "TU_CONTRASENA_MYSQL"
```

- **Restaurar un respaldo existente**:

```powershell
.\scripts\restaurar_backup.ps1 -ArchivoSql "backups\backup_nur_20261129_120457.sql" -DbPassword "TU_CONTRASENA_MYSQL"
```

- **Ejecutar las 32 pruebas automatizadas y el benchmark de rendimiento**:

```powershell
.\build.ps1
java -cp "out\test;out\main;resources;lib\*" edu.nur.proyectos.TestRunner
java -cp "out\test;out\main;resources;lib\*" edu.nur.proyectos.BenchmarkRendimiento
```

### 5. Solución de Problemas Frecuentes

**Tabla 37.** *Guía Rápida de Solución de Problemas*

| Síntoma Detectado | Causa Probable | Acción Correctiva |
| :--- | :--- | :--- |
| Error *"No se pudo iniciar la aplicación"* o fallo de conexión JDBC | El contenedor Docker `mysql_container` está detenido o la contraseña en `resources/db.properties` no coincide. | Verifique con `docker ps` que `mysql_container` esté activo y confirme `db.url`, `db.user` y `db.password` en `resources/db.properties`. |
| Mensaje *"Credenciales inválidas"* al iniciar sesión | El usuario/contraseña no coincide con los registros cifrados en `usuario_sistema` o no se ejecutó `02_seed_dml.sql`. | Verifique mayúsculas/minúsculas (ej. `coordinador` / `Nur2026!`) y compruebe que la tabla `usuario_sistema` esté poblada. |
| Bloqueo al cambiar un proyecto a `DEFENSA_PROGRAMADA` | El proyecto tiene obligaciones obligatorias con `saldo_pendiente > 0.00` (regla `RN-10`). | Ingrese a la pestaña **Contabilidad y Titulación**, liquide las obligaciones pendientes del proyecto y reintente el cambio de estado. |
| Error de política de ejecución al correr `backup_mysql.ps1` | PowerShell restringe scripts locales en la sesión actual. | Ejecute `powershell -ExecutionPolicy Bypass -File .\scripts\backup_mysql.ps1 -DbPassword "TU_CONTRASENA_MYSQL"`. |
| Gráficos vacíos o sin histograma | Aún no se ha ejecutado `06_seed_1000_usuarios.sql` o falta refrescar la vista. | Ejecute `sql/06_seed_1000_usuarios.sql` y haga clic en **Actualizar Gráficos** en la pestaña **Reportes**. |
