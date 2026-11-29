package edu.nur.proyectos;

import edu.nur.proyectos.config.DatabaseConfig;
import edu.nur.proyectos.config.SimpleConnectionPool;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.Persona;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.UsuarioSistema;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;
import edu.nur.proyectos.model.enums.MetodoPago;
import edu.nur.proyectos.repository.jdbc.JdbcCatalogoRepository;
import edu.nur.proyectos.repository.jdbc.JdbcContabilidadRepository;
import edu.nur.proyectos.repository.jdbc.JdbcDocenteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcEntregaRepository;
import edu.nur.proyectos.repository.jdbc.JdbcEstudianteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcEvaluacionRepository;
import edu.nur.proyectos.repository.jdbc.JdbcProyectoRepository;
import edu.nur.proyectos.repository.jdbc.JdbcReporteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcSeguridadRepository;
import edu.nur.proyectos.repository.jdbc.JdbcTransactionManager;
import edu.nur.proyectos.service.CatalogoService;
import edu.nur.proyectos.service.ContabilidadService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.service.SeguridadService;
import edu.nur.proyectos.service.reporte.GeneradorReporte;
import edu.nur.proyectos.service.reporte.ReporteCalificaciones;
import edu.nur.proyectos.service.reporte.ReporteContableModalidad;
import edu.nur.proyectos.service.reporte.ReporteEstadoCuenta;
import edu.nur.proyectos.service.reporte.ReporteFechasEntregas;
import edu.nur.proyectos.service.reporte.ReporteTrazabilidad;
import edu.nur.proyectos.service.reporte.ReporteTutores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Suite de pruebas de integración real contra MySQL 8.4 ({@code mysql_container}),
 * verificando {@link SimpleConnectionPool}, repositorios JDBC, paginación SQL a gran escala,
 * módulo contable, vistas analíticas y atomicidad ACID (ROLLBACK).
 */
public final class IntegracionMysqlTest implements AutoCloseable {

    private static final int TAMANO_POOL_INTEGRACION = 6;
    private static final int TAMANO_PAGINA_PRUEBA = 25;
    private static final int MINIMO_USUARIOS_ESCALA = 1000;
    private static final int MINIMO_ESTUDIANTES_ESCALA = 900;
    private static final int MINIMO_PROYECTOS_ESCALA = 200;
    private static final int LIMITE_LIBRO_DIARIO = 20;
    private static final BigDecimal MONTO_PAGO_ROLLBACK = new BigDecimal("10.00");
    private static final String CODIGO_PROYECTO_SEED = "PRY-2026-001";
    private static final String CODIGO_PROYECTO_CRUD_UPDATE = "PRY-2026-005";
    private static final String CODIGO_ROLLBACK_TEST = "PRY-2026-ROLLBACK-TEST";
    private static final String USUARIO_COORDINADOR = "coordinador";
    private static final String CONTRASENA_COORDINADOR = "Nur2026!";
    private static final String CONTRASENA_INCORRECTA = "WrongPass1";
    private static final String CI_DESCIFRADO_COORDINADOR = "4500101-SC";
    private static final int LIMITE_LOGS_SEGURIDAD = 10;
    private static final List<String> RANGOS_HISTOGRAMA_ESPERADOS = List.of(
            "0-50", "51-65", "66-80", "81-90", "91-100");
    private static final String TITULO_TEMPORAL_UPDATE_ROLLBACK =
            "Título temporal CRUD UPDATE para verificación de ROLLBACK ACID";

    private final SimpleConnectionPool connectionPool;
    private final JdbcTransactionManager transactionManager;
    private final JdbcCatalogoRepository catalogoRepository;
    private final JdbcProyectoRepository proyectoRepository;
    private final JdbcEstudianteRepository estudianteRepository;
    private final JdbcDocenteRepository docenteRepository;
    private final JdbcEntregaRepository entregaRepository;
    private final JdbcEvaluacionRepository evaluacionRepository;
    private final JdbcReporteRepository reporteRepository;
    private final JdbcContabilidadRepository contabilidadRepository;
    private final JdbcSeguridadRepository seguridadRepository;
    private final CatalogoService catalogoService;
    private final ParticipanteService participanteService;
    private final ContabilidadService contabilidadService;
    private final ProyectoService proyectoService;
    private final ReporteService reporteService;
    private final SeguridadService seguridadService;

