package edu.nur.proyectos;

import edu.nur.proyectos.config.DatabaseConfig;
import edu.nur.proyectos.config.SimpleConnectionPool;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.model.dto.EstadoCuentaProyectoDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.repository.jdbc.JdbcContabilidadRepository;
import edu.nur.proyectos.repository.jdbc.JdbcDocenteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcEstudianteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcProyectoRepository;
import edu.nur.proyectos.repository.jdbc.JdbcReporteRepository;
import edu.nur.proyectos.repository.jdbc.JdbcTransactionManager;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.service.reporte.ReporteCalificaciones;
import edu.nur.proyectos.service.reporte.ReporteFechasEntregas;
import edu.nur.proyectos.service.reporte.ReporteTrazabilidad;
import edu.nur.proyectos.service.reporte.ReporteTutores;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Benchmark real de rendimiento y concurrencia contra MySQL 8.4 ({@code mysql_container})
 * sobre el volumen completo de >= 1,000 usuarios utilizando {@link SimpleConnectionPool}.
 */
public final class BenchmarkRendimiento {

    private static final int TAMANO_POOL = 10;
    private static final int TAMANO_PAGINA = 25;
    private static final String FILTRO_ESTUDIANTES = "M";
    private static final int ITERACIONES_PAGINACION = 20;
    private static final int ITERACIONES_VISTAS_CONTABLES = 15;
    private static final int ITERACIONES_ESTADISTICAS = 15;
    private static final int LIMITE_ESTADO_CUENTA = 100;
    private static final int LIMITE_TOP_TUTORES = 10;
    private static final int HILOS_CONCURRENCIA = 10;
    private static final int CONSULTAS_POR_HILO = 5;
    private static final double NANOSEGUNDOS_POR_MILISEGUNDO = 1_000_000.0;

    private BenchmarkRendimiento() {
    }

    public static void main(String[] args) {
        DatabaseConfig config = DatabaseConfig.cargarPorDefecto();

        System.out.println("============================================================================");
        System.out.println("  BENCHMARK REAL DE RENDIMIENTO Y CONCURRENCIA - MYSQL 8.4 (NUR)");
        System.out.println("============================================================================");

        try (SimpleConnectionPool pool = new SimpleConnectionPool(config, TAMANO_POOL)) {
            JdbcTransactionManager txManager = new JdbcTransactionManager(pool);
            JdbcEstudianteRepository estudianteRepo = new JdbcEstudianteRepository(txManager);
            JdbcDocenteRepository docenteRepo = new JdbcDocenteRepository(txManager);
            JdbcProyectoRepository proyectoRepo = new JdbcProyectoRepository(txManager);
            JdbcContabilidadRepository contabilidadRepo = new JdbcContabilidadRepository(txManager);
            JdbcReporteRepository reporteRepo = new JdbcReporteRepository(txManager);

            ParticipanteService participanteService = new ParticipanteService(estudianteRepo, docenteRepo);
            ProyectoService proyectoService = new ProyectoService(proyectoRepo, estudianteRepo, docenteRepo, txManager);
            ReporteService reporteService = new ReporteService(
                    List.of(
                            new ReporteCalificaciones(reporteRepo),
                            new ReporteTutores(reporteRepo),
                            new ReporteFechasEntregas(reporteRepo),
                            new ReporteTrazabilidad(reporteRepo)),
                    reporteRepo,
                    contabilidadRepo);

            imprimirContextoVolumen(participanteService, proyectoService, pool);

            // 1. Búsqueda paginada de estudiantes (LIMIT 25 OFFSET 0 con filtro "M", 20 iteraciones)
            AtomicInteger totalFiltrados = new AtomicInteger(0);
            EstadisticasLatencia statsPaginacion = medirIteraciones(ITERACIONES_PAGINACION, () -> {
                PaginaResultadoDTO<Estudiante> pagina = participanteService
                        .listarEstudiantesPaginado(FILTRO_ESTUDIANTES, 1, TAMANO_PAGINA);
                totalFiltrados.set(pagina.totalRegistros());
            });
            imprimirMetricaLatencia(
                    "1. Búsqueda paginada estudiantes (LIMIT 25 OFFSET 0, filtro='M')",
                    statsPaginacion,
                    "Coincidencias totales: " + totalFiltrados.get());

            // 2. Consulta de vistas contables (vw_estado_cuenta_proyectos + vw_resumen_contable_modalidad, 15 iteraciones)
            AtomicInteger filasEstadoCuenta = new AtomicInteger(0);
            AtomicInteger filasResumenModalidad = new AtomicInteger(0);
            EstadisticasLatencia statsContables = medirIteraciones(ITERACIONES_VISTAS_CONTABLES, () -> {
                List<EstadoCuentaProyectoDTO> estados = contabilidadRepo
                        .obtenerEstadoCuentaProyectos(LIMITE_ESTADO_CUENTA);
                List<ResumenContableModalidadDTO> resumen = contabilidadRepo
                        .obtenerResumenContablePorModalidad();
                filasEstadoCuenta.set(estados.size());
                filasResumenModalidad.set(resumen.size());
            });
            imprimirMetricaLatencia(
                    "2. Vistas contables (vw_estado_cuenta_proyectos + vw_resumen_contable_modalidad)",
                    statsContables,
                    String.format("Filas: %d estado cuenta / %d modalidades",
                            filasEstadoCuenta.get(), filasResumenModalidad.get()));

            // 3. Consulta de Histograma + Estados + Top Tutores (15 iteraciones)
            AtomicInteger rangosHistograma = new AtomicInteger(0);
            AtomicInteger estadosDetectados = new AtomicInteger(0);
            AtomicInteger tutoresTop = new AtomicInteger(0);
            EstadisticasLatencia statsAnaliticas = medirIteraciones(ITERACIONES_ESTADISTICAS, () -> {
                Map<String, Integer> histograma = reporteService.obtenerDistribucionNotasHistograma();
                Map<String, Integer> estados = reporteService.obtenerProyectosPorEstado();
                List<CargaTutorDTO> topTutores = reporteService.obtenerTopDocentesPorCarga(LIMITE_TOP_TUTORES);
                rangosHistograma.set(histograma.size());
                estadosDetectados.set(estados.size());
                tutoresTop.set(topTutores.size());
            });
            imprimirMetricaLatencia(
                    "3. Analítica agregada (Histograma + Proyectos por Estado + Top Tutores)",
                    statsAnaliticas,
                    String.format("Series: %d rangos / %d estados / %d top tutores",
                            rangosHistograma.get(), estadosDetectados.get(), tutoresTop.get()));

            // 4. Prueba de concurrencia: 10 hilos simultáneos x 5 consultas = 50 consultas paralelas
            ResultadoConcurrencia concurrencia = ejecutarPruebaConcurrencia(
                    participanteService, proyectoService, contabilidadRepo, reporteService);
            imprimirResultadoConcurrencia(concurrencia, pool);

            System.out.println("============================================================================");
            System.out.println("  Benchmark completado y SimpleConnectionPool listo para cierre limpio.");
            System.out.println("============================================================================");

            if (concurrencia.errores() > 0) {
                System.exit(1);
            }
        }
    }

