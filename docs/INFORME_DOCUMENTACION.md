# Informe de Documentación Técnica y Académica
## Sistema de Control de Proyectos Académicos — Universidad NUR

---

## 1. Carátula Académica y Resumen Ejecutivo

| Campo | Detalle |
| :--- | :--- |
| **Institución** | Universidad NUR — Santa Cruz de la Sierra, Bolivia |
| **Facultad / Carrera** | Facultad de Ingeniería y Tecnología — Ingeniería de Sistemas |
| **Asignatura** | Base de Datos I |
| **Título del Proyecto** | Sistema de Control de Proyectos Académicos |
| **Gestión Académica** | 2026 |
| **Motor de Base de Datos** | MySQL 8.4.13 LTS (contenedor Docker `mysql_container`, motor InnoDB, `utf8mb4_unicode_ci`) |
| **Lenguaje y Plataforma** | Java 17 LTS (JDK 17) |
| **Interfaz Gráfica** | Java Swing (`JFrame`, `JPanel`, `JButton`, `JTable`, `JTabbedPane`, `JDialog`) |
| **Conectividad a Datos** | JDBC puro (`mysql-connector-j-8.4.0.jar`, `PreparedStatement`, `TransactionManager`) |
| **Entorno de Desarrollo (IDE)** | IntelliJ IDEA (configurado con `.iml` y Run Configurations listas para ejecutar) |
| **Verificación Automatizada** | 17 / 17 pruebas aprobadas (0 fallidas): 7 POO + 5 Servicios + 5 Integración MySQL |

### Resumen Ejecutivo

El **Sistema de Control de Proyectos Académicos** centraliza y audita el ciclo de vida completo de los proyectos de graduación e investigación de la **Universidad NUR** (Proyecto de Grado, Tesis de Grado, Trabajo Dirigido y Excelencia Académica). La solución integra un **modelo relacional normalizado en Tercera Forma Normal (3FN)** compuesto por **15 tablas**, **4 vistas analíticas**, **3 triggers automáticos de trazabilidad**, **2 procedimientos almacenados transaccionales (TCL)** y un esquema de **seguridad basada en roles (DCL)** ejecutado y verificado directamente sobre **MySQL 8.4.13**.

Sobre la base de datos se construyó una **aplicación de escritorio en Java 17 y Swing** con arquitectura limpia en capas (`model`, `repository`, `service`, `ui`, `config`, `exception`), aplicando los cuatro pilares de la Programación Orientada a Objetos (Encapsulamiento, Herencia, Abstracción y Polimorfismo) y los cinco principios **SOLID** (`SRP`, `OCP`, `LSP`, `ISP`, `DIP`), validada mediante una suite automatizada de **17 pruebas** que incluye pruebas de reversión transaccional (`ROLLBACK`) real contra MySQL.

---

## 2. Contexto del Proyecto

### 2.1 Mini Mundo

En la **Universidad NUR**, los estudiantes de los últimos semestres de carreras pertenecientes a distintas facultades (Facultad de Ingeniería y Tecnología, Facultad de Ciencias Económicas y Empresariales, y Facultad de Ciencias Humanas, Jurídicas y Sociales) deben desarrollar un proyecto académico de graduación bajo alguna modalidad reglamentada (*Proyecto de Grado*, *Tesis de Grado*, *Trabajo Dirigido* o *Excelencia Académica*).

Cada proyecto puede ser desarrollado de forma individual o en dupla (máximo 2 estudiantes), pertenece a una carrera y a una especialidad dentro de una **jerarquía temática de 3 niveles** (macroárea → subárea → especialidad específica), y cuenta con un equipo docente compuesto obligatoriamente por al menos un **Tutor Académico**, además de posibles **Co-Tutores**, **Revisores Técnicos** y un **Tribunal Evaluador** (*Presidente de Jurado*, *Primer Vocal* y *Segundo Vocal*).

Durante su ejecución, cada proyecto atraviesa hasta **6 fases de entrega** (*Perfil*, *Avance 1*, *Avance 2*, *Borrador Final*, *Documento Final* y *Defensa*), en las que los estudiantes suben **documentos versionados** y los docentes emiten **evaluaciones ponderadas** que determinan la nota final y el estado del proyecto. Todo evento crítico (creación de proyecto, cambios de estado o nota, y registro de evaluaciones) queda registrado automáticamente en una bitácora de auditoría para garantizar trazabilidad académica.

### 2.2 Descripción del Problema

Actualmente, el control de proyectos de graduación en entornos académicos suele gestionarse mediante planillas electrónicas dispersas, correos electrónicos y actas físicas aisladas, lo cual origina problemas recurrentes:

1. **Redundancia e inconsistencia de datos**: Repetición de nombres de estudiantes, docentes, carreras y notas en múltiples hojas de cálculo sin integridad referencial.
2. **Pérdida de trazabilidad**: Dificultad para reconstruir el historial de versiones entregadas, cambios de estado y evaluaciones emitidas por cada miembro del tribunal.
3. **Falta de control de plazos**: Ausencia de alertas automatizadas sobre entregas vencidas, retrasadas o pendientes de calificación.
4. **Cálculo manual propenso a errores**: Riesgo de inconsistencias al promediar notas ponderadas del tribunal o al verificar si la suma de ponderaciones supera el 100%.
5. **Control de acceso deficiente**: Inexistencia de privilegios diferenciados entre coordinadores académicos, docentes y estudiantes.

### 2.3 Justificación

La implementación de una base de datos relacional normalizada en **MySQL 8.4** articulada con una aplicación de escritorio robusta en **Java 17 + Swing + JDBC** resuelve estas deficiencias al garantizar:

- **Integridad de datos desde el motor**: Restricciones `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK` y `ENUM` impiden registrar estados, notas, fechas o ponderaciones inválidas.
- **Atomicidad transaccional (ACID)**: Tanto a nivel de procedimientos almacenados (`START TRANSACTION`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`) como en Java (`JdbcTransactionManager`), las operaciones compuestas se confirman o revierten como una unidad indivisible.
- **Trazabilidad automática**: Tres triggers `AFTER INSERT / AFTER UPDATE` auditan de forma transparente cada hito relevante en `auditoria_proyecto`.
- **Reportes gerenciales en tiempo real**: Cuatro vistas SQL optimizadas suministran indicadores de calificaciones, carga académica docente, puntualidad de entregas y bitácora cronológica.

### 2.4 Objetivos

#### Objetivo General
Diseñar, implementar y validar un **Sistema de Control de Proyectos Académicos** basado en una base de datos relacional normalizada en 3FN sobre MySQL 8.4 y una aplicación de escritorio en Java 17 con Swing y JDBC, que asegure la integridad, trazabilidad, seguridad y eficiencia en el seguimiento de proyectos de graduación de la Universidad NUR.

#### Objetivos Específicos
1. Modelar el dominio académico mediante un diagrama Entidad-Relación completo (15 entidades) aplicando el proceso formal de normalización `0FN → 1FN → 2FN → 3FN`.
2. Construir el esquema físico en MySQL 8.4 con integridad referencial, restricciones de dominio, índices secundarios y triggers automáticos de auditoría.
3. Desarrollar vistas y consultas SQL avanzadas que cubran funciones agregadas, condicionales, de fechas, de sistema, subconsultas y jerarquías recursivas (`WITH RECURSIVE`).
4. Garantizar la consistencia y seguridad de la información mediante transacciones ACID (TCL en SQL y JDBC) y control de acceso basado en roles (DCL: `CREATE ROLE`, `GRANT`, `REVOKE`).
5. Evaluar el desempeño real de las consultas mediante `EXPLAIN`, `EXPLAIN FORMAT=TREE`, `EXPLAIN FORMAT=JSON`, `SHOW INDEX`, `SHOW STATUS` y `PERFORMANCE_SCHEMA`.
6. Desarrollar una interfaz gráfica de escritorio en Java Swing estructurada bajo POO y principios SOLID, verificada mediante pruebas unitarias y de integración real contra MySQL.

### 2.5 Delimitación

- **Alcance Funcional**: Gestión de proyectos académicos, inscripción de estudiantes, asignación de docentes con roles académicos, control de entregas por fase, versionado de documentos, registro de evaluaciones con recálculo ponderado de nota final, trazabilidad automática y reportes analíticos. No incluye módulos financieros (pagos de matrícula) ni almacenamiento binario físico de archivos en nube (registra metadatos y rutas de almacenamiento).
- **Delimitación Tecnológica (Aplicación de Escritorio Java Swing vs. Web)**: Se eligió deliberadamente una **aplicación de escritorio en Java Swing** en lugar de una aplicación web por tres razones alineadas al alcance de *Base de Datos I*:
  1. Permite concentrar el esfuerzo técnico en el diseño relacional, SQL avanzado, transacciones JDBC directas y POO/SOLID sin la sobrecarga de frameworks web, servidores HTTP ni stacks frontend.
  2. Garantiza ejecución directa, determinística y 100% autocontenida desde **IntelliJ IDEA** con una única dependencia externa (`mysql-connector-j-8.4.0.jar`).
  3. Responde al flujo operativo típico de una oficina de Coordinación Académica institucional conectada directamente al servidor de base de datos.

### 2.6 Relevancia

- **Académica**: Integra de manera práctica todos los tópicos fundamentales de *Base de Datos I* (modelado conceptual, normalización, DDL/DML/TCL/DCL, vistas, subconsultas, recursividad, triggers y tuning de rendimiento) junto con ingeniería de software moderna (POO + SOLID).
- **Institucional**: Provee una base sólida y extensible para que la Universidad NUR controle la carga de tutores/tribunales, detecte entregas retrasadas y audite calificaciones con rigor documental.
- **Técnica**: Demuestra interoperabilidad real entre MySQL 8.4 LTS (Docker) y Java 17 mediante JDBC con gestión explícita de transacciones `ThreadLocal` y pruebas automatizadas verificables.

### 2.7 Herramientas Utilizadas

| Categoría | Herramienta / Tecnología | Versión / Propósito |
| :--- | :--- | :--- |
| **SGBD** | MySQL Server (Docker `mysql_container`) | `8.4.13` LTS — Motor `InnoDB`, charset `utf8mb4` |
| **Lenguaje** | Java (OpenJDK / Oracle JDK) | Java `17` LTS |
| **Interfaz Gráfica** | Java Swing (`javax.swing`) | Ventanas, pestañas, tablas y diálogos modales |
| **Driver JDBC** | MySQL Connector/J | `mysql-connector-j-8.4.0.jar` |
| **IDE** | IntelliJ IDEA | Proyecto configurado con `.iml` y Run Configurations |
| **Automatización local** | PowerShell (`build.ps1`, `run.ps1`) | Compilación y ejecución rápida desde consola Windows |
| **Documentación y Diagramas** | Markdown + Mermaid | Diagramas `erDiagram`, `classDiagram` y `flowchart` |

---

## 3. Diseño Conceptual y Diagrama Entidad-Relación (E-R)

### 3.1 Diagrama Entidad-Relación Completo (15 Tablas con Todas sus Columnas)

El siguiente diagrama representa las **15 tablas exactas** definidas en `sql/01_schema_ddl.sql`, con la totalidad de sus atributos, tipos de datos, claves (`PK`, `FK`, `UK`) y cardinalidades.

```mermaid
erDiagram
    facultad {
        INT id_facultad PK
        VARCHAR codigo UK
        VARCHAR nombre UK
        TINYINT activa
    }

    carrera {
        INT id_carrera PK
        INT id_facultad FK
        VARCHAR codigo UK
        VARCHAR nombre UK
        TINYINT duracion_semestres
    }

    modalidad_graduacion {
        INT id_modalidad PK
        VARCHAR codigo UK
        VARCHAR nombre UK
        VARCHAR descripcion
        DECIMAL nota_minima_aprobacion
    }

    area_tematica {
        INT id_area PK
        INT id_area_padre FK
        VARCHAR codigo UK
        VARCHAR nombre
        VARCHAR descripcion
        TINYINT nivel
    }

    rol_academico {
        INT id_rol PK
        VARCHAR codigo UK
        VARCHAR nombre UK
        TINYINT es_jurado
        DECIMAL peso_evaluacion
    }

    estudiante {
        INT id_estudiante PK
        VARCHAR ci UK
        VARCHAR codigo_registro UK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR email UK
        VARCHAR telefono
        INT id_carrera FK
        TINYINT semestre_actual
        TINYINT activo
        DATETIME fecha_registro
    }

    docente {
        INT id_docente PK
        VARCHAR ci UK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR email UK
        VARCHAR telefono
        VARCHAR grado_academico
        VARCHAR especialidad_principal
        TINYINT es_externo
        TINYINT activo
        DATETIME fecha_registro
    }

    docente_area {
        INT id_docente PK,FK
        INT id_area PK,FK
        TINYINT anios_experiencia
    }

    proyecto {
        INT id_proyecto PK
        VARCHAR codigo_proyecto UK
        VARCHAR titulo
        TEXT descripcion
        INT id_carrera FK
        INT id_modalidad FK
        INT id_area FK
        VARCHAR gestion
        DATE fecha_inicio
        DATE fecha_limite
        DATE fecha_defensa
        ENUM estado
        DECIMAL nota_final
        DATETIME creado_en
    }

    proyecto_estudiante {
        INT id_proyecto PK,FK
        INT id_estudiante PK,FK
        DATE fecha_inscripcion
        ENUM estado_participacion
    }

    proyecto_docente_rol {
        INT id_proyecto PK,FK
        INT id_docente PK,FK
        INT id_rol PK,FK
        DATE fecha_asignacion
        TINYINT activo
    }

    entrega {
        INT id_entrega PK
        INT id_proyecto FK
        TINYINT numero_fase UK
        ENUM tipo_entrega
        VARCHAR titulo_entrega
        DATE fecha_programada
        DATE fecha_entrega_real
        ENUM estado
        TEXT observaciones
    }

    documento {
        INT id_documento PK
        INT id_entrega FK
        VARCHAR nombre_archivo
        VARCHAR ruta_almacenamiento
        VARCHAR formato
        SMALLINT version UK
        INT tamano_kb
        DATETIME fecha_subida
    }

    evaluacion {
        INT id_evaluacion PK
        INT id_entrega FK
        INT id_docente FK
        DECIMAL nota_obtenida
        DECIMAL porcentaje_ponderacion
        TEXT comentarios
        DATETIME fecha_evaluacion
    }

    auditoria_proyecto {
        BIGINT id_auditoria PK
        INT id_proyecto FK
        VARCHAR tipo_evento
        VARCHAR detalle
        VARCHAR usuario_bd
        DATETIME fecha_evento
    }

    facultad ||--o{ carrera : "agrupa (1:N)"
    carrera ||--o{ estudiante : "matricula (1:N)"
    carrera ||--o{ proyecto : "pertenece (1:N)"
    modalidad_graduacion ||--o{ proyecto : "regula (1:N)"
    area_tematica ||--o{ area_tematica : "subdivide (recursiva 1:N)"
    area_tematica ||--o{ proyecto : "clasifica (1:N)"
    docente ||--o{ docente_area : "domina (1:N)"
    area_tematica ||--o{ docente_area : "requiere (1:N)"
    proyecto ||--o{ proyecto_estudiante : "participa (1:N)"
    estudiante ||--o{ proyecto_estudiante : "integra (1:N)"
    proyecto ||--o{ proyecto_docente_rol : "asigna (1:N)"
    docente ||--o{ proyecto_docente_rol : "desempena (1:N)"
    rol_academico ||--o{ proyecto_docente_rol : "define (1:N)"
    proyecto ||--o{ entrega : "programa (1:N)"
    entrega ||--o{ documento : "adjunta (1:N)"
    entrega ||--o{ evaluacion : "recibe (1:N)"
    docente ||--o{ evaluacion : "califica (1:N)"
    proyecto ||--o{ auditoria_proyecto : "audita (1:N)"
```

### 3.2 Reglas de Negocio y Estructuras Relacionales Clave

#### Estructuras Relacionales Especiales

| Tipo de Estructura | Tabla(s) / Ruta | Clave Primaria / Clave Foránea | Regla Formal y Propósito |
| :--- | :--- | :--- | :--- |
| **Jerarquía institucional (1:N en cascada)** | `facultad → carrera → estudiante / proyecto` | `carrera.id_facultad FK`, `estudiante.id_carrera FK`, `proyecto.id_carrera FK` | Una facultad agrupa varias carreras y cada carrera concentra a sus estudiantes y proyectos académicos sin duplicar nombres institucionales. |
| **Jerarquía recursiva (autorreferencia 1:N)** | `area_tematica → area_tematica` | `id_area PK`, `id_area_padre FK → area_tematica(id_area)` | Modela taxonomías de hasta 5 niveles (`CHECK nivel BETWEEN 1 AND 5`): Nivel 1 (`id_area_padre IS NULL`, macroárea), Nivel 2 (subárea) y Nivel 3 (especialidad). El seed carga 12 áreas en 3 niveles. |
| **Relación Muchos a Muchos (`N:M`)** | `proyecto_estudiante` | **PK compuesta**: `(id_proyecto, id_estudiante)` | Permite proyectos individuales o en dupla (1 a 2 estudiantes) y conserva el historial si un estudiante cambia o repite tema. |
| **Relación Ternaria (`N:M:P`)** | `proyecto_docente_rol` | **PK compuesta**: `(id_proyecto, id_docente, id_rol)` | Asocia proyectos, docentes y roles académicos (`TUTOR`, `CO_TUTOR`, `PRESIDENTE_JURADO`, `VOCAL_1`, `VOCAL_2`, `REVISOR`) con trazabilidad histórica. |
| **Relación Muchos a Muchos (`N:M`)** | `docente_area` | **PK compuesta**: `(id_docente, id_area)` | Vincula a cada docente con sus áreas temáticas de dominio registrando sus años de experiencia (`anios_experiencia`). |

#### Reglas Formales de Integridad y Negocio

| ID | Regla Formal / Condición | Capa de Validación | Mecanismo / Restricción Exacta | Efecto ante Incumplimiento |
| :-: | :--- | :--- | :--- | :--- |
| **RN-01** | `fecha_limite >= fecha_inicio` | Motor MySQL + Modelo Java | `chk_proyecto_fechas` / Constructor `Proyecto` | Rechaza el registro del proyecto (`SQLException` / `ReglaNegocioException`). |
| **RN-02** | Notas estrictamente en `[0.00, 100.00]` | Motor MySQL + Modelo Java | `chk_proyecto_nota_final`, `chk_evaluacion_nota`, `chk_modalidad_nota_minima` | Impide calificaciones negativas o superiores a 100. |
| **RN-03** | Ponderación individual en `(0.00, 100.00]` | Motor MySQL + Modelo Java | `chk_evaluacion_ponderacion` / Constructor `Evaluacion` | Bloquea evaluaciones con peso cero, negativo o > 100%. |
| **RN-04** | Suma de ponderaciones por entrega `<= 100.00%` | Procedimiento TCL | `sp_registrar_evaluacion_y_recalcular` (`SIGNAL '45000'`) | Revierte la transacción (`ROLLBACK`) para impedir sobreponderación del tribunal. |
| **RN-05** | Unicidad de fase por proyecto, versión por entrega y evaluador por entrega | Motor MySQL | `uq_entrega_proyecto_fase`, `uq_documento_entrega_version`, `uq_evaluacion_entrega_docente` | Evita fases duplicadas, sobrescritura de versiones y doble calificación del mismo jurado. |
| **RN-06** | Todo proyecto exige entre **1 y 2 estudiantes** | Servicio Java | `ProyectoService.registrarProyectoCompleto()` | Lanza `ReglaNegocioException` antes de abrir/confirmar la transacción. |
| **RN-07** | Todo proyecto exige al menos **1 docente con rol `TUTOR`** | Servicio Java + SP | `ProyectoService` / `sp_registrar_proyecto_completo` | Impide proyectos huérfanos sin dirección académica. |
| **RN-08** | Estados terminales (`APROBADO`, `REPROBADO`, `ANULADO`) son inmutables | Servicio Java | `EstadoProyecto.esTerminal()` en `ProyectoService.cambiarEstado()` | Protege actas cerradas bloqueando transiciones posteriores. |

---

## 4. Proceso Detallado de Normalización (`0FN → 1FN → 2FN → 3FN`)

Para demostrar formalmente que el diseño relacional elimina redundancias y anomalías, se parte de la planilla operativa típica previa a la sistematización y se aplican sucesivamente las reglas de la Primera, Segunda y Tercera Forma Normal.

### 4.1 Estado Inicial Sin Normalizar (`0FN`)

Antes del sistema, la Coordinación Académica administraba una hoja consolidada llamada `planilla_proyectos_0fn`, donde cada fila intentaba almacenar toda la información del proyecto incluyendo **grupos repetitivos multivaluados** separados por comas o saltos de línea:

| codigo_proyecto | titulo | facultad | carrera | modalidad | nota_min_mod | area_ruta | estudiantes_lista (ci; reg; nombre; sem) | docentes_roles (ci; nombre; grado; rol; peso) | entregas_y_docs (fase; tipo; f_prog; f_real; archivo_v; kb) | evaluaciones (docente; nota; pond) | nota_final | estado |
| :--- | :--- | :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- | :--- | :---: | :--- |
| PRY-2026-001 | Plataforma Integral... | Ing. y Tecnología | Ing. de Sistemas | Proyecto de Grado | 51.00 | Tec > Ing. SW > Arq. Web | 9821450-SC; Romina Mendoza; 9 \| 9654321-SC; Mateo Saucedo; 9 | 4521890-SC; Carlos Rojas; M.Sc.; TUTOR; 0 \| 4632911-SC; María Torrez; Ph.D.; PRES_JUR; 40 | F1:PERFIL:v1(1450KB), F3:AVANCE_2:v1(2800KB),v2(3100KB), F6:DEFENSA:v1(6200KB) | Torrez:90(40%), Guzmán:88(30%), Zeballos:87.67(30%) | 88.70 | APROBADO |
| PRY-2026-002 | Modelo de Aprendizaje... | Ing. y Tecnología | Ing. de Sistemas | Excelencia Académica | 85.00 | Tec > IA > ML Aplicado | 9745120-SC; Camila Justiniano; 9 | 4632911-SC; María Torrez; Ph.D.; TUTOR; 0 \| 4521890-SC; Carlos Rojas; M.Sc.; PRES_JUR; 40 | F1:PERFIL:v1(1320KB), F4:BORRADOR:v1(5400KB), F6:DEFENSA:v1(6090KB) | Rojas:95(40%), Guzmán:94(30%), Velasco:93.33(30%) | 94.20 | APROBADO |

#### Anomalías Detectadas en `0FN`

| Tipo de Anomalía | Regla Violada / Problema Formal | Ejemplo Concreto en `planilla_proyectos_0fn` | Impacto Operativo |
| :--- | :--- | :--- | :--- |
| **Anomalía de Inserción** | Dependencia forzada de existencia sobre un proyecto. | No es posible registrar una nueva facultad, carrera, estudiante o docente si aún no existe un proyecto asociado. | Impide mantener catálogos institucionales actualizados de forma independiente. |
| **Anomalía de Actualización** | Redundancia no controlada de atributos repetidos en múltiples filas. | Si *Carlos Rojas* cambia su correo/grado o *Excelencia Académica* cambia `nota_minima_aprobacion`, debe editarse en cada fila donde aparece. | Alto riesgo de datos contradictorios entre proyectos distintos. |
| **Anomalía de Eliminación** | Pérdida colateral de entidades maestras al borrar una fila. | Al eliminar el único proyecto de *Psicología* (`PRY-2026-007`), desaparecen *Nicolás Banegas*, *Claudia Suárez* y la propia carrera. | Destrucción irreversible de historial académico e institucional. |
| **Violación de Atomicidad** | Celdas multivaluadas y grupos repetitivos embebidos como texto. | `estudiantes_lista`, `docentes_roles`, `entregas_y_docs` y `evaluaciones` concatenan múltiples registros con `\|` y `;`. | Impide indexación, claves foráneas, filtros y cálculos SQL (`AVG`, `SUM`). |

---

### 4.2 Primera Forma Normal (`1FN`)

| Criterio Formal de `1FN` | Condición Exigida | Aplicación en el Esquema (`0FN → 1FN`) |
| :--- | :--- | :--- |
| **Atomicidad** | Cada celda almacena un único valor indivisible. | Se separan `nombres` y `apellidos`, datos de cada entrega (`numero_fase`, `tipo_entrega`, fechas) y metadatos de cada documento (`nombre_archivo`, `version`, `tamano_kb`). |
| **Sin grupos repetitivos** | Los conjuntos multivaluados se extraen a tablas separadas. | Se crean 7 relaciones independientes para proyectos, estudiantes, docentes/roles, especialidades, entregas, documentos y evaluaciones. |
| **Clave primaria definida** | Toda relación posee una PK única no nula. | Cada tabla recibe clave primaria simple (`AUTO_INCREMENT`) o compuesta. |

#### Relaciones Resultantes en `1FN`

| Relación `1FN` | Clave Primaria (PK) | Grupo Repetitivo Eliminado | Dependencias Aún Pendientes (para 2FN / 3FN) |
| :--- | :--- | :--- | :--- |
| `proyecto_1fn` | `id_proyecto` | Datos cabecera del proyecto | Transitivas hacia `carrera`, `facultad`, `modalidad` y `area`. |
| `proyecto_estudiante_1fn` | `(id_proyecto, id_estudiante)` | Lista `estudiantes_lista` | Parciales sobre `id_estudiante` (`ci`, `nombres`, `email`, `id_carrera`, etc.). |
| `proyecto_docente_rol_1fn` | `(id_proyecto, id_docente, id_rol)` | Lista `docentes_roles` | Parciales sobre `id_docente` y sobre `id_rol`. |
| `docente_area_1fn` | `(id_docente, id_area)` | Especialidades del docente | Parciales sobre `id_docente` y sobre `id_area`. |
| `entrega_1fn` | `id_entrega` | Lista `entregas_y_docs` (fases) | Cumple 2FN y 3FN (solo referencia `id_proyecto FK`). |
| `documento_1fn` | `id_documento` | Versiones de archivos por entrega | Cumple 2FN y 3FN (solo referencia `id_entrega FK`). |
| `evaluacion_1fn` | `id_evaluacion` | Lista `evaluaciones` | Transitiva `id_docente → nombre_docente`. |

---

### 4.3 Segunda Forma Normal (`2FN`)

**Regla formal de `2FN`**: Estar en `1FN` y garantizar que todo atributo no primo tenga **dependencia funcional completa** respecto de la **clave primaria completa** (sin dependencias parciales sobre subconjuntos propios de claves compuestas).

#### Análisis Formal de Dependencias Parciales vs. Completas (`1FN → 2FN`)

| Tabla `1FN` (PK Compuesta) | Dependencias Parciales Detectadas (Violan `2FN`) | Dependencia Funcional Completa (Se conserva en la tabla puente) | Descomposición Resultante en `2FN` |
| :--- | :--- | :--- | :--- |
| `proyecto_estudiante_1fn` — PK `(id_proyecto, id_estudiante)` | `id_estudiante → {ci, codigo_registro, nombres, apellidos, email, telefono, id_carrera, semestre_actual, activo, fecha_registro}` | `(id_proyecto, id_estudiante) → {fecha_inscripcion, estado_participacion}` | Se crea `estudiante(id_estudiante PK, ...)` y `proyecto_estudiante` conserva solo la PK compuesta + atributos de participación. |
| `proyecto_docente_rol_1fn` — PK `(id_proyecto, id_docente, id_rol)` | `id_docente → {ci, nombres, apellidos, email, telefono, grado_academico, especialidad_principal, es_externo, activo, fecha_registro}` y `id_rol → {codigo, nombre, es_jurado, peso_evaluacion}` | `(id_proyecto, id_docente, id_rol) → {fecha_asignacion, activo}` | Se crean `docente(id_docente PK, ...)` y `rol_academico(id_rol PK, ...)`; `proyecto_docente_rol` conserva solo la PK ternaria + `fecha_asignacion, activo`. |
| `docente_area_1fn` — PK `(id_docente, id_area)` | `id_docente → {datos de docente}` y `id_area → {codigo, nombre, descripcion, nivel, id_area_padre}` | `(id_docente, id_area) → {anios_experiencia}` | Los datos maestros viven en `docente` y `area_tematica`; `docente_area` conserva solo `(id_docente, id_area)` y `anios_experiencia`. |

---

### 4.4 Tercera Forma Normal (`3FN`)

**Regla formal de `3FN`**: Estar en `2FN` y eliminar toda **dependencia transitiva** entre atributos no primos (si `A → B` y `B → C`, entonces `C` debe residir en una tabla independiente cuya clave sea `B`).

#### Eliminación Formal de Dependencias Transitivas (`2FN → 3FN`)

| Entidad Origen | Cadena de Dependencia Transitiva (`A → B → C`) | Entidad(es) Extraída(s) en `3FN` | Clave Foránea Conservada | Beneficio Obtenido |
| :--- | :--- | :--- | :--- | :--- |
| `proyecto` y `estudiante` | `id_proyecto / id_estudiante → id_carrera → id_facultad → {codigo, nombre, activa}` y `id_carrera → {codigo, nombre, duracion_semestres}` | `facultad(id_facultad PK, ...)` y `carrera(id_carrera PK, id_facultad FK, ...)` | `id_carrera FK` en `proyecto` y `estudiante` | Cambios en nombres de facultad o carrera se actualizan en un único registro. |
| `proyecto` | `id_proyecto → id_modalidad → {codigo, nombre, descripcion, nota_minima_aprobacion}` | `modalidad_graduacion(id_modalidad PK, ...)` | `id_modalidad FK` en `proyecto` | Centraliza los reglamentos y notas mínimas de aprobación por modalidad. |
| `proyecto` | `id_proyecto → id_area → id_area_padre → {codigo, nombre, nivel}` | `area_tematica(id_area PK, id_area_padre FK, ...)` | `id_area FK` en `proyecto` | Representa jerarquías temáticas de múltiples niveles sin duplicar rutas textuales. |
| `evaluacion` y `documento` | `id_evaluacion → id_docente → {nombre_docente, grado}` y `id_documento → id_entrega → {datos entrega}` | Reutilizan `docente` y `entrega` | `id_docente FK` y `id_entrega FK` | Elimina cualquier repetición de datos de docentes o entregas en evaluaciones/archivos. |
| `proyecto` (historial) | Atributos históricos repetitivos de cambios de estado y nota sobre el mismo proyecto | `auditoria_proyecto(id_auditoria PK, id_proyecto FK, ...)` | `id_proyecto FK` en `auditoria_proyecto` | Mantiene `proyecto` con su estado vigente actual y preserva bitácora inmutable de eventos. |

#### Verificación Formal de Cumplimiento de 3FN para las 15 Tablas

| # | Tabla | Clave Primaria (PK) | 1FN (Atómico) | 2FN (Sin dep. parciales) | 3FN (Sin dep. transitivas) | Justificación de Cumplimiento 3FN |
| :-: | :--- | :--- | :-: | :-: | :-: | :--- |
| 1 | `facultad` | `id_facultad` | Sí | Sí | Sí | Todos los atributos dependen directamente de `id_facultad`. |
| 2 | `carrera` | `id_carrera` | Sí | Sí | Sí | Referencia a `facultad` solo mediante `id_facultad` FK; sin datos redundantes de facultad. |
| 3 | `modalidad_graduacion` | `id_modalidad` | Sí | Sí | Sí | Catálogo independiente; `nota_minima_aprobacion` depende exclusivamente de `id_modalidad`. |
| 4 | `area_tematica` | `id_area` | Sí | Sí | Sí | Jerarquía normalizada mediante autorreferencia `id_area_padre` FK. |
| 5 | `rol_academico` | `id_rol` | Sí | Sí | Sí | `es_jurado` y `peso_evaluacion` dependen directamente del rol, no del docente ni del proyecto. |
| 6 | `estudiante` | `id_estudiante` | Sí | Sí | Sí | Referencia `id_carrera` FK; no duplica nombre de carrera ni facultad. |
| 7 | `docente` | `id_docente` | Sí | Sí | Sí | Atributos personales y académicos dependen exclusivamente de `id_docente`. |
| 8 | `docente_area` | `(id_docente, id_area)` | Sí | Sí | Sí | `anios_experiencia` depende completamente de la pareja `(id_docente, id_area)`. |
| 9 | `proyecto` | `id_proyecto` | Sí | Sí | Sí | Referencia catálogos solo por FKs (`id_carrera`, `id_modalidad`, `id_area`). `nota_final` almacena la calificación oficial cerrada del acta del proyecto. |
| 10 | `proyecto_estudiante` | `(id_proyecto, id_estudiante)` | Sí | Sí | Sí | `fecha_inscripcion` y `estado_participacion` dependen completamente de la PK compuesta. |
| 11 | `proyecto_docente_rol` | `(id_proyecto, id_docente, id_rol)` | Sí | Sí | Sí | `fecha_asignacion` y `activo` dependen de la terna completa `(id_proyecto, id_docente, id_rol)`. |
| 12 | `entrega` | `id_entrega` | Sí | Sí | Sí | Atributos de hito/fase dependen solo de `id_entrega`; unicidad por `(id_proyecto, numero_fase)`. |
| 13 | `documento` | `id_documento` | Sí | Sí | Sí | Metadatos de archivo y versión dependen solo de `id_documento`; referencia a `id_entrega` FK. |
| 14 | `evaluacion` | `id_evaluacion` | Sí | Sí | Sí | Calificación y ponderación dependen de `id_evaluacion`; unicidad por `(id_entrega, id_docente)`. |
| 15 | `auditoria_proyecto` | `id_auditoria` | Sí | Sí | Sí | Registro inmutable de eventos vinculado por `id_proyecto` FK. |

---

## 5. Diseño Físico en MySQL 8.4 y Diccionario de Datos Completo

El esquema físico está definido en [01_schema_ddl.sql](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/sql/01_schema_ddl.sql), utilizando el motor transaccional **`InnoDB`** y la intercalación **`utf8mb4_unicode_ci`** sobre la base de datos `control_proyectos_academicos`.

### 5.1 Diccionario de Datos de las 15 Tablas

#### 1. `facultad` (3 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_facultad` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único de la facultad. |
| `codigo` | `VARCHAR(20)` | NO | `UK` (`uq_facultad_codigo`) | Código institucional corto (ej. `FING`, `FCEE`, `FCHJ`). |
| `nombre` | `VARCHAR(120)` | NO | `UK` (`uq_facultad_nombre`) | Nombre oficial de la facultad. |
| `activa` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activa IN (0, 1))` | Indicador booleano de vigencia (`1` activa, `0` inactiva). |

#### 2. `carrera` (6 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_carrera` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único de la carrera. |
| `id_facultad` | `INT` | NO | `FK → facultad(id_facultad)` (`RESTRICT`/`CASCADE`), `UK` compuesto | Facultad a la que pertenece la carrera. |
| `codigo` | `VARCHAR(20)` | NO | `UK` (`uq_carrera_codigo`) | Código corto de carrera (ej. `ING-SIS`, `DER`). |
| `nombre` | `VARCHAR(120)` | NO | `UK` compuesto (`uq_carrera_facultad_nombre`) | Nombre de la carrera dentro de su facultad. |
| `duracion_semestres` | `TINYINT` | NO | `CHECK (duracion_semestres BETWEEN 4 AND 12)` | Duración curricular en semestres (8 o 9 en NUR). |

#### 3. `modalidad_graduacion` (4 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_modalidad` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único de la modalidad. |
| `codigo` | `VARCHAR(30)` | NO | `UK` (`uq_modalidad_codigo`) | Código normalizado (ej. `PROYECTO_DE_GRADO`). |
| `nombre` | `VARCHAR(80)` | NO | `UK` (`uq_modalidad_nombre`) | Denominación reglamentaria de la modalidad. |
| `descripcion` | `VARCHAR(255)` | NO | — | Descripción del alcance académico de la modalidad. |
| `nota_minima_aprobacion` | `DECIMAL(5,2)` | NO | `DEFAULT 51.00`, `CHECK (BETWEEN 0 AND 100)` | Nota mínima para aprobar (`51.00` estándar, `85.00` Excelencia). |

#### 4. `area_tematica` (12 registros iniciales en 3 niveles)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_area` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del área temática. |
| `id_area_padre` | `INT` | SÍ | `FK → area_tematica(id_area)` (`RESTRICT`/`CASCADE`) | Referencia recursiva al área padre (`NULL` si es raíz). |
| `codigo` | `VARCHAR(25)` | NO | `UK` (`uq_area_codigo`) | Código jerárquico (ej. `AREA-TEC-SW-WEB`). |
| `nombre` | `VARCHAR(120)` | NO | — | Nombre del área, subárea o especialidad. |
| `descripcion` | `VARCHAR(255)` | SÍ | — | Descripción temática opcional. |
| `nivel` | `TINYINT` | NO | `CHECK (nivel BETWEEN 1 AND 5)` | Profundidad en el árbol jerárquico (1=Macroárea, 2=Subárea, 3=Especialidad). |

#### 5. `rol_academico` (6 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_rol` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del rol académico. |
| `codigo` | `VARCHAR(30)` | NO | `UK` (`uq_rol_codigo`) | Código (`TUTOR`, `CO_TUTOR`, `PRESIDENTE_JURADO`, `VOCAL_1`, `VOCAL_2`, `REVISOR`). |
| `nombre` | `VARCHAR(60)` | NO | `UK` (`uq_rol_nombre`) | Nombre legible del rol. |
| `es_jurado` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (es_jurado IN (0, 1))` | Indica si el rol integra el tribunal evaluador (`1`) o no (`0`). |
| `peso_evaluacion` | `DECIMAL(5,2)` | NO | `DEFAULT 0.00`, `CHECK (BETWEEN 0 AND 100)` | Ponderación porcentual sugerida (40% Presidente, 30% cada Vocal). |

#### 6. `estudiante` (12 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_estudiante` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del estudiante. |
| `ci` | `VARCHAR(20)` | NO | `UK` (`uq_estudiante_ci`) | Cédula de identidad boliviana (ej. `9821450-SC`). |
| `codigo_registro` | `VARCHAR(25)` | NO | `UK` (`uq_estudiante_codigo_registro`) | Registro universitario NUR (ej. `NUR-2022-0101`). |
| `nombres` | `VARCHAR(80)` | NO | — | Nombres del estudiante. |
| `apellidos` | `VARCHAR(80)` | NO | — | Apellidos del estudiante. |
| `email` | `VARCHAR(120)` | NO | `UK` (`uq_estudiante_email`) | Correo electrónico institucional único. |
| `telefono` | `VARCHAR(25)` | SÍ | — | Teléfono celular de contacto. |
| `id_carrera` | `INT` | NO | `FK → carrera(id_carrera)` (`RESTRICT`/`CASCADE`) | Carrera en la que está matriculado. |
| `semestre_actual` | `TINYINT` | NO | `CHECK (semestre_actual BETWEEN 1 AND 14)` | Semestre que cursa actualmente. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activo IN (0, 1))` | Estado de habilitación académica. |
| `fecha_registro` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de alta en el sistema. |

#### 7. `docente` (8 registros iniciales: 6 planta + 2 externos)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_docente` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del docente. |
| `ci` | `VARCHAR(20)` | NO | `UK` (`uq_docente_ci`) | Cédula de identidad única. |
| `nombres` | `VARCHAR(80)` | NO | — | Nombres del docente. |
| `apellidos` | `VARCHAR(80)` | NO | — | Apellidos del docente. |
| `email` | `VARCHAR(120)` | NO | `UK` (`uq_docente_email`) | Correo electrónico institucional o externo único. |
| `telefono` | `VARCHAR(25)` | SÍ | — | Teléfono de contacto. |
| `grado_academico` | `VARCHAR(60)` | NO | — | Título de posgrado (Ph.D., M.Sc., MBA, Mgr.). |
| `especialidad_principal` | `VARCHAR(120)` | NO | — | Línea principal de dominio profesional. |
| `es_externo` | `TINYINT(1)` | NO | `DEFAULT 0`, `CHECK (es_externo IN (0, 1))` | `0` = Docente de planta NUR; `1` = Evaluador/consultor externo. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activo IN (0, 1))` | Estado de disponibilidad académica. |
| `fecha_registro` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de registro en el sistema. |

#### 8. `docente_area` (19 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_docente` | `INT` | NO | `PK`, `FK → docente(id_docente)` (`CASCADE`/`CASCADE`) | Docente especialista. |
| `id_area` | `INT` | NO | `PK`, `FK → area_tematica(id_area)` (`RESTRICT`/`CASCADE`) | Área temática que domina el docente. |
| `anios_experiencia` | `TINYINT` | NO | `DEFAULT 1`, `CHECK (anios_experiencia >= 0)` | Años de experiencia acreditados en el área. |

#### 9. `proyecto` (8 proyectos semilla persistidos)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del proyecto. |
| `codigo_proyecto` | `VARCHAR(30)` | NO | `UK` (`uq_proyecto_codigo`) | Código institucional único (ej. `PRY-2026-001`). |
| `titulo` | `VARCHAR(220)` | NO | — | Título oficial del proyecto académico. |
| `descripcion` | `TEXT` | NO | — | Resumen y alcance técnico/investigativo. |
| `id_carrera` | `INT` | NO | `FK → carrera(id_carrera)` (`RESTRICT`/`CASCADE`) | Carrera patrocinadora del proyecto. |
| `id_modalidad` | `INT` | NO | `FK → modalidad_graduacion(id_modalidad)` (`RESTRICT`/`CASCADE`) | Modalidad de graduación aplicable. |
| `id_area` | `INT` | NO | `FK → area_tematica(id_area)` (`RESTRICT`/`CASCADE`) | Área/especialidad temática del proyecto. |
| `gestion` | `VARCHAR(15)` | NO | `IDX` (`idx_proyecto_estado_gestion`) | Semestre/gestión académica (ej. `1-2026`, `2-2026`). |
| `fecha_inicio` | `DATE` | NO | — | Fecha oficial de inicio del proyecto. |
| `fecha_limite` | `DATE` | NO | `CHECK (fecha_limite >= fecha_inicio)`, `IDX` | Fecha límite planificada para conclusión. |
| `fecha_defensa` | `DATE` | SÍ | — | Fecha programada o ejecutada de defensa pública. |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PROPUESTO'`, `IDX` | Valores: `PROPUESTO`, `EN_DESARROLLO`, `EN_REVISION`, `DEFENSA_PROGRAMADA`, `APROBADO`, `REPROBADO`, `ANULADO`. |
| `nota_final` | `DECIMAL(5,2)` | SÍ | `CHECK (IS NULL OR BETWEEN 0 AND 100)` | Calificación final consolidada del proyecto. |
| `creado_en` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Marca de tiempo de creación del registro. |

#### 10. `proyecto_estudiante` (11 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK → proyecto(id_proyecto)` (`CASCADE`/`CASCADE`) | Proyecto académico asociado. |
| `id_estudiante` | `INT` | NO | `PK`, `FK → estudiante(id_estudiante)` (`RESTRICT`/`CASCADE`) | Estudiante participante. |
| `fecha_inscripcion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de inscripción oficial al proyecto. |
| `estado_participacion` | `ENUM('ACTIVO','RETIRADO','FINALIZADO')` | NO | `DEFAULT 'ACTIVO'` | Situación del estudiante dentro del equipo. |

#### 11. `proyecto_docente_rol` (23 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_proyecto` | `INT` | NO | `PK`, `FK → proyecto(id_proyecto)` (`CASCADE`/`CASCADE`) | Proyecto asignado. |
| `id_docente` | `INT` | NO | `PK`, `FK → docente(id_docente)` (`RESTRICT`/`CASCADE`) | Docente designado. |
| `id_rol` | `INT` | NO | `PK`, `FK → rol_academico(id_rol)` (`RESTRICT`/`CASCADE`) | Rol desempeñado por el docente en ese proyecto. |
| `fecha_asignacion` | `DATE` | NO | `DEFAULT (CURRENT_DATE)` | Fecha de nombramiento oficial. |
| `activo` | `TINYINT(1)` | NO | `DEFAULT 1`, `CHECK (activo IN (0, 1))` | Indica si la designación continúa vigente. |

#### 12. `entrega` (23 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_entrega` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del hito de entrega. |
| `id_proyecto` | `INT` | NO | `FK → proyecto(id_proyecto)` (`CASCADE`/`CASCADE`), `UK` compuesto | Proyecto al que pertenece la entrega. |
| `numero_fase` | `TINYINT` | NO | `CHECK (BETWEEN 1 AND 6)`, `UK` (`uq_entrega_proyecto_fase`) | Número secuencial de fase (1 a 6). |
| `tipo_entrega` | `ENUM(...)` | NO | — | `PERFIL`, `AVANCE_1`, `AVANCE_2`, `BORRADOR_FINAL`, `DOCUMENTO_FINAL`, `DEFENSA`. |
| `titulo_entrega` | `VARCHAR(160)` | NO | — | Denominación descriptiva del entregable. |
| `fecha_programada` | `DATE` | NO | `IDX` (`idx_entrega_fecha_estado`) | Fecha pactada en el cronograma. |
| `fecha_entrega_real` | `DATE` | SÍ | — | Fecha efectiva en que se presentó (`NULL` si sigue pendiente). |
| `estado` | `ENUM(...)` | NO | `DEFAULT 'PENDIENTE'`, `IDX` | `PENDIENTE`, `ENTREGADA`, `CON_OBSERVACIONES`, `APROBADA`, `RECHAZADA`. |
| `observaciones` | `TEXT` | SÍ | — | Retroalimentación o notas de seguimiento. |

#### 13. `documento` (22 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_documento` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único del documento adjunto. |
| `id_entrega` | `INT` | NO | `FK → entrega(id_entrega)` (`CASCADE`/`CASCADE`), `UK` compuesto | Entrega a la que pertenece el archivo. |
| `nombre_archivo` | `VARCHAR(180)` | NO | — | Nombre del archivo entregado (ej. `PRY001_Avance2_v2.pdf`). |
| `ruta_almacenamiento` | `VARCHAR(255)` | NO | — | Ruta lógica/repositorio del archivo. |
| `formato` | `VARCHAR(15)` | NO | `DEFAULT 'PDF'` | Extensión o formato documental (`PDF`, `DOCX`, `PPTX`, etc.). |
| `version` | `SMALLINT` | NO | `DEFAULT 1`, `CHECK (version >= 1)`, `UK` (`uq_documento_entrega_version`) | Número de versión incremental por entrega. |
| `tamano_kb` | `INT` | NO | `CHECK (tamano_kb > 0)` | Tamaño del archivo en kilobytes. |
| `fecha_subida` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de carga del archivo. |

#### 14. `evaluacion` (15 registros iniciales)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_evaluacion` | `INT` | NO | `PK`, `AUTO_INCREMENT` | Identificador único de la evaluación. |
| `id_entrega` | `INT` | NO | `FK → entrega(id_entrega)` (`CASCADE`/`CASCADE`), `UK` compuesto | Entrega evaluada. |
| `id_docente` | `INT` | NO | `FK → docente(id_docente)` (`RESTRICT`/`CASCADE`), `UK`, `IDX` | Docente que emite la calificación. |
| `nota_obtenida` | `DECIMAL(5,2)` | NO | `CHECK (nota_obtenida BETWEEN 0 AND 100)` | Nota numérica otorgada sobre 100 puntos. |
| `porcentaje_ponderacion` | `DECIMAL(5,2)` | NO | `CHECK (> 0 AND <= 100)` | Peso porcentual de la calificación dentro de la entrega. |
| `comentarios` | `TEXT` | SÍ | — | Dictamen u observaciones cualitativas del evaluador. |
| `fecha_evaluacion` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP` | Fecha y hora de emisión de la calificación. |

#### 15. `auditoria_proyecto` (27 registros generados automáticamente por triggers en el seed)
| Columna | Tipo MySQL | Nulo | Clave / Restricción | Descripción |
| :--- | :--- | :-: | :--- | :--- |
| `id_auditoria` | `BIGINT` | NO | `PK`, `AUTO_INCREMENT` | Identificador secuencial de alta capacidad para la bitácora. |
| `id_proyecto` | `INT` | NO | `FK → proyecto(id_proyecto)` (`CASCADE`/`CASCADE`), `IDX` | Proyecto afectado por el evento auditado. |
| `tipo_evento` | `VARCHAR(40)` | NO | — | Categoría (`PROYECTO_CREADO`, `CAMBIO_ESTADO_O_NOTA`, `EVALUACION_REGISTRADA`). |
| `detalle` | `VARCHAR(400)` | NO | — | Descripción estructurada del evento y transición de valores. |
| `usuario_bd` | `VARCHAR(100)` | NO | — | Cuenta efectiva de MySQL (`CURRENT_USER()`) que originó el cambio. |
| `fecha_evento` | `DATETIME` | NO | `DEFAULT CURRENT_TIMESTAMP`, `IDX` | Marca temporal exacta del suceso. |

### 5.2 Políticas de Integridad Referencial, Índices Secundarios y Triggers

#### Reglas de Integridad Referencial (`FOREIGN KEY`)

| Política | Alcance / Entidades Aplicadas | Regla Formal y Justificación |
| :--- | :--- | :--- |
| **`ON DELETE RESTRICT`** | Catálogos maestros (`facultad`, `carrera`, `modalidad_graduacion`, `area_tematica`, `rol_academico`) y actores (`estudiante`, `docente`) | Impide borrados accidentales que dejarían proyectos, evaluaciones o actas huérfanas. |
| **`ON DELETE CASCADE`** | Entidades dependientes por composición estricta (`proyecto → proyecto_estudiante, proyecto_docente_rol, entrega, auditoria_proyecto`; `entrega → documento, evaluacion`; `docente → docente_area`) | Si se elimina la entidad contenedora raíz, sus registros subordinados sin vida propia se limpian automáticamente. |
| **`ON UPDATE CASCADE`** | Todas las 18 claves foráneas del esquema | Propaga de forma atómica cualquier actualización excepcional de una clave primaria referenciada. |

#### Índices Secundarios Explícitos (5 Índices B-Tree)

| # | Nombre del Índice | Tabla | Columnas Indexadas | Consultas y Reportes Optimizados |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `idx_proyecto_estado_gestion` | `proyecto` | `(estado, gestion)` | Filtros por estado y gestión académica (usado por `vw_reporte_calificaciones`). |
| 2 | `idx_proyecto_fecha_limite` | `proyecto` | `(fecha_limite)` | Ordenamientos por vencimiento y alertas de plazos próximos. |
| 3 | `idx_entrega_fecha_estado` | `entrega` | `(fecha_programada, estado)` | Reportes de cronograma, retrasos y entregas vencidas. |
| 4 | `idx_evaluacion_docente` | `evaluacion` | `(id_docente)` | Búsqueda de calificaciones emitidas por cada miembro del tribunal. |
| 5 | `idx_auditoria_proyecto_fecha` | `auditoria_proyecto` | `(id_proyecto, fecha_evento)` | Consulta cronológica descendente en `vw_trazabilidad_proyectos`. |

#### Reglas Automáticas de Auditoría (3 Triggers)

| Trigger | Evento y Tabla | Condición de Disparo | Acción Automática en `auditoria_proyecto` |
| :--- | :--- | :--- | :--- |
| `trg_proyecto_after_insert` | `AFTER INSERT ON proyecto` | Creación de cualquier nuevo proyecto | Inserta `PROYECTO_CREADO` con código, gestión, estado inicial y `CURRENT_USER()`. |
| `trg_proyecto_after_update` | `AFTER UPDATE ON proyecto` | Cambio en `estado` o `nota_final` (comparación null-safe `<=>`) | Inserta `CAMBIO_ESTADO_O_NOTA` registrando la transición exacta `OLD → NEW`. |
| `trg_evaluacion_after_insert` | `AFTER INSERT ON evaluacion` | Registro de calificación de un jurado | Resuelve `id_proyecto` y `tipo_entrega` desde `entrega` e inserta `EVALUACION_REGISTRADA` con docente, nota y ponderación. |

---

## 6. Consultas SQL Avanzadas y Reportes Complejos (Evidencia Real MySQL 8.4.13)

Todas las consultas y vistas del archivo [03_consultas_reportes.sql](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/sql/03_consultas_reportes.sql) son 100% compatibles con `sql_mode = ONLY_FULL_GROUP_BY` y fueron ejecutadas contra MySQL **8.4.13**.

### 6.1 Las 4 Vistas Oficiales Consumidas por Java JDBC

1. **`vw_reporte_calificaciones`**: Consolida proyecto, carrera, modalidad, área temática, estudiantes concatenados (`GROUP_CONCAT`), cantidad/promedio/mínimo/máximo de evaluaciones, nota final y clasificación condicional (`resultado_academico`). Utiliza **dos subconsultas derivadas independientes** (`est` y `ev`) para evitar multiplicación cartesiana entre participantes y evaluaciones.

*Extracto real ejecutado en MySQL 8.4.13:*
```text
+-------------+-----------------+-------------------------------------------------------------------------------------+----------------------------+----------------------+--------------------------------------------+----------------------------------------------------------------+-----------------------+-----------------------+-------------+-------------+------------+--------------------+-------------------------+
| id_proyecto | codigo_proyecto | titulo                                                                              | carrera                    | modalidad            | area_tematica                              | estudiantes                                                    | cantidad_evaluaciones | promedio_evaluaciones | nota_minima | nota_maxima | nota_final | estado             | resultado_academico     |
+-------------+-----------------+-------------------------------------------------------------------------------------+----------------------------+----------------------+--------------------------------------------+----------------------------------------------------------------+-----------------------+-----------------------+-------------+-------------+------------+--------------------+-------------------------+
|           1 | PRY-2026-001    | Plataforma Integral de Control y Trazabilidad de Proyectos Académicos...            | Ingeniería de Sistemas     | Proyecto de Grado    | Arquitectura Web y Sistemas Empresariales  | Mendoza Roca, Romina Alejandra | Saucedo Vaca, Mateo Andrés    |                     3 |                 88.56 |       87.67 |       90.00 |      88.70 | APROBADO           | APROBADO                |
|           2 | PRY-2026-002    | Modelo de Aprendizaje Automático para la Detección Temprana de Deserción...         | Ingeniería de Sistemas     | Excelencia Académica | Aprendizaje Automático Aplicado            | Justiniano Ortiz, Camila Belén                                 |                     3 |                 94.11 |       93.33 |       95.00 |      94.20 | APROBADO           | APROBADO_CON_DISTINCION |
|           3 | PRY-2026-003    | Optimización de Inventarios Perecederos mediante Cadena de Suministro 4.0...        | Ingeniería Industrial      | Tesis de Grado       | Gestión de Cadena de Suministro 4.0        | Chávez Gutiérrez, Diego Fernando                               |                     3 |                 44.44 |       44.00 |       45.00 |      44.50 | REPROBADO          | REPROBADO               |
|           4 | PRY-2026-004    | Plan de Transformación Financiera Digital para PyMEs Gastronómicas...               | Ingeniería Comercial       | Trabajo Dirigido     | Finanzas Corporativas y Emprendimiento     | Añez Melgar, Valeria Sofía | Paredes Ribera, Lucas Gabriel     |                     2 |                 83.25 |       82.50 |       84.00 |       NULL | DEFENSA_PROGRAMADA | PENDIENTE_CALIFICACION  |
|           5 | PRY-2026-005    | Rediseño de Procesos Administrativos y Control de Indicadores KPI...                | Administración de Empresas | Proyecto de Grado    | Logística y Optimización de Procesos       | Peña Castedo, Sofía Lorena                                     |                     3 |                 74.50 |       71.00 |       78.50 |       NULL | EN_REVISION        | PENDIENTE_CALIFICACION  |
|           6 | PRY-2026-006    | Marco Jurídico Comparado para la Protección de Datos Personales en Cloud...         | Derecho                    | Tesis de Grado       | Protección de Datos Personales y Cumplim.  | Terceros Zambrana, Sebastián | Vargas Cuéllar, Luciana María   |                     1 |                 86.00 |       86.00 |       86.00 |       NULL | EN_DESARROLLO      | PENDIENTE_CALIFICACION  |
|           7 | PRY-2026-007    | Programa de Intervención Psicoeducativa para el Manejo del Estrés...                | Psicología                 | Proyecto de Grado    | Ciencias Sociales y Jurídicas              | Banegas Flores, Nicolás Eduardo                                |                     0 |                  0.00 |        NULL |        NULL |       NULL | PROPUESTO          | PENDIENTE_CALIFICACION  |
|           8 | PRY-2026-008    | Implementación de Sistema de Trazabilidad Térmica en Transporte Refrigerado...      | Ingeniería Industrial      | Trabajo Dirigido     | Logística y Optimización de Procesos       | Salvatierra Méndez, Jorge Luis                                 |                     0 |                  0.00 |        NULL |        NULL |       NULL | ANULADO            | ANULADO                 |
+-------------+-----------------+-------------------------------------------------------------------------------------+----------------------------+----------------------+--------------------------------------------+----------------------------------------------------------------+-----------------------+-----------------------+-------------+-------------+------------+--------------------+-------------------------+
```

2. **`vw_reporte_tutores_carga`**: Calcula proyectos como tutor/co-tutor, proyectos como miembro de jurado, total de asignaciones activas, promedio de notas de sus tutorados y clasifica el nivel de carga (`SIN_CARGA`, `CARGA_BAJA`, `CARGA_MEDIA`, `CARGA_ALTA`).

*Resultado real ejecutado en MySQL 8.4.13:*
```text
+------------+------------------------------------+---------------------------------------+----------------------+-----------------------+--------------------+--------------------------+-------------+
| id_docente | nombre_docente                     | grado_academico                       | proyectos_como_tutor | proyectos_como_jurado | total_asignaciones | promedio_notas_tutorados | nivel_carga |
+------------+------------------------------------+---------------------------------------+----------------------+-----------------------+--------------------+--------------------------+-------------+
|          1 | Rojas Santistevan, Carlos Alberto  | M.Sc. en Ingeniería de Software       |                    2 |                     3 |                  5 |                    88.70 | CARGA_ALTA  |
|          4 | Velasco Durán, Patricia Elena      | MBA en Finanzas Corporativas          |                    2 |                     2 |                  4 |                     NULL | CARGA_MEDIA |
|          3 | Zeballos Aguilera, Roberto Enrique | M.Sc. en Ingeniería Industrial        |                    2 |                     1 |                  4 |                    44.50 | CARGA_MEDIA |
|          5 | Ardaya Antelo, Héctor Mauricio     | Mgr. en Derecho Corporativo y Digital |                    1 |                     1 |                  2 |                     NULL | CARGA_BAJA  |
|          7 | Guzmán Parada, Fernando Javier     | M.Sc. en Ciencia de Datos             |                    0 |                     2 |                  2 |                     NULL | CARGA_BAJA  |
|          8 | Lozano Bowles, Silvia Raquel       | Mgr. en Gestión de Calidad ISO        |                    0 |                     2 |                  2 |                     NULL | CARGA_BAJA  |
|          2 | Torrez Barba, María Fernanda       | Ph.D. en Ciencias de la Computación   |                    1 |                     1 |                  2 |                    94.20 | CARGA_BAJA  |
|          6 | Suárez Landívar, Claudia Andrea    | M.Sc. en Psicología Organizacional    |                    1 |                     0 |                  1 |                     NULL | CARGA_BAJA  |
+------------+------------------------------------+---------------------------------------+----------------------+-----------------------+--------------------+--------------------------+-------------+
```

3. **`vw_reporte_fechas_entregas`**: Evalúa las 23 entregas programadas calculando `dias_diferencia` con `DATEDIFF()`, clasificando la puntualidad en `ANTICIPADA`, `A_TIEMPO`, `CON_RETRASO`, `VENCIDA` o `PENDIENTE_EN_PLAZO`, e incorporando el conteo de documentos versionados por entrega.

*Extracto real representativo (23 filas totales):*
```text
+------------+-----------------+-------------+-----------------+------------------+--------------------+-----------------+-------------------+---------------------------+---------------------+
| id_entrega | codigo_proyecto | numero_fase | tipo_entrega    | fecha_programada | fecha_entrega_real | dias_diferencia | estado_entrega    | clasificacion_puntualidad | cantidad_documentos |
+------------+-----------------+-------------+-----------------+------------------+--------------------+-----------------+-------------------+---------------------------+---------------------+
|          1 | PRY-2026-001    |           1 | PERFIL          | 2026-03-01       | 2026-02-26         |              -3 | APROBADA          | ANTICIPADA                |                   1 |
|          3 | PRY-2026-001    |           3 | AVANCE_2        | 2026-05-30       | 2026-06-02         |               3 | APROBADA          | CON_RETRASO               |                   2 |
|         15 | PRY-2026-004    |           6 | DEFENSA         | 2026-12-12       | NULL               |             -20 | PENDIENTE         | PENDIENTE_EN_PLAZO        |                   0 |
|         20 | PRY-2026-006    |           2 | AVANCE_1        | 2026-10-20       | NULL               |              33 | PENDIENTE         | VENCIDA                   |                   0 |
+------------+-----------------+-------------+-----------------+------------------+--------------------+-----------------+-------------------+---------------------------+---------------------+
```

4. **`vw_trazabilidad_proyectos`**: Expone los 27 eventos generados automáticamente por los 3 triggers en orden cronológico descendente (`PROYECTO_CREADO`, `EVALUACION_REGISTRADA`, `CAMBIO_ESTADO_O_NOTA`).

*Extracto real de los últimos 5 eventos de auditoría:*
```text
+--------------+-----------------+--------------------+-----------------------+------------------------------------------------------------------------------------------------------------+----------------+---------------------+
| id_auditoria | codigo_proyecto | estado_actual      | tipo_evento           | detalle                                                                                                    | usuario_bd     | fecha_evento        |
+--------------+-----------------+--------------------+-----------------------+------------------------------------------------------------------------------------------------------------+----------------+---------------------+
|           27 | PRY-2026-008    | ANULADO            | CAMBIO_ESTADO_O_NOTA  | Proyecto [PRY-2026-008]: Estado EN_DESARROLLO -> ANULADO | Nota final: SIN_NOTA -> SIN_NOTA                | root@localhost | 2026-11-22 19:00:32 |
|           26 | PRY-2026-003    | REPROBADO          | CAMBIO_ESTADO_O_NOTA  | Proyecto [PRY-2026-003]: Estado DEFENSA_PROGRAMADA -> REPROBADO | Nota final: SIN_NOTA -> 44.50            | root@localhost | 2026-11-22 19:00:32 |
|           25 | PRY-2026-002    | APROBADO           | CAMBIO_ESTADO_O_NOTA  | Proyecto [PRY-2026-002]: Estado DEFENSA_PROGRAMADA -> APROBADO | Nota final: SIN_NOTA -> 94.20             | root@localhost | 2026-11-22 19:00:32 |
|           24 | PRY-2026-001    | APROBADO           | CAMBIO_ESTADO_O_NOTA  | Proyecto [PRY-2026-001]: Estado DEFENSA_PROGRAMADA -> APROBADO | Nota final: SIN_NOTA -> 88.70             | root@localhost | 2026-11-22 19:00:32 |
|           23 | PRY-2026-006    | EN_DESARROLLO      | EVALUACION_REGISTRADA | Evaluación registrada por docente ID 5 en entrega PERFIL (ID 19): Nota 86.00 (Ponderación 100.00%)         | root@localhost | 2026-11-22 19:00:32 |
+--------------+-----------------+--------------------+-----------------------+------------------------------------------------------------------------------------------------------------+----------------+---------------------+
```

### 6.2 Cobertura de Categorías de Tópicos Clave SQL (con Evidencia Real)

#### A. Consulta Jerárquica Recursiva (`WITH RECURSIVE`)
Recorre las 12 áreas temáticas en 3 niveles construyendo la ruta completa (`ruta_jerarquica`) y contando proyectos asociados por nodo:

```text
+---------+------------------+-------+-------------------------------------------------------------------------------------------------------------------------+---------------------+
| id_area | codigo           | nivel | ruta_jerarquica                                                                                                         | proyectos_asociados |
+---------+------------------+-------+-------------------------------------------------------------------------------------------------------------------------+---------------------+
|       3 | AREA-SOC         |     1 | Ciencias Sociales y Jurídicas                                                                                           |                   1 |
|       8 | AREA-SOC-DER     |     2 | Ciencias Sociales y Jurídicas > Derecho Digital y Propiedad Intelectual                                                 |                   0 |
|      12 | AREA-SOC-DER-DAT |     3 | Ciencias Sociales y Jurídicas > Derecho Digital y Propiedad Intelectual > Protección de Datos Personales y Cumplimiento |                   1 |
|       2 | AREA-GES         |     1 | Gestión Empresarial y Productividad                                                                                     |                   0 |
|       7 | AREA-GES-FIN     |     2 | Gestión Empresarial y Productividad > Finanzas Corporativas y Emprendimiento                                            |                   1 |
|       6 | AREA-GES-OP      |     2 | Gestión Empresarial y Productividad > Logística y Optimización de Procesos                                              |                   2 |
|      11 | AREA-GES-OP-CAD  |     3 | Gestión Empresarial y Productividad > Logística y Optimización de Procesos > Gestión de Cadena de Suministro 4.0        |                   1 |
|       1 | AREA-TEC         |     1 | Tecnología e Innovación Digital                                                                                         |                   0 |
|       4 | AREA-TEC-SW      |     2 | Tecnología e Innovación Digital > Ingeniería de Software y Bases de Datos                                               |                   0 |
|       9 | AREA-TEC-SW-WEB  |     3 | Tecnología e Innovación Digital > Ingeniería de Software y Bases de Datos > Arquitectura Web y Sistemas Empresariales   |                   1 |
|       5 | AREA-TEC-IA      |     2 | Tecnología e Innovación Digital > Inteligencia Artificial y Ciencia de Datos                                            |                   0 |
|      10 | AREA-TEC-IA-ML   |     3 | Tecnología e Innovación Digital > Inteligencia Artificial y Ciencia de Datos > Aprendizaje Automático Aplicado          |                   1 |
+---------+------------------+-------+-------------------------------------------------------------------------------------------------------------------------+---------------------+
```

#### B. Funciones Agregadas y Agrupadas (`COUNT`, `AVG`, `MIN`, `MAX`, `SUM`, `GROUP BY`, `HAVING`, `GROUP_CONCAT`)
- **Estadísticas por facultad y carrera (`HAVING COUNT(p.id_proyecto) >= 1`)**: Ingeniería de Sistemas lidera con promedio `91.45` (`MIN=88.70`, `MAX=94.20`, 2 proyectos calificados); Ingeniería Industrial promedia `44.50` (1 proyecto calificado de 2); Administración, Ingeniería Comercial, Derecho y Psicología registran 1 proyecto en curso cada una.
- **Volumen documental por proyecto (`SUM(tamano_kb)`, `HAVING COUNT(doc.id_documento) >= 2`)**: `PRY-2026-001` acumula 6 documentos (`25360 KB` = `24.77 MB`, versión máx. 2), seguido por `PRY-2026-005` (`13590 KB` = `13.27 MB`, 4 docs) y `PRY-2026-002` (`12810 KB` = `12.51 MB`, 3 docs).

#### C. Funciones Condicionales (`CASE WHEN`, `IF`, `COALESCE`, `IFNULL`)
- Semáforo ejecutivo de gestión: combina `IFNULL()` para notas pendientes (`Sin calificar`), `COALESCE()` para fechas por programar, `IF()` para clasificar `situacion_ciclo` (`CERRADO` vs `ACTIVO`), y `CASE WHEN` para el `semaforo_gestion` (`VERDE - CONCLUIDO`, `AZUL - LISTO PARA DEFENSA`, `AMARILLO - EN CURSO`, `ROJO - OBSERVADO O ANULADO`).
- Perfil docente: usa `IF(d.es_externo = 1, 'EXTERNO', 'PLANTA_NUR')` (2 externos y 6 de planta) y `COALESCE(d.telefono, 'NO_REGISTRADO')`.

#### D. Funciones de Fechas (`CURDATE`, `NOW`, `DATEDIFF`, `TIMESTAMPDIFF`, `DATE_ADD`, `DATE_FORMAT`)
- Calcula formato `dd/mm/yyyy` (`DATE_FORMAT`), prórroga máxima de 30 días (`DATE_ADD`), duración planificada en días (`DATEDIFF`: entre 110 y 165 días) y meses (`TIMESTAMPDIFF`: entre 3 y 5 meses), además de días restantes respecto a `CURDATE()` (`PRY-2026-005`: +23 días; `PRY-2026-004`: +26 días; `PRY-2026-006` y `PRY-2026-007`: +28 días).

#### E. Funciones de Sistema (`VERSION`, `DATABASE`, `CURRENT_USER`, `USER`, `CONNECTION_ID`, `LAST_INSERT_ID`)
*Salida real capturada:*
```text
+---------------+------------------------------+-----------------------------+-------------------+--------------------+---------------------+
| version_mysql | base_datos_activa            | cuenta_efectiva_privilegios | usuario_conectado | id_conexion_sesion | timestamp_servidor  |
+---------------+------------------------------+-----------------------------+-------------------+--------------------+---------------------+
| 8.4.13        | control_proyectos_academicos | root@localhost              | root@localhost    |                 11 | 2026-11-22 19:00:33 |
+---------------+------------------------------+-----------------------------+-------------------+--------------------+---------------------+
```
Adicionalmente, `LAST_INSERT_ID()` se emplea en `sp_registrar_proyecto_completo` y en el bloque demostrativo de `SAVEPOINT` en `04_transacciones_seguridad.sql`.

#### F. Subconsultas (Escalares, Correlacionadas, `IN`, `EXISTS`, `NOT EXISTS`)
1. **Escalar**: Proyectos con `nota_final` superior al promedio general (`75.80`) → `PRY-2026-002` (`94.20`) y `PRY-2026-001` (`88.70`).
2. **Correlacionada**: Entregas que requirieron más de 1 versión documental → `PRY-2026-001` Fase 3 (`AVANCE_2`, 2 versiones), `PRY-2026-003` Fase 1 (`PERFIL`, 2 versiones) y `PRY-2026-005` Fase 2 (`AVANCE_1`, 2 versiones).
3. **Con `IN`**: Los 6 docentes que fungieron como jurado en proyectos de la Facultad de Ingeniería (`FING`).
4. **Con `NOT EXISTS`**: Detecta a la estudiante activa sin proyecto asignado: `NUR-2023-0140` — *Morales Serrate, Daniela Patricia* (Ingeniería de Sistemas, 8.º semestre).
5. **Con `EXISTS`**: Identifica los 6 proyectos (`PRY-2026-001` a `PRY-2026-006`) que ya registran al menos una evaluación.

---

## 7. Transacciones (ACID / TCL / JDBC) y Seguridad de Acceso (DCL)

Definido en [04_transacciones_seguridad.sql](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/sql/04_transacciones_seguridad.sql) y complementado en Java por [JdbcTransactionManager.java](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/src/main/java/edu/nur/proyectos/repository/jdbc/JdbcTransactionManager.java).

### 7.1 Procedimientos Almacenados Transaccionales (TCL)

| Procedimiento | Precondiciones Fail-Fast (`SIGNAL '45000'`) | Operaciones Atómicas (`START TRANSACTION ... COMMIT`) | Aislamiento y Manejo de Errores (`ROLLBACK`) |
| :--- | :--- | :--- | :--- |
| `sp_registrar_proyecto_completo` | Valida `p_fecha_limite >= p_fecha_inicio` y existencia del rol `TUTOR`. | Enlazadas por `LAST_INSERT_ID()`: (1) inserta en `proyecto`, (2) inscribe estudiante en `proyecto_estudiante`, (3) asigna tutor en `proyecto_docente_rol`, (4) programa Fase 1 (`PERFIL`) a 30 días (`DATE_ADD`). | `DECLARE EXIT HANDLER FOR SQLEXCEPTION` ejecuta `ROLLBACK`, limpia `OUT p_id_proyecto` y relanza con `RESIGNAL`. |
| `sp_registrar_evaluacion_y_recalcular` | Valida nota en `[0, 100]`, ponderación en `(0, 100]` y suma acumulada por entrega `<= 100.00%`. | (1) Bloquea la entrega/proyecto, (2) inserta en `evaluacion` (disparando trigger), (3) recalcula promedio ponderado y (4) si es `DEFENSA` al 100%, cierra `proyecto.nota_final`, `proyecto.estado` (`APROBADO`/`REPROBADO`) y `entrega.estado`. | Usa `SELECT ... FOR UPDATE` para evitar condiciones de carrera; revierte todo con `ROLLBACK` + `RESIGNAL` ante cualquier error. |

### 7.2 Demostración Real de `SAVEPOINT` y `ROLLBACK TO SAVEPOINT`

El script ejecuta una transacción de prueba que inserta `PRY-2026-DEMO-TX`, define `SAVEPOINT sp_proyecto_insertado`, inserta una entrega, define `SAVEPOINT sp_entrega_insertada` y luego ejecuta `ROLLBACK TO SAVEPOINT sp_proyecto_insertado`.

*Evidencia real verificada antes del `ROLLBACK` final (proyecto presente dentro de la transacción, entrega revertida):*
```text
+------------------+------------------+
| codigo_proyecto  | entregas_activas |
+------------------+------------------+
| PRY-2026-DEMO-TX |                0 |
+------------------+------------------+
```
Al concluir con `ROLLBACK;`, la base de datos mantiene intactos los 8 proyectos semilla.

### 7.3 Transacciones JDBC en Java (`JdbcTransactionManager`)

| Fase / Regla ACID | Regla Formal Implementada | Mecanismo JDBC / Java | Garantía en la Aplicación |
| :--- | :--- | :--- | :--- |
| **Inicio atómico** | Todas las operaciones de un caso de uso comparten una sola conexión y transacción. | `ThreadLocal<Connection>` + `conexion.setAutoCommit(false)` | `ProyectoRepository`, `EstudianteRepository`, `DocenteRepository`, `EntregaRepository` y `EvaluacionRepository` operan dentro del mismo ámbito transaccional. |
| **Confirmación (`COMMIT`)** | Solo se persisten los cambios si el 100% de los pasos culmina sin excepciones. | `conexion.commit()` al finalizar `Supplier<T>` / `Runnable` | `ProyectoService.registrarProyectoCompleto()` y `EvaluacionService.registrarEvaluacionYRecalcular()` nunca dejan registros a medias. |
| **Reversión (`ROLLBACK`)** | Cualquier fallo técnico o de negocio deshace todos los cambios previos. | `catch (SQLException \| RuntimeException \| Error)` → `conexion.rollback()` | Probado en vivo en `IntegracionMysqlTest` (inserta `PRY-2026-ROLLBACK-TEST`, fuerza error y comprueba que no persiste). |
| **Liberación segura** | Ninguna conexión queda bloqueada ni filtrada tras cerrar la transacción. | Bloque `finally`: restaura `setAutoCommit(true)`, limpia `ThreadLocal` y cierra `Connection` | Previene fugas de conexiones y contaminación entre hilos de Swing. |

### 7.4 Seguridad Basada en Roles (DCL)

Se implementó el **principio de mínimo privilegio** con 3 roles y 3 cuentas de aplicación, incluyendo la demostración idempotente de `REVOKE DELETE ON control_proyectos_academicos.documento FROM 'rol_estudiante'`.

| Rol MySQL | Usuario Asociado | Privilegios Efectivos (`GRANT`) | Restricciones / `REVOKE` |
| :--- | :--- | :--- | :--- |
| `rol_coordinador` | `usr_coordinador@%` | `SELECT, INSERT, UPDATE, DELETE, EXECUTE` sobre `control_proyectos_academicos.*` | Sin privilegios DDL/administrativos globales (`*.*`). |
| `rol_docente` | `usr_docente@%` | `SELECT` en todo el esquema; `INSERT, UPDATE` en `evaluacion`; `UPDATE` en `entrega`; `EXECUTE` en `sp_registrar_evaluacion_y_recalcular` | No puede crear/eliminar proyectos, catálogos ni alterar la bitácora de auditoría. |
| `rol_estudiante` | `usr_estudiante@%` | `SELECT` únicamente en catálogos, `proyecto`, `proyecto_estudiante`, `entrega`, `documento`, `vw_reporte_calificaciones`, `vw_reporte_fechas_entregas`; `INSERT` en `documento` | `DELETE` revocado explícitamente en `documento` (`REVOKE DELETE`); sin acceso de escritura a notas ni evaluaciones. |

*Evidencia real de `SHOW GRANTS` ejecutada en MySQL 8.4.13:*
```text
-- usr_coordinador@% USING rol_coordinador
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON `control_proyectos_academicos`.* TO `usr_coordinador`@`%`

-- usr_docente@% USING rol_docente
GRANT SELECT ON `control_proyectos_academicos`.* TO `usr_docente`@`%`
GRANT UPDATE ON `control_proyectos_academicos`.`entrega` TO `usr_docente`@`%`
GRANT INSERT, UPDATE ON `control_proyectos_academicos`.`evaluacion` TO `usr_docente`@`%`
GRANT EXECUTE ON PROCEDURE `control_proyectos_academicos`.`sp_registrar_evaluacion_y_recalcular` TO `usr_docente`@`%`

-- usr_estudiante@% USING rol_estudiante
GRANT SELECT, INSERT ON `control_proyectos_academicos`.`documento` TO `usr_estudiante`@`%`
GRANT SELECT ON `control_proyectos_academicos`.`vw_reporte_calificaciones` TO `usr_estudiante`@`%`
GRANT SELECT ON `control_proyectos_academicos`.`vw_reporte_fechas_entregas` TO `usr_estudiante`@`%`
(y SELECT en area_tematica, carrera, entrega, facultad, modalidad_graduacion, proyecto, proyecto_estudiante — SIN DELETE)
```

---

## 8. Análisis de Rendimiento en MySQL 8.4

El script [05_analisis_rendimiento.sql](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/sql/05_analisis_rendimiento.sql) ejecutó el diagnóstico completo de planes de ejecución, índices, contadores de estado y telemetría de `PERFORMANCE_SCHEMA` en MySQL **8.4.13**.

### 8.1 Planes de Ejecución (`EXPLAIN`, `FORMAT=TREE`, `FORMAT=JSON`)

1. **`EXPLAIN` tabular sobre filtro `(estado, gestion)` en `proyecto`**:
   ```text
   | id | select_type | table | type | possible_keys               | key                         | key_len | ref         | rows | filtered | Extra          |
   |  1 | SIMPLE      | p     | ref  | idx_proyecto_estado_gestion | idx_proyecto_estado_gestion | 63      | const,const |    2 |   100.00 | Using filesort |
   ```
   **Interpretación**: El optimizador selecciona directamente el índice compuesto `idx_proyecto_estado_gestion` con acceso `ref` (`const,const`), examinando únicamente 2 filas con 100% de selectividad.

2. **`EXPLAIN FORMAT=TREE` sobre la consulta jerárquica recursiva (`WITH RECURSIVE jerarquia_areas`)**:
   ```text
   -> Table scan on jerarquia_areas  (cost=6.31..8.55 rows=7.5)
       -> Materialize recursive CTE jerarquia_areas  (cost=5.96..5.96 rows=7.5)
           -> Index lookup on area_tematica using fk_area_padre (id_area_padre=NULL)  (cost=0.8 rows=3)
           -> Repeat until convergence
               -> Nested loop inner join  (cost=4.41 rows=4.5)
                   -> Scan new records on ja  (cost=2.84 rows=3)
                   -> Index lookup on a using fk_area_padre (id_area_padre=ja.id_area)  (cost=0.425 rows=1.5)
   ```
   **Interpretación**: Tanto el ancla raíz (`id_area_padre IS NULL`) como cada iteración recursiva aprovechan el índice de clave foránea `fk_area_padre`, evitando escaneos completos sobre la tabla `area_tematica`.

3. **`EXPLAIN FORMAT=TREE` sobre `vw_reporte_tutores_carga` y `entrega`**:
   - En `vw_reporte_tutores_carga` (costo total `16.6`), MySQL materializa la agregación de `proyecto_docente_rol` con lookups `PRIMARY` sobre `rol_academico` y `proyecto`, y ejecuta un `Left hash join` eficiente contra `docente`.
   - En `entrega` con rango de fechas (24 filas totales en memoria), el optimizador decide un `Table scan` seguido de `Single-row index lookup on p using PRIMARY` (`cost=5.9`), comportamiento óptimo de MySQL basado en costos cuando la tabla cabe en una sola página InnoDB de 16 KB.

4. **`EXPLAIN FORMAT=JSON` sobre `vw_reporte_calificaciones`**:
   - **Costo total estimado**: `query_cost = 11.31`.
   - **`proyecto` (`p`)**: `access_type = "range"` usando `idx_proyecto_estado_gestion` (`used_key_parts: ["estado"]`, 3 filas examinadas, `filtered: 100.00%`).
   - **`modalidad_graduacion` (`m`), `carrera` (`c`), `area_tematica` (`a`)**: `access_type = "eq_ref"` mediante `PRIMARY` (`1` fila por lookup; `a` resuelto como *covering index* con `using_index: true`).
   - **Subconsultas derivadas `est` y `ev`**: Materializadas una sola vez (`dependent: false`, `cacheable: true`) e indexadas automáticamente por el optimizador mediante `<auto_key0>` sobre `id_proyecto` (`access_type = "ref"`).

### 8.2 Inspección de Índices (`SHOW INDEX`) y Metadatos (`SHOW TABLE STATUS`)

- **`SHOW INDEX`** confirmó todos los índices B-Tree visibles (`Visible = YES`): 8 entradas en `proyecto` (`PRIMARY`, `uq_proyecto_codigo`, 3 FKs, `idx_proyecto_estado_gestion` de 2 columnas, `idx_proyecto_fecha_limite`), 5 en `entrega` y 4 en `evaluacion`.
- **`SHOW TABLE STATUS`** confirmó las **15 tablas base** bajo motor **`InnoDB`**, formato `Dynamic`, intercalación `utf8mb4_unicode_ci`, con `Data_free = 0` (sin fragmentación) y las **4 vistas** marcadas con `Comment = VIEW`.

### 8.3 Contadores del Motor (`SHOW STATUS`)

| Categoría | Variable | Valor Real Capturado | Interpretación Técnica |
| :--- | :--- | :---: | :--- |
| **Handler (Sesión)** | `Handler_read_key` / `Handler_read_next` | `127` / `146` | Predominio claro de accesos indexados por clave frente a `Handler_read_rnd_next = 20`. |
| **Handler (Sesión)** | `Handler_commit` / `Handler_rollback` | `76` / `0` | 76 confirmaciones limpias en la sesión de diagnóstico. |
| **Threads (Global)** | `Threads_connected` / `Threads_running` | `1` / `2` | Carga concurrente saludable sin contención de hilos. |
| **InnoDB Buffer Pool** | `Innodb_buffer_pool_read_requests` | `121,411` | Total de lecturas lógicas solicitadas al Buffer Pool. |
| **InnoDB Buffer Pool** | `Innodb_buffer_pool_reads` | `925` | Lecturas físicas a disco (tasa de acierto de caché = **99.24%**). |

### 8.4 Diagnóstico con `PERFORMANCE_SCHEMA`

1. **`events_statements_summary_by_digest`**: Capturó las 15 sentencias con mayor tiempo acumulado en `control_proyectos_academicos` (encabezadas por las sentencias DDL de creación inicial `CREATE TABLE` entre `116.28 ms` y `200.16 ms`, todas con `SUM_NO_INDEX_USED = 0`).
2. **`table_io_waits_summary_by_table`**: Mostró el perfil real de E/S por tabla:
   - `proyecto`: 166 operaciones totales (`153` lecturas, `13` escrituras, `1.224 ms`).
   - `proyecto_docente_rol`: 142 operaciones (`119` lecturas, `23` escrituras, `0.405 ms`).
   - `entrega`: 121 operaciones (`97` lecturas, `24` escrituras, `0.511 ms`).
   - `documento`: 99 operaciones (`77` lecturas, `22` escrituras, `0.274 ms`).
   - `auditoria_proyecto`: 55 operaciones (`27` lecturas, `28` escrituras generadas por triggers, `0.538 ms`).
3. **`table_io_waits_summary_by_index_usage`**: Confirmó el uso intensivo de índices clave en consultas analíticas:
   - `proyecto_docente_rol.PRIMARY`: 96 accesos (`0.058 ms`).
   - `documento.uq_documento_entrega_version`: 54 accesos (`0.085 ms`).
   - `proyecto.PRIMARY` y `entrega.PRIMARY`: 49 y 48 accesos respectivamente.
   - `auditoria_proyecto.idx_auditoria_proyecto_fecha`: 27 accesos (`0.135 ms`).
   - `area_tematica.fk_area_padre`: 17 accesos (`0.080 ms`, empleados por la CTE recursiva).

---

## 9. Arquitectura Orientada a Objetos en Java 17 + Swing + SOLID

### 9.1 Arquitectura en Capas

```mermaid
flowchart TD
    APP["App (Composition Root / DI)"] --> UI["Capa UI — Java Swing (MainFrame y 4 Paneles + NuevoProyectoDialog)"]
    UI --> SRV["Capa de Servicios (ProyectoService, ParticipanteService, EntregaService, EvaluacionService, CatalogoService, ReporteService)"]
    SRV --> REP_POL["Subsistema de Reportes Polimórficos (GeneradorReporte y 4 Reportes Concretos)"]
    SRV --> REPO_IF["Interfaces de Repositorio + TransactionManager (Contratos DIP/ISP)"]
    REP_POL --> REPO_IF
    REPO_IF -.-> REPO_JDBC["Capa JDBC (BaseJdbcRepository, 7 Jdbc*Repository, JdbcTransactionManager)"]
    REPO_JDBC --> CFG["Configuración (DatabaseConfig, ConnectionProvider, MySqlConnectionProvider)"]
    CFG --> DB[("MySQL 8.4.13 — control_proyectos_academicos")]
```

### 9.2 Diagrama de Clases UML (Dominio, Reportes Polimórficos y Swing)

```mermaid
classDiagram
    class Identificable {
        <<interface>>
        +getId() int
    }

    class Persona {
        <<abstract>>
        -int id
        -String ci
        -String nombres
        -String apellidos
        -String email
        -String telefono
        -boolean activo
        +getNombreCompleto() String
        +getTipoParticipante()* String
        +getResumenPerfil()* String
    }

    class Estudiante {
        -String codigoRegistro
        -int idCarrera
        -int semestreActual
        +getTipoParticipante() String
        +getResumenPerfil() String
    }

    class Docente {
        -String gradoAcademico
        -String especialidadPrincipal
        -boolean externo
        +getTipoParticipante() String
        +getResumenPerfil() String
    }

    class Proyecto {
        -int id
        -String codigoProyecto
        -String titulo
        -int idCarrera
        -int idModalidad
        -int idArea
        -LocalDate fechaInicio
        -LocalDate fechaLimite
        -EstadoProyecto estado
        -BigDecimal notaFinal
        +estaVencido(LocalDate) boolean
    }

    class Entrega {
        -int id
        -int idProyecto
        -int numeroFase
        -TipoEntrega tipoEntrega
        -LocalDate fechaProgramada
        -LocalDate fechaEntregaReal
        -EstadoEntrega estado
        +calcularDiasDiferencia(LocalDate) long
    }

    class Documento {
        -int id
        -int idEntrega
        -String nombreArchivo
        -String formato
        -int version
        -int tamanoKb
    }

    class Evaluacion {
        -int id
        -int idEntrega
        -int idDocente
        -BigDecimal notaObtenida
        -BigDecimal porcentajePonderacion
        +calcularAportePonderado() BigDecimal
    }

    class GeneradorReporte {
        <<interface>>
        +getTitulo() String
        +getDescripcion() String
        +getColumnas() String[]
        +generarFilas() List~Object[]~
        +generarTexto() String
    }

    class AbstractGeneradorReporte {
        <<abstract>>
        +generarTexto() String
        #formatearValor(Object) String
    }

    class ReporteCalificaciones
    class ReporteTutores
    class ReporteFechasEntregas
    class ReporteTrazabilidad

    class MainFrame {
        -JTabbedPane tabbedPane
        -JLabel lblEstadoBd
    }
    class ProyectosPanel
    class ParticipantesPanel
    class EntregasEvaluacionesPanel
    class ReportesPanel
    class NuevoProyectoDialog

    Identificable <|.. Persona
    Identificable <|.. Proyecto
    Identificable <|.. Entrega
    Identificable <|.. Documento
    Identificable <|.. Evaluacion
    Persona <|-- Estudiante
    Persona <|-- Docente
    Proyecto "1" *-- "0..*" Entrega : contiene
    Entrega "1" *-- "0..*" Documento : versiona
    Entrega "1" *-- "0..*" Evaluacion : recibe
    Docente "1" --> "0..*" Evaluacion : emite

    GeneradorReporte <|.. AbstractGeneradorReporte
    AbstractGeneradorReporte <|-- ReporteCalificaciones
    AbstractGeneradorReporte <|-- ReporteTutores
    AbstractGeneradorReporte <|-- ReporteFechasEntregas
    AbstractGeneradorReporte <|-- ReporteTrazabilidad

    MainFrame *-- ProyectosPanel
    MainFrame *-- ParticipantesPanel
    MainFrame *-- EntregasEvaluacionesPanel
    MainFrame *-- ReportesPanel
    ProyectosPanel ..> NuevoProyectoDialog : abre modal
    ReportesPanel --> GeneradorReporte : consume polimórficamente
```

### 9.3 Aplicación Concreta de los 4 Pilares de la POO

| Pilar POO | Implementación Real en el Proyecto |
| :--- | :--- |
| **Encapsulamiento** | Todos los atributos del dominio (`Persona`, `Estudiante`, `Docente`, `Proyecto`, `Entrega`, `Documento`, `Evaluacion`, `AreaTematica`) son `private` y se protegen mediante validaciones *fail-fast* tanto en constructores como en *setters* (ej. formato de correo en `Persona`, semestre `1..14` en `Estudiante`, rango de fechas y nota `0..100` en `Proyecto`, fase `1..6` en `Entrega`, ponderación `(0,100]` en `Evaluacion`), lanzando `ReglaNegocioException` ante datos inválidos. |
| **Herencia** | `Estudiante` y `Docente` extienden la clase abstracta `Persona` reutilizando atributos comunes (`ci`, `nombres`, `apellidos`, `email`, `telefono`, `activo`), validaciones y `getNombreCompleto()`. Asimismo, los 4 reportes concretos heredan el motor de formateo tabular de `AbstractGeneradorReporte`, y los 7 repositorios JDBC extienden `BaseJdbcRepository` para reutilizar gestión de conexiones y mapeo de tipos SQL. |
| **Abstracción** | Definición de contratos de alto nivel que ocultan detalles de implementación: `Persona` (métodos abstractos `getTipoParticipante()` y `getResumenPerfil()`), `Identificable`, `GeneradorReporte`, `ConnectionProvider`, `TransactionManager` y las 7 interfaces de repositorio (`ProyectoRepository`, `EstudianteRepository`, `DocenteRepository`, `EntregaRepository`, `EvaluacionRepository`, `CatalogoRepository`, `ReporteRepository`). |
| **Polimorfismo** | 1) **Participantes**: `ParticipanteService.listarTodosParticipantes()` y `listarParticipantesDeProyecto()` retornan `List<Persona>` combinando instancias de `Estudiante` y `Docente`; `ParticipantesPanel` invoca `getTipoParticipante()` y `getResumenPerfil()` sin usar `instanceof`. <br>2) **Reportes**: `ReportesPanel` y `ReporteService` operan únicamente sobre `List<GeneradorReporte>`, renderizando cualquiera de los 4 reportes (`ReporteCalificaciones`, `ReporteTutores`, `ReporteFechasEntregas`, `ReporteTrazabilidad`) tanto en `JTable` (`generarFilas()`) como en vista textual (`generarTexto()`). |

### 9.4 Aplicación Concreta de los 5 Principios SOLID

| Principio | Aplicación Exacta en el Código Fuente |
| :--- | :--- |
| **S — Single Responsibility Principle (SRP)** | Cada clase tiene una única razón de cambio: las entidades `model` validan invariantes de dominio; `DatabaseConfig` lee propiedades; `JdbcTransactionManager` gestiona transacciones; cada `Jdbc*Repository` encapsula el SQL de su agregado; cada `*Service` aplica reglas de negocio; y cada `*Panel` de Swing se limita a la presentación visual de su pestaña. |
| **O — Open/Closed Principle (OCP)** | El subsistema de reportes está abierto a extensión y cerrado a modificación: para agregar un 5.º reporte basta crear una nueva subclase de `AbstractGeneradorReporte` e inyectarla en `App.java`, sin modificar ni una sola línea de `ReporteService` ni de `ReportesPanel`. |
| **L — Liskov Substitution Principle (LSP)** | Toda subclase de `Persona` (`Estudiante`, `Docente`) es completamente sustituible en cualquier colección `List<Persona>`, y cualquier implementación de `GeneradorReporte` cumple el contrato de columnas, filas y texto esperado por `ReportesPanel` (verificado explícitamente en `DominioPooTest` y `ServiciosTransaccionalesTest`). |
| **I — Interface Segregation Principle (ISP)** | En lugar de una interfaz monolítica de persistencia, los contratos se segregaron en 8 interfaces pequeñas y cohesivas (`ProyectoRepository`, `EstudianteRepository`, `DocenteRepository`, `EntregaRepository`, `EvaluacionRepository`, `CatalogoRepository`, `ReporteRepository`, `TransactionManager`) más `Identificable` y `ConnectionProvider`. Cada servicio depende solo de los repositorios que realmente utiliza. |
| **D — Dependency Inversion Principle (DIP)** | Los módulos de alto nivel (`*Service` y `MainFrame`) dependen exclusivamente de abstracciones (`*Repository`, `TransactionManager`, `GeneradorReporte`) inyectadas por constructor desde el *Composition Root* en [App.java](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/src/main/java/edu/nur/proyectos/App.java). Gracias a ello, `ServiciosTransaccionalesTest` prueba toda la lógica de negocio y reportes con repositorios *fake* en memoria sin requerir MySQL. |

---

## 10. Matriz de Cumplimiento de Requerimientos (Trazabilidad Completa)

| Requerimiento / Tópico del Proyecto | Cómo se Cumplió | Archivo(s) Exacto(s) | Estado |
| :--- | :--- | :--- | :---: |
| **Secc. 1–7: Mini Mundo, Problema, Justificación, Objetivos, Delimitación, Relevancia y Herramientas** | Documentación académica completa adaptada a la Universidad NUR y justificación de arquitectura de escritorio Swing. | `docs/INFORME_DOCUMENTACION.md` | Cumplido y Verificado |
| **Diseño Conceptual y Diagrama E-R Completo** | Diagrama Mermaid `erDiagram` con las 15 tablas, todas sus columnas, claves (`PK`, `FK`, `UK`) y cardinalidades. | `docs/INFORME_DOCUMENTACION.md`, `sql/01_schema_ddl.sql` | Cumplido y Verificado |
| **Proceso Formal de Normalización (`0FN → 1FN → 2FN → 3FN`)** | Planilla `0FN`, detección de anomalías, eliminación de grupos repetitivos (`1FN`), dependencias parciales (`2FN`), dependencias transitivas (`3FN`) y verificación de las 15 tablas. | `docs/INFORME_DOCUMENTACION.md` | Cumplido y Verificado |
| **Relaciones Jerárquicas, N:M y Claves Compuestas** | Jerarquía `facultad → carrera → proyecto/estudiante`, recursiva 3 niveles en `area_tematica`, tablas `proyecto_estudiante`, `proyecto_docente_rol` y `docente_area` con PK compuestas. | `sql/01_schema_ddl.sql`, `sql/02_seed_dml.sql` | Cumplido y Verificado |
| **DDL Completo (Integridad, `CHECK`, `UNIQUE`, Índices y Triggers)** | 15 tablas InnoDB, FKs `RESTRICT/CASCADE`, restricciones `CHECK/ENUM`, 5 índices secundarios y 3 triggers de auditoría automática. | `sql/01_schema_ddl.sql` | Cumplido y Verificado |
| **Datos Semilla Realistas (DML)** | 3 facultades, 6 carreras, 4 modalidades, 12 áreas en 3 niveles, 6 roles, 12 estudiantes, 8 docentes, 8 proyectos, 23 entregas, 22 documentos, 15 evaluaciones y 27 eventos auditados. | `sql/02_seed_dml.sql` | Cumplido y Verificado |
| **4 Vistas y Reportes Complejos** | `vw_reporte_calificaciones`, `vw_reporte_tutores_carga`, `vw_reporte_fechas_entregas`, `vw_trazabilidad_proyectos` integradas a Java Swing. | `sql/03_consultas_reportes.sql`, `JdbcReporteRepository.java` | Cumplido y Verificado |
| **Funciones Agregadas, Condicionales, Fechas, Sistema, Subconsultas y `WITH RECURSIVE`** | Consultas verificadas en MySQL 8.4.13 con `COUNT/AVG/MIN/MAX/SUM/GROUP_CONCAT/HAVING`, `CASE/IF/COALESCE/IFNULL`, `DATEDIFF/TIMESTAMPDIFF/DATE_ADD/DATE_FORMAT/CURDATE/NOW`, `VERSION/DATABASE/CURRENT_USER/USER/CONNECTION_ID/LAST_INSERT_ID`, subconsultas escalares/correlacionadas/`IN`/`EXISTS`/`NOT EXISTS` y CTE recursiva. | `sql/03_consultas_reportes.sql` | Cumplido y Verificado |
| **Transacciones (ACID / TCL / JDBC)** | 2 SPs (`sp_registrar_proyecto_completo`, `sp_registrar_evaluacion_y_recalcular`), prueba `SAVEPOINT / ROLLBACK TO SAVEPOINT`, y `JdbcTransactionManager` en Java. | `sql/04_transacciones_seguridad.sql`, `JdbcTransactionManager.java` | Cumplido y Verificado |
| **Seguridad de Acceso (DCL)** | 3 roles (`rol_coordinador`, `rol_docente`, `rol_estudiante`), 3 usuarios, `GRANT`, `REVOKE DELETE` en `documento` y auditoría `SHOW GRANTS`. | `sql/04_transacciones_seguridad.sql` | Cumplido y Verificado |
| **Análisis de Rendimiento en MySQL 8.4** | `EXPLAIN`, `FORMAT=TREE`, `FORMAT=JSON`, `SHOW INDEX`, `SHOW TABLE STATUS`, `SHOW STATUS` (`Handler%`, `Threads%`, `Innodb_buffer_pool_read%`) y `PERFORMANCE_SCHEMA`. | `sql/05_analisis_rendimiento.sql` | Cumplido y Verificado |
| **Aplicación de Escritorio Java 17 + Swing + POO + SOLID** | `MainFrame`, 4 pestañas operativas, `NuevoProyectoDialog`, jerarquía `Persona`, reportes polimórficos y DI completa en `App.java`. | `src/main/java/edu/nur/proyectos/**` | Cumplido y Verificado |
| **Suite de Pruebas Automatizadas (Unitarias + Integración MySQL)** | 17 pruebas automatizadas ejecutables desde IntelliJ IDEA o PowerShell (17/17 aprobadas). | `src/test/java/edu/nur/proyectos/**` | Cumplido y Verificado |

---

## 11. Evidencia de Pruebas Automatizadas y Guía de Ejecución en IntelliJ IDEA

### 11.1 Resultado Real de la Suite Automatizada (`TestRunner`)

La ejecución completa de [TestRunner.java](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/src/test/java/edu/nur/proyectos/TestRunner.java) contra **MySQL 8.4.13** obtuvo **17 / 17 pruebas aprobadas (0 fallidas)**:

| Suite | Cant. | Casos de Prueba Verificados | Resultado |
| :--- | :---: | :--- | :---: |
| **`DominioPooTest`** | 7 | 1) Herencia y polimorfismo en `List<Persona>`<br>2) Encapsulamiento de `Persona` (email inválido y campos vacíos)<br>3) Encapsulamiento de `Estudiante` (semestre `1..14`)<br>4) Encapsulamiento de `Proyecto` (fechas, nota `0..100` y vencimiento)<br>5) Encapsulamiento de `Entrega` (fase `1..6` y días de diferencia)<br>6) Encapsulamiento de `Evaluacion` (nota, ponderación y aporte ponderado)<br>7) `AreaTematica` distingue áreas raíz de subáreas jerárquicas | **7 / 7 PASS** |
| **`ServiciosTransaccionalesTest`** | 5 | 1) `ProyectoService` registra proyecto completo con commit transaccional<br>2) `ProyectoService` rechaza proyecto sin tutor, con >2 estudiantes o código duplicado<br>3) `ProyectoService` bloquea cambio de estado en proyectos terminales (`APROBADO`/`ANULADO`)<br>4) `EvaluacionService` persiste evaluación y recalcula `notaFinal` atómicamente<br>5) `ReporteService` ejecuta los 4 `GeneradorReporte` polimórficos (`OCP`/`LSP`) | **5 / 5 PASS** |
| **`IntegracionMysqlTest`** | 5 | 1) Diagnóstico real del motor MySQL 8.4 y esquema `control_proyectos_academicos`<br>2) Catálogos seed cargados (6+ carreras, 4 modalidades, 12 áreas en 3 niveles)<br>3) Participantes polimórficos, entregas y evaluaciones de `PRY-2026-001`<br>4) Los 4 reportes complejos devuelven filas reales y texto formateado desde MySQL<br>5) **Rollback transaccional real en MySQL** revierte `PRY-2026-ROLLBACK-TEST` ante fallo simulado | **5 / 5 PASS** |
| **TOTAL** | **17** | **100% de cobertura sobre dominio POO, servicios SOLID e integración ACID real** | **17 / 17 PASS (0 FAIL)** |

### 11.2 Guía Paso a Paso para Abrir y Ejecutar en IntelliJ IDEA

1. **Verificar MySQL 8.4 en Docker**: Asegurarse de que el contenedor `mysql_container` esté en ejecución exponiendo el puerto `3306`.
2. **Cargar los 5 scripts SQL en orden** (desde PowerShell en la raíz del proyecto):
   ```powershell
   Get-Content sql\01_schema_ddl.sql -Raw | docker exec -i mysql_container mysql -uroot -p<TU_CONTRASENA>
   Get-Content sql\02_seed_dml.sql -Raw | docker exec -i mysql_container mysql -uroot -p<TU_CONTRASENA>
   Get-Content sql\03_consultas_reportes.sql -Raw | docker exec -i mysql_container mysql -uroot -p<TU_CONTRASENA>
   Get-Content sql\04_transacciones_seguridad.sql -Raw | docker exec -i mysql_container mysql -uroot -p<TU_CONTRASENA>
   Get-Content sql\05_analisis_rendimiento.sql -Raw | docker exec -i mysql_container mysql -uroot -p<TU_CONTRASENA>
   ```
3. **Configurar credenciales**: Verificar que [resources/db.properties](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/resources/db.properties) exista (copiando [resources/db.properties.example](file:///c:/Users/Romina/OneDrive/ProyectoCalculo/resources/db.properties.example)) con el usuario y contraseña de MySQL.
4. **Abrir el proyecto en IntelliJ IDEA**:
   - Seleccionar **File → Open...** y abrir la carpeta `ProyectoCalculo`.
   - Confirmar en **File → Project Structure → Project** que el SDK seleccionado sea **Java 17** (`JDK 17`). El proyecto ya incluye la librería `mysql-connector-j-8.4.0.jar` configurada en `.idea/libraries/mysql_connector_j_8_4_0.xml`.
5. **Ejecutar desde las Run Configurations precargadas**:
   - Seleccionar **`App (Escritorio Swing)`** y pulsar **Run (`Shift+F10`)** para abrir la ventana principal `MainFrame` con sus 4 pestañas (*Proyectos*, *Participantes (POO)*, *Entregas y Evaluaciones*, *Reportes Complejos*).
   - Seleccionar **`TestRunner (Pruebas POO y JDBC)`** y pulsar **Run** para ejecutar las 17 pruebas automatizadas y comprobar `17/17 pruebas aprobadas (0 fallidas)` en la consola de IntelliJ.