    public IntegracionMysqlTest() {
        DatabaseConfig config = DatabaseConfig.cargarPorDefecto();
        this.connectionPool = new SimpleConnectionPool(config, TAMANO_POOL_INTEGRACION);
        this.transactionManager = new JdbcTransactionManager(connectionPool);

        this.catalogoRepository = new JdbcCatalogoRepository(transactionManager);
        this.proyectoRepository = new JdbcProyectoRepository(transactionManager);
        this.estudianteRepository = new JdbcEstudianteRepository(transactionManager);
        this.docenteRepository = new JdbcDocenteRepository(transactionManager);
        this.entregaRepository = new JdbcEntregaRepository(transactionManager);
        this.evaluacionRepository = new JdbcEvaluacionRepository(transactionManager);
        this.reporteRepository = new JdbcReporteRepository(transactionManager);
        this.contabilidadRepository = new JdbcContabilidadRepository(transactionManager);
        this.seguridadRepository = new JdbcSeguridadRepository(transactionManager);

        this.catalogoService = new CatalogoService(catalogoRepository);
        this.participanteService = new ParticipanteService(estudianteRepository, docenteRepository);
        this.contabilidadService = new ContabilidadService(
                contabilidadRepository, proyectoRepository, docenteRepository, transactionManager);
        this.proyectoService = new ProyectoService(
                proyectoRepository, estudianteRepository, docenteRepository, transactionManager, contabilidadService);
        this.reporteService = new ReporteService(
                List.of(
                        new ReporteCalificaciones(reporteRepository),
                        new ReporteTutores(reporteRepository),
                        new ReporteFechasEntregas(reporteRepository),
                        new ReporteTrazabilidad(reporteRepository)),
                reporteRepository,
                contabilidadRepository);
        this.seguridadService = new SeguridadService(seguridadRepository);
    }

    @Override
    public void close() {
        connectionPool.cerrarPool();
    }

    public Map<String, Runnable> obtenerCasos() {
        Map<String, Runnable> casos = new LinkedHashMap<>();
        casos.put("Diagnóstico real del motor MySQL 8.4 y esquema activo",
                this::probarDiagnosticoMotorMysql);
        casos.put("Catálogos seed cargados (carreras, modalidades y 12 áreas en 3 niveles)",
                this::probarCatalogosCargados);
        casos.put("Participantes polimórficos y entregas/evaluaciones de PRY-2026-001",
                this::probarParticipantesPolimorficosDeProyectoSeed);
        casos.put("Los 4 reportes complejos devuelven filas reales y texto formateado",
                this::probarCuatroReportesComplejos);
        casos.put("Rollback transaccional real en MySQL revierte inserción ante fallo simulado",
                this::probarRollbackTransaccionalRealMysql);
        casos.put("Escala >= 1,000 usuarios y paginación SQL rápida mediante SimpleConnectionPool",
                this::probarEscalaMilUsuariosYPaginacionSql);
        casos.put("Módulo contable real en MySQL: resumen global, libro diario y 2 reportes financieros",
                this::probarModuloContableRealMysql);
        casos.put("Rollback ACID real en pago contable mantiene intacto el saldo pendiente en MySQL",
                this::probarRollbackAcidEnPagoContable);
        casos.put("Autenticación SHA-256, descifrado AES de CI y registro de log en MySQL",
                this::probarAutenticacionSha256AesYLog);
        casos.put("Histograma de calificaciones devuelve 5 intervalos ordenados con frecuencia > 0 y promedio > 0",
                this::probarHistogramaCalificacionesMysql);
        casos.put("CRUD UPDATE real en PRY-2026-005 con Rollback ACID deja intacto el título original",
                this::probarCrudUpdateProyectoConRollbackAcid);
        return casos;
    }