    private static void imprimirContextoVolumen(ParticipanteService participanteService,
                                                ProyectoService proyectoService,
                                                SimpleConnectionPool pool) {
        int totalUsuarios = participanteService.contarTotalUsuarios();
        int totalProyectos = proyectoService.contarTotalProyectos();
        System.out.printf(Locale.US,
                "  Volumen BD: %d usuarios totales | %d proyectos | Pool máx: %d conexiones%n",
                totalUsuarios, totalProyectos, pool.getTamanoMaximo());
        System.out.println("----------------------------------------------------------------------------");
    }

    private static EstadisticasLatencia medirIteraciones(int iteraciones, Runnable consulta) {
        double[] muestrasMs = new double[iteraciones];
        double suma = 0.0;
        for (int i = 0; i < iteraciones; i++) {
            long inicioNs = System.nanoTime();
            consulta.run();
            double duracionMs = (System.nanoTime() - inicioNs) / NANOSEGUNDOS_POR_MILISEGUNDO;
            muestrasMs[i] = duracionMs;
            suma += duracionMs;
        }
        double[] ordenadas = Arrays.copyOf(muestrasMs, muestrasMs.length);
        Arrays.sort(ordenadas);
        int indiceP95 = Math.max(0, Math.min(ordenadas.length - 1, (int) Math.ceil(0.95 * ordenadas.length) - 1));
        return new EstadisticasLatencia(
                ordenadas[0],
                suma / iteraciones,
                ordenadas[indiceP95],
                ordenadas[ordenadas.length - 1],
                iteraciones);
    }

