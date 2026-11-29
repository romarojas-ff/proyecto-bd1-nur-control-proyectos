# Sistema de Control de Proyectos Académicos — Universidad NUR

Proyecto semestral para la asignatura **Base de Datos I** (Universidad NUR — Santa Cruz de la Sierra, Bolivia). Combina una base de datos relacional normalizada hasta **BCNF** (**21 tablas**: 15 académicas + 4 del módulo obligatorio de **Contabilidad de Titulación** + 2 de **Seguridad, Cifrado y Bitácora**) sobre **MySQL 8.4.13 LTS**, validada a escala de **1,040 usuarios reales** (912 estudiantes + 128 docentes), con una aplicación de escritorio clara y directa de nivel 2.º semestre en **Java 17 + Swing + JDBC** bajo **POO** y principios **SOLID/KISS**.

> **Documento Oficial Completo en Formato APA 7.ª Edición** (Consigna completa, diagramas E-R de 21 tablas y submodelo contable, normalización `0FN → 1FN → 2FN → 3FN → BCNF`, diccionario de datos de las 21 tablas, álgebra relacional, 6 vistas, 4 gráficos estadísticos, seguridad `SHA-256`/`AES`, respaldo automatizado, benchmark concurrente, bibliografía APA y manual de usuario):
> **[docs/PROYECTO_SEMESTRAL_BD1_NUR_APA.md](docs/PROYECTO_SEMESTRAL_BD1_NUR_APA.md)**

---

## Requisitos Previos

- **Java 17 LTS** (`java -version` y `javac -version`)
- **MySQL 8.4 LTS** ejecutándose en Docker (`mysql_container` en `localhost:3306`)
- **IntelliJ IDEA** (Community o Ultimate)
- Driver JDBC incluido en el repositorio: `lib/mysql-connector-j-8.4.0.jar`

---

## Estructura del Proyecto

```text
ProyectoCalculo/
├── .idea/runConfigurations/          # Configuraciones listas para IntelliJ IDEA
│   ├── App.xml                       # Run Configuration: App (Login + Escritorio Swing)
│   └── TestRunner.xml                # Run Configuration: TestRunner (32 pruebas POO y JDBC)
├── docs/
│   ├── PROYECTO_SEMESTRAL_BD1_NUR_APA.md # Documento oficial completo en formato APA 7.ª ed.
│   └── INFORME_FINAL_BD1_NUR.md      # Informe técnico previo de referencia
├── lib/
│   └── mysql-connector-j-8.4.0.jar   # Conector JDBC oficial para MySQL 8.4
├── resources/
│   ├── db.properties.example         # Plantilla de conexión JDBC
│   └── db.properties                 # Configuración local activa (no versionar credenciales)
├── scripts/
│   ├── backup_mysql.ps1              # Respaldo lógico mysqldump, rotación (7 copias) y log BACKUP
│   └── restaurar_backup.ps1          # Restauración validada de respaldos .sql en MySQL 8.4
├── sql/
│   ├── 01_schema_ddl.sql             # 21 tablas en BCNF, 13 índices B-Tree y 4 triggers de auditoría
│   ├── 02_seed_dml.sql               # Datos base NUR, usuarios SHA-256/AES y bitácora inicial
│   ├── 03_consultas_reportes.sql     # 6 vistas (4 académicas + 2 contables), WITH RECURSIVE y subconsultas
│   ├── 04_transacciones_seguridad.sql# 3 SPs ACID, SAVEPOINT/ROLLBACK, 4 roles DCL y prueba SHA-256/AES
│   ├── 05_analisis_rendimiento.sql   # EXPLAIN (tabular/TREE/JSON), SHOW INDEX, SHOW STATUS y PERFORMANCE_SCHEMA
│   └── 06_seed_1000_usuarios.sql     # Carga masiva idempotente hasta 1,040 usuarios, 208 proyectos y 432 obligaciones
├── src/
│   ├── main/java/edu/nur/proyectos/
│   │   ├── App.java                  # Composition Root (DIP) + SimpleConnectionPool (10 conexiones) + LoginDialog
│   │   ├── config/                   # DatabaseConfig, ConnectionProvider, MySqlConnectionProvider, SimpleConnectionPool
│   │   ├── exception/                # Jerarquía de excepciones del sistema
│   │   ├── model/                    # Entidades POO académicas, contables, seguridad (UsuarioSistema, LogAccesoConsulta) y DTOs
│   │   ├── repository/               # 9 interfaces de repositorio + JDBC paginado + JdbcTransactionManager
│   │   ├── service/                  # 8 servicios (incluye SeguridadService) + 6 reportes polimórficos (GeneradorReporte)
│   │   └── ui/                       # LoginDialog, MainFrame, 5 pestañas y ui/graficos/ (4 gráficos Graphics2D)
│   └── test/java/edu/nur/proyectos/
│       ├── TestRunner.java           # Ejecutor principal de las 32 pruebas automatizadas
│       ├── DominioPooTest.java       # 7 pruebas unitarias de dominio y pilares POO
│       ├── ServiciosTransaccionalesTest.java # 5 pruebas unitarias de servicios académicos y reportes
│       ├── ContabilidadTest.java     # 5 pruebas unitarias de aranceles, pagos, bloqueo por deuda y libro diario
│       ├── SeguridadYCrudTest.java   # 4 pruebas unitarias de contraseñas, logs de acceso y CRUD UPDATE
│       ├── IntegracionMysqlTest.java # 11 pruebas reales en MySQL 8.4 (1,040 usuarios, SHA-256/AES, Histograma, CRUD y ROLLBACK)
│       └── BenchmarkRendimiento.java # Benchmark real de latencias y concurrencia (10 hilos × 5 consultas)
├── build.ps1                         # Script de compilación PowerShell
├── run.ps1                           # Script de compilación y arranque Swing
└── ProyectoCalculo.iml               # Descriptor de módulo IntelliJ IDEA
```