    public void probarDiagnosticoMotorMysql() {
        String infoBd = reporteService.obtenerDiagnosticoSistemaBd();
        AssertUtils.assertNotNull(infoBd, "La información del sistema de BD no debe ser nula.");
        AssertUtils.assertTrue(infoBd.contains("8.4"),
                "El diagnóstico debe confirmar MySQL 8.4. Valor obtenido: " + infoBd);
        AssertUtils.assertTrue(infoBd.contains("control_proyectos_academicos"),
                "El diagnóstico debe confirmar la BD control_proyectos_academicos. Valor obtenido: " + infoBd);
    }

    public void probarCatalogosCargados() {
        List<CatalogoItemDTO> carreras = catalogoService.listarCarreras();
        List<CatalogoItemDTO> modalidades = catalogoService.listarModalidades();
        List<AreaTematica> areas = catalogoService.listarAreasTematicas();

        AssertUtils.assertTrue(carreras.size() >= 6,
                "Deben existir al menos 6 carreras cargadas, encontradas: " + carreras.size());
        AssertUtils.assertEquals(4, modalidades.size(),
                "Deben existir exactamente 4 modalidades de graduación.");
        AssertUtils.assertEquals(12, areas.size(),
                "Deben existir exactamente 12 áreas temáticas en la jerarquía.");

        Set<Integer> niveles = areas.stream()
                .map(AreaTematica::getNivel)
                .collect(Collectors.toSet());
        AssertUtils.assertEquals(Set.of(1, 2, 3), niveles,
                "La jerarquía de áreas temáticas debe cubrir exactamente los niveles 1, 2 y 3.");

        boolean tieneRaiz = areas.stream().anyMatch(AreaTematica::esAreaRaiz);
        boolean tieneHijas = areas.stream().anyMatch(area -> !area.esAreaRaiz());
        AssertUtils.assertTrue(tieneRaiz, "Debe existir al menos un área temática raíz.");
        AssertUtils.assertTrue(tieneHijas, "Deben existir subáreas con área padre asignada.");
    }

    public void probarParticipantesPolimorficosDeProyectoSeed() {
        Optional<Proyecto> proyectoOpt = proyectoRepository.buscarPorCodigo(CODIGO_PROYECTO_SEED);
        AssertUtils.assertTrue(proyectoOpt.isPresent(),
                "El proyecto seed " + CODIGO_PROYECTO_SEED + " debe existir en MySQL.");

        int idProyecto = proyectoOpt.get().getId();
        List<Persona> participantes = participanteService.listarParticipantesDeProyecto(idProyecto);
        AssertUtils.assertTrue(participantes.size() >= 2,
                "El proyecto " + CODIGO_PROYECTO_SEED + " debe tener estudiantes y docentes asignados.");

        boolean contieneEstudiante = participantes.stream().anyMatch(Estudiante.class::isInstance);
        boolean contieneDocente = participantes.stream().anyMatch(Docente.class::isInstance);
        AssertUtils.assertTrue(contieneEstudiante,
                "La lista polimórfica List<Persona> debe incluir al menos un Estudiante.");
        AssertUtils.assertTrue(contieneDocente,
                "La lista polimórfica List<Persona> debe incluir al menos un Docente.");

        for (Persona participante : participantes) {
            AssertUtils.assertFalse(participante.getNombreCompleto().isBlank(),
                    "Cada participante debe tener nombre completo.");
            AssertUtils.assertFalse(participante.getResumenPerfil().isBlank(),
                    "Cada participante debe generar su resumen polimórfico.");
        }

        AssertUtils.assertTrue(entregaRepository.listarPorProyecto(idProyecto).size() > 0,
                "El proyecto seed debe tener entregas registradas en JdbcEntregaRepository.");
        AssertUtils.assertTrue(evaluacionRepository.listarPorProyecto(idProyecto).size() > 0,
                "El proyecto seed debe tener evaluaciones registradas en JdbcEvaluacionRepository.");
    }

