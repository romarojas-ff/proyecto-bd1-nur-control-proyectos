package edu.nur.proyectos;

import edu.nur.proyectos.config.ConnectionProvider;
import edu.nur.proyectos.config.DatabaseConfig;
import edu.nur.proyectos.config.SimpleConnectionPool;
import edu.nur.proyectos.repository.CatalogoRepository;
import edu.nur.proyectos.repository.ContabilidadRepository;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EntregaRepository;
import edu.nur.proyectos.repository.EstudianteRepository;
import edu.nur.proyectos.repository.EvaluacionRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.ReporteRepository;
import edu.nur.proyectos.repository.SeguridadRepository;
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
import edu.nur.proyectos.service.EntregaService;
import edu.nur.proyectos.service.EvaluacionService;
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
import edu.nur.proyectos.ui.LoginDialog;
import edu.nur.proyectos.ui.MainFrame;
import edu.nur.proyectos.ui.UiTheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Punto de entrada y Composition Root del Sistema de Control de Proyectos Académicos
 * (Universidad NUR — Base de Datos I).
 *
 * <p>Ensambla todas las dependencias respetando el Principio de Inversión de Dependencias (DIP),
 * configura el pool de conexiones JDBC e inicia la interfaz gráfica de escritorio en Java Swing.</p>
 */
public final class App {

    private static final int TAMANO_POOL_CONEXIONES = 10;

    private App() {
    }

    public static void main(String[] args) {
        UiTheme.aplicarLookAndFeel();
        SwingUtilities.invokeLater(App::iniciarInterfazEscritorio);
    }

    private static void iniciarInterfazEscritorio() {
        try {
            DatabaseConfig config = DatabaseConfig.cargarPorDefecto();
            SimpleConnectionPool connectionPool = new SimpleConnectionPool(config, TAMANO_POOL_CONEXIONES);
            Runtime.getRuntime().addShutdownHook(
                    new Thread(connectionPool::cerrarPool, "nur-connection-pool-shutdown"));

            ConnectionProvider connectionProvider = connectionPool;
            JdbcTransactionManager transactionManager = new JdbcTransactionManager(connectionProvider);

            CatalogoRepository catalogoRepository = new JdbcCatalogoRepository(transactionManager);
            EstudianteRepository estudianteRepository = new JdbcEstudianteRepository(transactionManager);
            DocenteRepository docenteRepository = new JdbcDocenteRepository(transactionManager);
            ProyectoRepository proyectoRepository = new JdbcProyectoRepository(transactionManager);
            EntregaRepository entregaRepository = new JdbcEntregaRepository(transactionManager);
            EvaluacionRepository evaluacionRepository = new JdbcEvaluacionRepository(transactionManager);
            ReporteRepository reporteRepository = new JdbcReporteRepository(transactionManager);
            ContabilidadRepository contabilidadRepository = new JdbcContabilidadRepository(transactionManager);
            SeguridadRepository seguridadRepository = new JdbcSeguridadRepository(transactionManager);

            SeguridadService seguridadService = new SeguridadService(seguridadRepository);
            CatalogoService catalogoService = new CatalogoService(catalogoRepository);
            ParticipanteService participanteService = new ParticipanteService(
                    estudianteRepository, docenteRepository);
            ContabilidadService contabilidadService = new ContabilidadService(
                    contabilidadRepository, proyectoRepository, docenteRepository, transactionManager);
            ProyectoService proyectoService = new ProyectoService(
                    proyectoRepository,
                    estudianteRepository,
                    docenteRepository,
                    transactionManager,
                    contabilidadService);
            EntregaService entregaService = new EntregaService(entregaRepository, proyectoRepository);
            EvaluacionService evaluacionService = new EvaluacionService(
                    evaluacionRepository, entregaRepository, docenteRepository, proyectoRepository, transactionManager);

            List<GeneradorReporte> generadores = List.of(
                    new ReporteCalificaciones(reporteRepository),
                    new ReporteTutores(reporteRepository),
                    new ReporteFechasEntregas(reporteRepository),
                    new ReporteTrazabilidad(reporteRepository),
                    new ReporteEstadoCuenta(contabilidadRepository),
                    new ReporteContableModalidad(contabilidadRepository)
            );
            ReporteService reporteService = new ReporteService(
                    generadores, reporteRepository, contabilidadRepository);

            LoginDialog loginDialog = new LoginDialog(null, seguridadService);
            loginDialog.setVisible(true);
            if (!loginDialog.isAutenticado()) {
                connectionPool.cerrarPool();
                return;
            }

            MainFrame ventanaPrincipal = new MainFrame(
                    proyectoService,
                    contabilidadService,
                    participanteService,
                    catalogoService,
                    entregaService,
                    evaluacionService,
                    reporteService,
                    seguridadService
            );
            ventanaPrincipal.setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo iniciar la aplicación:\n" + ex.getMessage()
                            + "\n\nVerifique que MySQL esté activo y que resources/db.properties esté configurado.",
                    "Error de Inicio — Sistema de Proyectos Académicos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