---

## 1. Carga de la Base de Datos en MySQL 8.4 (`mysql_container`)

Asegúrese de que el contenedor `mysql_container` esté activo (`docker ps`) y ejecute los **6 scripts SQL en orden** desde PowerShell en la raíz del proyecto:

```powershell
$pass = "TU_CONTRASENA_MYSQL"

Get-Content sql\01_schema_ddl.sql -Raw              | docker exec -i mysql_container mysql -uroot -p$pass
Get-Content sql\02_seed_dml.sql -Raw                | docker exec -i mysql_container mysql -uroot -p$pass
Get-Content sql\03_consultas_reportes.sql -Raw      | docker exec -i mysql_container mysql -uroot -p$pass
Get-Content sql\04_transacciones_seguridad.sql -Raw | docker exec -i mysql_container mysql -uroot -p$pass
Get-Content sql\06_seed_1000_usuarios.sql -Raw      | docker exec -i mysql_container mysql -uroot -p$pass
Get-Content sql\05_analisis_rendimiento.sql -Raw    | docker exec -i mysql_container mysql -uroot -p$pass
```

Esto crea y valida el esquema `control_proyectos_academicos` con:

- **21 tablas en BCNF** (15 académicas + 4 contables + 2 de seguridad: `usuario_sistema` y `log_acceso_consulta`)
- **6 vistas analíticas y financieras** (`vw_reporte_calificaciones`, `vw_reporte_tutores_carga`, `vw_reporte_fechas_entregas`, `vw_trazabilidad_proyectos`, `vw_estado_cuenta_proyectos`, `vw_resumen_contable_modalidad`)
- **13 índices secundarios B-Tree** (optimizados para ≥ 1,000 usuarios, cartera contable y bitácora de accesos)
- **4 triggers de auditoría automática** (proyectos, cambios de estado/nota, evaluaciones y pagos)
- **3 procedimientos almacenados ACID** (`sp_registrar_proyecto_completo`, `sp_registrar_evaluacion_y_recalcular`, `sp_registrar_pago_proyecto`)
- **4 roles/usuarios DCL** (`rol_coordinador`, `rol_docente`, `rol_estudiante`, `rol_contabilidad`) + **cifrado `AES` de CI y contraseñas saladas `SHA-256`**
- **Volumetría real**: **1,040 usuarios** (912 estudiantes + 128 docentes), **208 proyectos**, **432 obligaciones**, **317 pagos** y **380 movimientos contables**

---

## 2. Configuración de Conexión JDBC

Si todavía no existe `resources/db.properties`, copie la plantilla y configure su contraseña de MySQL:

```powershell
Copy-Item resources\db.properties.example resources\db.properties
```

```properties
db.url=jdbc:mysql://localhost:3306/control_proyectos_academicos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/La_Paz
db.user=root
db.password=TU_CONTRASENA_MYSQL
```

---

## 3. Cómo Abrir y Ejecutar en IntelliJ IDEA

1. Abra **IntelliJ IDEA** y elija **File → Open...** seleccionando la carpeta `ProyectoCalculo`.
2. Verifique en **File → Project Structure → Project** que el **SDK** sea **Java 17**.
3. Seleccione la configuración deseada en **Run Configurations**:
   - **`App (Escritorio Swing)`** (`edu.nur.proyectos.App`): Solicita autenticación en **`LoginDialog`** (cuentas demo: `coordinador / Nur2026!`, `contabilidad / Cont2026!`, `docente / Doc2026!`, `estudiante / Est2026!`) y abre **`MainFrame`** con sus **5 pestañas**:
     1. *Reportes* (6 tablas de reportes polimórficos, visor de *Logs de Acceso y Consultas* y subpestaña de **4 Gráficos Estadísticos en vivo**: Barras de Contabilidad, Torta/Dona de Estados, **Histograma de Calificaciones** y Carga Docente)
     2. *Proyectos* (CRUD completo paginado, alta transaccional con obligaciones automáticas y bloqueo de defensa con deuda)
     3. *Contabilidad y Titulación* (KPIs en vivo, obligaciones paginadas, cobro con recibo único, estipendios a jurados y libro diario)
     4. *Participantes* (gestión paginada CRUD + borrado lógico de los 1,040 usuarios con vista polimórfica `List<Persona>`)
     5. *Entregas y Evaluaciones* (versionamiento documental y recálculo ponderado de `nota_final`)
   - **`TestRunner (Pruebas POO y JDBC)`** (`edu.nur.proyectos.TestRunner`): Ejecuta las **32 pruebas automatizadas** (21 unitarias + 11 de integración real en MySQL 8.4).

---

## 4. Compilación, Pruebas, Benchmark y Respaldo Automatizado (PowerShell)

### Compilar y ejecutar la aplicación Swing
```powershell
.\build.ps1
.\run.ps1
```

### Ejecutar las 32 pruebas automatizadas
```powershell
# Suite completa (32 pruebas: 21 unitarias + 11 integración MySQL 8.4)
java -cp "out\test;out\main;resources;lib\*" edu.nur.proyectos.TestRunner

# Solo pruebas unitarias (21 pruebas sin requerir MySQL)
java -cp "out\test;out\main;resources;lib\*" edu.nur.proyectos.TestRunner --solo-unitarias
```

Resultado verificado:
```text
RESUMEN FINAL: 32/32 pruebas aprobadas (0 fallidas)
```

### Ejecutar el Benchmark Real de Rendimiento y Concurrencia (`1,040 usuarios`)
```powershell
java -cp "out\test;out\main;resources;lib\*" edu.nur.proyectos.BenchmarkRendimiento
```

Métricas reales medidas: búsqueda paginada en **7.22 ms**, vistas contables en **11.68 ms**, analítica de gráficos en **13.10 ms** y 50 consultas simultáneas en 10 hilos en **129.77 ms** (**385.29 consultas/seg**, **0 errores**).

### Respaldo y Restauración Automatizada (`mysqldump`)
```powershell
# Generar respaldo consistente con rotación (últimos 7 archivos) y registro en log_acceso_consulta
.\scripts\backup_mysql.ps1 -DbPassword "TU_CONTRASENA_MYSQL"

# Restaurar un respaldo específico
.\scripts\restaurar_backup.ps1 -ArchivoSql "backups\backup_nur_20261129_120457.sql" -DbPassword "TU_CONTRASENA_MYSQL"
```

---

## Documentación Oficial

Consulte **[docs/PROYECTO_SEMESTRAL_BD1_NUR_APA.md](docs/PROYECTO_SEMESTRAL_BD1_NUR_APA.md)** para revisar el documento oficial completo en formato APA 7.ª edición con los 21 diccionarios de datos, verificación BCNF, álgebra relacional, evidencia de cifrado y benchmarking, bibliografía y manual de usuario.