    public void probarCuatroReportesComplejos() {
        List<GeneradorReporte> generadores = reporteService.listarGeneradores();
        AssertUtils.assertEquals(4, generadores.size(),
                "Deben estar configurados los 4 generadores de reportes complejos.");

        for (GeneradorReporte generador : generadores) {
            String[] columnas = generador.getColumnas();
            List<Object[]> filas = generador.generarFilas();
            String texto = generador.generarTexto();

            AssertUtils.assertTrue(columnas.length > 0,
                    "El reporte " + generador.getTitulo() + " debe definir columnas.");
            AssertUtils.assertTrue(filas.size() > 0,
                    "El reporte " + generador.getTitulo() + " debe devolver filas reales desde MySQL.");
            AssertUtils.assertEquals(columnas.length, filas.get(0).length,
                    "Las filas del reporte " + generador.getTitulo() + " deben coincidir con sus columnas.");
            AssertUtils.assertTrue(texto != null && texto.contains(generador.getTitulo()),
                    "El texto formateado debe incluir el título del reporte " + generador.getTitulo());
        }
    }

    public void probarRollbackTransaccionalRealMysql() {
        List<CatalogoItemDTO> carreras = catalogoRepository.listarCarreras();
        List<CatalogoItemDTO> modalidades = catalogoRepository.listarModalidades();
        List<AreaTematica> areas = catalogoRepository.listarAreasTematicas();

        AssertUtils.assertTrue(!carreras.isEmpty() && !modalidades.isEmpty() && !areas.isEmpty(),
                "Los catálogos base deben estar disponibles para la prueba de rollback.");

        int idCarrera = carreras.get(0).id();
        int idModalidad = modalidades.get(0).id();
        int idArea = areas.get(0).getId();

        AssertUtils.assertThrows(IllegalStateException.class,
                () -> transactionManager.ejecutarEnTransaccion(() -> {
                    Proyecto temporal = new Proyecto(
                            CODIGO_ROLLBACK_TEST,
                            "Proyecto temporal para verificación de ROLLBACK ACID",
                            "Registro que debe revertirse al finalizar la transacción fallida.",
                            idCarrera,
                            idModalidad,
                            idArea,
                            "2026-I",
                            LocalDate.of(2026, 3, 1),
                            LocalDate.of(2026, 11, 30));

                    Proyecto guardado = proyectoRepository.guardar(temporal);
                    AssertUtils.assertTrue(guardado.getId() > 0,
                            "Dentro de la transacción el proyecto debe recibir ID autogenerado.");
                    AssertUtils.assertTrue(
                            proyectoRepository.buscarPorCodigo(CODIGO_ROLLBACK_TEST).isPresent(),
                            "Dentro de la misma transacción el proyecto insertado debe ser visible.");

                    throw new IllegalStateException("Fallo simulado intencionalmente para forzar ROLLBACK.");
                }),
                "La transacción debe propagar la IllegalStateException simulada.");

        Optional<Proyecto> despuesDelRollback = proyectoRepository.buscarPorCodigo(CODIGO_ROLLBACK_TEST);
        AssertUtils.assertTrue(despuesDelRollback.isEmpty(),
                "Tras el ROLLBACK real en MySQL, el proyecto " + CODIGO_ROLLBACK_TEST + " no debe existir.");
    }