    private static ResultadoConcurrencia ejecutarPruebaConcurrencia(
            ParticipanteService participanteService,
            ProyectoService proyectoService,
            JdbcContabilidadRepository contabilidadRepo,
            ReporteService reporteService) {

        ExecutorService executor = Executors.newFixedThreadPool(HILOS_CONCURRENCIA);
        CountDownLatch hilosListos = new CountDownLatch(HILOS_CONCURRENCIA);
        CountDownLatch senalInicio = new CountDownLatch(1);
        AtomicInteger consultasExitosas = new AtomicInteger(0);
        AtomicInteger errores = new AtomicInteger(0);
        List<Future<?>> futuros = new ArrayList<>(HILOS_CONCURRENCIA);

        try {
            for (int hilo = 0; hilo < HILOS_CONCURRENCIA; hilo++) {
                final int indiceHilo = hilo;
                futuros.add(executor.submit(() -> {
                    hilosListos.countDown();
                    try {
                        senalInicio.await();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        errores.incrementAndGet();
                        return;
                    }
                    for (int paso = 0; paso < CONSULTAS_POR_HILO; paso++) {
                        try {
                            ejecutarConsultaMixta(
                                    (indiceHilo + paso) % 5,
                                    participanteService,
                                    proyectoService,
                                    contabilidadRepo,
                                    reporteService);
                            consultasExitosas.incrementAndGet();
                        } catch (RuntimeException ex) {
                            errores.incrementAndGet();
                            System.err.printf("[ERROR][Hilo %d, consulta %d] %s%n",
                                    indiceHilo + 1, paso + 1, ex.getMessage());
                        }
                    }
                }));
            }

            hilosListos.await();
            long inicioNs = System.nanoTime();
            senalInicio.countDown();

            for (Future<?> futuro : futuros) {
                futuro.get();
            }
            double tiempoTotalMs = (System.nanoTime() - inicioNs) / NANOSEGUNDOS_POR_MILISEGUNDO;
            int totalEjecutadas = consultasExitosas.get();
            double throughput = tiempoTotalMs > 0.0 ? (totalEjecutadas * 1000.0) / tiempoTotalMs : 0.0;
            return new ResultadoConcurrencia(
                    HILOS_CONCURRENCIA,
                    HILOS_CONCURRENCIA * CONSULTAS_POR_HILO,
                    totalEjecutadas,
                    errores.get(),
                    tiempoTotalMs,
                    throughput);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Prueba de concurrencia interrumpida.", ex);
        } catch (ExecutionException ex) {
            throw new IllegalStateException("Error inesperado ejecutando hilos concurrentes.", ex.getCause());
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException ex) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void ejecutarConsultaMixta(int selector,
                                              ParticipanteService participanteService,
                                              ProyectoService proyectoService,
                                              JdbcContabilidadRepository contabilidadRepo,
                                              ReporteService reporteService) {
        switch (selector) {
            case 0 -> participanteService.listarEstudiantesPaginado(FILTRO_ESTUDIANTES, 1, TAMANO_PAGINA);
            case 1 -> proyectoService.listarProyectosPaginado("", null, 1, TAMANO_PAGINA);
            case 2 -> contabilidadRepo.obtenerResumenContablePorModalidad();
            case 3 -> reporteService.obtenerDistribucionNotasHistograma();
            default -> reporteService.obtenerProyectosPorEstado();
        }
    }

    private static void imprimirMetricaLatencia(String titulo, EstadisticasLatencia stats, String detalle) {
        System.out.println();
        System.out.println(titulo);
        System.out.printf(Locale.US,
                "  Iteraciones: %d | min: %.2f ms | prom: %.2f ms | p95: %.2f ms | max: %.2f ms%n",
                stats.iteraciones(), stats.minMs(), stats.promedioMs(), stats.p95Ms(), stats.maxMs());
        System.out.println("  " + detalle);
    }

    private static void imprimirResultadoConcurrencia(ResultadoConcurrencia resultado, SimpleConnectionPool pool) {
        System.out.println();
        System.out.printf("4. Prueba de Concurrencia (%d hilos simultáneos x %d consultas = %d paralelas)%n",
                resultado.hilos(), CONSULTAS_POR_HILO, resultado.consultasPlanificadas());
        System.out.printf(Locale.US,
                "  Tiempo total: %.2f ms | Throughput: %.2f consultas/seg | Completadas: %d | Errores: %d%n",
                resultado.tiempoTotalMs(), resultado.throughputConsultasPorSeg(),
                resultado.consultasCompletadas(), resultado.errores());
        System.out.printf("  Estado del pool tras carga: %d/%d conexiones disponibles para reutilización%n",
                pool.getConexionesDisponibles(), pool.getTamanoMaximo());
    }

    private record EstadisticasLatencia(
            double minMs,
            double promedioMs,
            double p95Ms,
            double maxMs,
            int iteraciones) {
    }

    private record ResultadoConcurrencia(
            int hilos,
            int consultasPlanificadas,
            int consultasCompletadas,
            int errores,
            double tiempoTotalMs,
            double throughputConsultasPorSeg) {
    }
}