    public void probarEscalaMilUsuariosYPaginacionSql() {
        int totalUsuarios = participanteService.contarTotalUsuarios();
        AssertUtils.assertTrue(totalUsuarios >= MINIMO_USUARIOS_ESCALA,
                "La BD debe contar con al menos " + MINIMO_USUARIOS_ESCALA
                        + " usuarios registrados, encontrados: " + totalUsuarios);

        PaginaResultadoDTO<Estudiante> paginaEstudiantes = participanteService
                .listarEstudiantesPaginado("", 1, TAMANO_PAGINA_PRUEBA);
        AssertUtils.assertEquals(TAMANO_PAGINA_PRUEBA, paginaEstudiantes.items().size(),
                "La primera página de estudiantes debe devolver exactamente " + TAMANO_PAGINA_PRUEBA + " ítems.");
        AssertUtils.assertTrue(paginaEstudiantes.totalRegistros() >= MINIMO_ESTUDIANTES_ESCALA,
                "El total de estudiantes en MySQL debe ser >= " + MINIMO_ESTUDIANTES_ESCALA
                        + ", encontrado: " + paginaEstudiantes.totalRegistros());

        PaginaResultadoDTO<Proyecto> paginaProyectos = proyectoService
                .listarProyectosPaginado("", null, 1, TAMANO_PAGINA_PRUEBA);
        AssertUtils.assertEquals(TAMANO_PAGINA_PRUEBA, paginaProyectos.items().size(),
                "La primera página de proyectos debe devolver exactamente " + TAMANO_PAGINA_PRUEBA + " ítems.");
        AssertUtils.assertTrue(paginaProyectos.totalRegistros() >= MINIMO_PROYECTOS_ESCALA,
                "El total de proyectos en MySQL debe ser >= " + MINIMO_PROYECTOS_ESCALA
                        + ", encontrado: " + paginaProyectos.totalRegistros());

        AssertUtils.assertEquals(TAMANO_POOL_INTEGRACION, connectionPool.getTamanoMaximo(),
                "El pool JDBC debe operar con el tamaño máximo configurado.");
        AssertUtils.assertTrue(connectionPool.getConexionesDisponibles() > 0,
                "SimpleConnectionPool debe conservar conexiones reutilizables disponibles tras las consultas.");
    }

    public void probarModuloContableRealMysql() {
        ResumenFinancieroGlobalDTO resumenGlobal = contabilidadService.obtenerResumenFinancieroGlobal();
        AssertUtils.assertNotNull(resumenGlobal,
                "El resumen financiero global no debe ser nulo.");
        AssertUtils.assertTrue(resumenGlobal.totalRecaudado().compareTo(BigDecimal.ZERO) > 0,
                "El total recaudado en MySQL debe ser mayor que cero. Valor: " + resumenGlobal.totalRecaudado());
        AssertUtils.assertTrue(resumenGlobal.saldoPorCobrar().compareTo(BigDecimal.ZERO) > 0,
                "El saldo por cobrar en MySQL debe ser mayor que cero. Valor: " + resumenGlobal.saldoPorCobrar());

        List<MovimientoContable> libroDiario = contabilidadService.listarLibroDiario(LIMITE_LIBRO_DIARIO);
        AssertUtils.assertFalse(libroDiario.isEmpty(),
                "El libro diario en MySQL debe contener asientos contables registrados.");

        List<GeneradorReporte> reportesFinancieros = List.of(
                new ReporteEstadoCuenta(contabilidadRepository),
                new ReporteContableModalidad(contabilidadRepository));

        for (GeneradorReporte reporte : reportesFinancieros) {
            String[] columnas = reporte.getColumnas();
            List<Object[]> filas = reporte.generarFilas();
            String texto = reporte.generarTexto();

            AssertUtils.assertTrue(columnas.length > 0,
                    "El reporte financiero " + reporte.getTitulo() + " debe declarar columnas.");
            AssertUtils.assertTrue(filas.size() > 0,
                    "El reporte financiero " + reporte.getTitulo() + " debe devolver filas reales desde MySQL.");
            AssertUtils.assertEquals(columnas.length, filas.get(0).length,
                    "Las filas del reporte " + reporte.getTitulo() + " deben coincidir con sus columnas.");
            AssertUtils.assertTrue(texto != null && texto.contains(reporte.getTitulo()),
                    "El texto formateado debe incluir el título del reporte " + reporte.getTitulo());
        }
    }

    public void probarRollbackAcidEnPagoContable() {
        ObligacionPago obligacionObjetivo = buscarObligacionElegibleParaRollback();
        AssertUtils.assertNotNull(obligacionObjetivo,
                "Debe existir al menos una obligación PENDIENTE o PARCIAL con saldo >= Bs. "
                        + MONTO_PAGO_ROLLBACK.toPlainString() + " en MySQL.");

        int idObligacion = obligacionObjetivo.getId();
        BigDecimal saldoInicial = obligacionObjetivo.getSaldoPendiente();
        BigDecimal pagadoInicial = obligacionObjetivo.getMontoPagado();
        EstadoPago estadoInicial = obligacionObjetivo.getEstadoPago();

        AssertUtils.assertThrows(IllegalStateException.class,
                () -> transactionManager.ejecutarEnTransaccion(() -> {
                    PagoProyecto pagoTemporal = contabilidadService.registrarPago(
                            idObligacion,
                            MONTO_PAGO_ROLLBACK,
                            MetodoPago.EFECTIVO,
                            "Pago parcial temporal para verificar ROLLBACK ACID");
                    AssertUtils.assertTrue(pagoTemporal.getId() > 0,
                            "Dentro de la transacción el pago debe recibir ID autogenerado.");

                    ObligacionPago dentroTx = contabilidadRepository.buscarObligacionPorId(idObligacion)
                            .orElseThrow();
                    AssertUtils.assertEquals(
                            0,
                            dentroTx.getSaldoPendiente().compareTo(saldoInicial.subtract(MONTO_PAGO_ROLLBACK)),
                            "Dentro de la transacción el saldo pendiente debe reflejar el descuento temporal.");

                    throw new IllegalStateException("Fallo simulado intencionalmente para forzar ROLLBACK de pago.");
                }),
                "La transacción de pago debe propagar la IllegalStateException simulada.");

        ObligacionPago despuesDelRollback = contabilidadRepository.buscarObligacionPorId(idObligacion)
                .orElseThrow();
        AssertUtils.assertEquals(
                0,
                despuesDelRollback.getSaldoPendiente().compareTo(saldoInicial),
                "Tras el ROLLBACK ACID en MySQL, el saldo pendiente de la obligación #" + idObligacion
                        + " debe permanecer idéntico.");
        AssertUtils.assertEquals(
                0,
                despuesDelRollback.getMontoPagado().compareTo(pagadoInicial),
                "Tras el ROLLBACK ACID en MySQL, el monto pagado de la obligación #" + idObligacion
                        + " debe permanecer idéntico.");
        AssertUtils.assertEquals(
                estadoInicial,
                despuesDelRollback.getEstadoPago(),
                "Tras el ROLLBACK ACID en MySQL, el estado de la obligación #" + idObligacion
                        + " debe permanecer idéntico.");
    }

    public void probarAutenticacionSha256AesYLog() {
        UsuarioSistema autenticado = seguridadService.iniciarSesion(
                USUARIO_COORDINADOR, CONTRASENA_COORDINADOR);

        AssertUtils.assertNotNull(autenticado,
                "La autenticación del usuario coordinador con SHA-256 debe retornar un UsuarioSistema.");
        AssertUtils.assertEquals(USUARIO_COORDINADOR, autenticado.getUsername(),
                "El username autenticado debe ser coordinador.");
        AssertUtils.assertTrue(autenticado.isActivo(),
                "El usuario coordinador debe figurar activo.");
        AssertUtils.assertEquals(CI_DESCIFRADO_COORDINADOR, autenticado.getCiDescifrado(),
                "AES_DECRYPT en MySQL debe descifrar exactamente el CI 4500101-SC del coordinador.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> seguridadService.iniciarSesion(USUARIO_COORDINADOR, CONTRASENA_INCORRECTA),
                "Un intento con contraseña errónea debe fallar con ReglaNegocioException.");

        List<LogAccesoConsulta> logsRecientes = seguridadService.listarLogsRecientes(LIMITE_LOGS_SEGURIDAD);
        AssertUtils.assertFalse(logsRecientes.isEmpty(),
                "La bitácora log_acceso_consulta debe contener eventos recientes.");

        boolean contieneLoginOk = logsRecientes.stream()
                .anyMatch(log -> SeguridadService.EVENTO_LOGIN_OK.equals(log.getTipoEvento())
                        && USUARIO_COORDINADOR.equals(log.getUsuarioApp()));
        AssertUtils.assertTrue(contieneLoginOk,
                "Los últimos " + LIMITE_LOGS_SEGURIDAD
                        + " logs deben incluir el evento LOGIN_OK del usuario coordinador.");
    }

    public void probarHistogramaCalificacionesMysql() {
        Map<String, Integer> distribucion = reporteService.obtenerDistribucionNotasHistograma();
        AssertUtils.assertEquals(RANGOS_HISTOGRAMA_ESPERADOS, List.copyOf(distribucion.keySet()),
                "El histograma debe devolver exactamente los 5 intervalos ordenados: 0-50, 51-65, 66-80, 81-90, 91-100.");

        for (Map.Entry<String, Integer> intervalo : distribucion.entrySet()) {
            AssertUtils.assertTrue(intervalo.getValue() != null && intervalo.getValue() > 0,
                    "Cada intervalo del histograma debe tener frecuencia > 0. Rango '"
                            + intervalo.getKey() + "' obtuvo: " + intervalo.getValue());
        }

        BigDecimal promedioGeneral = reporteService.obtenerPromedioGeneralNotas();
        AssertUtils.assertNotNull(promedioGeneral,
                "El promedio general de calificaciones no debe ser nulo.");
        AssertUtils.assertTrue(promedioGeneral.compareTo(BigDecimal.ZERO) > 0,
                "El promedio general de notas finales en MySQL debe ser mayor a 0. Valor: " + promedioGeneral);
    }

    public void probarCrudUpdateProyectoConRollbackAcid() {
        Proyecto proyectoOriginal = proyectoRepository.buscarPorCodigo(CODIGO_PROYECTO_CRUD_UPDATE)
                .orElseThrow(() -> new AssertionError(
                        "El proyecto seed " + CODIGO_PROYECTO_CRUD_UPDATE + " debe existir en MySQL."));

        int idProyecto = proyectoOriginal.getId();
        String tituloOriginal = proyectoOriginal.getTitulo();

        AssertUtils.assertThrows(IllegalStateException.class,
                () -> transactionManager.ejecutarEnTransaccion(() -> {
                    Proyecto proyectoEditado = new Proyecto(
                            proyectoOriginal.getId(),
                            proyectoOriginal.getCodigoProyecto(),
                            TITULO_TEMPORAL_UPDATE_ROLLBACK,
                            proyectoOriginal.getDescripcion(),
                            proyectoOriginal.getIdCarrera(),
                            proyectoOriginal.getIdModalidad(),
                            proyectoOriginal.getIdArea(),
                            proyectoOriginal.getGestion(),
                            proyectoOriginal.getFechaInicio(),
                            proyectoOriginal.getFechaLimite(),
                            proyectoOriginal.getFechaDefensa(),
                            proyectoOriginal.getEstado(),
                            proyectoOriginal.getNotaFinal());

                    proyectoService.actualizarProyecto(proyectoEditado);

                    Proyecto dentroTx = proyectoRepository.buscarPorId(idProyecto).orElseThrow();
                    AssertUtils.assertEquals(TITULO_TEMPORAL_UPDATE_ROLLBACK, dentroTx.getTitulo(),
                            "Dentro de la transacción, el UPDATE debe reflejar el nuevo título en MySQL.");

                    throw new IllegalStateException("Fallo simulado intencionalmente para forzar ROLLBACK de UPDATE.");
                }),
                "La transacción de UPDATE debe propagar la IllegalStateException simulada.");

        Proyecto despuesDelRollback = proyectoRepository.buscarPorCodigo(CODIGO_PROYECTO_CRUD_UPDATE)
                .orElseThrow();
        AssertUtils.assertEquals(tituloOriginal, despuesDelRollback.getTitulo(),
                "Tras el ROLLBACK ACID en MySQL, el título original de " + CODIGO_PROYECTO_CRUD_UPDATE
                        + " debe permanecer intacto.");
    }

    private ObligacionPago buscarObligacionElegibleParaRollback() {
        List<EstadoPago> estadosElegibles = List.of(EstadoPago.PENDIENTE, EstadoPago.PARCIAL);
        for (EstadoPago estado : estadosElegibles) {
            PaginaResultadoDTO<ObligacionPago> pagina = contabilidadService
                    .listarObligacionesPaginado("", estado, 1, TAMANO_PAGINA_PRUEBA);
            for (ObligacionPago obligacion : pagina.items()) {
                if (obligacion.getSaldoPendiente().compareTo(MONTO_PAGO_ROLLBACK) >= 0) {
                    return obligacion;
                }
            }
        }
        return null;
    }
}
