package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.UsuarioSistema;
import edu.nur.proyectos.service.CatalogoService;
import edu.nur.proyectos.service.ContabilidadService;
import edu.nur.proyectos.service.EntregaService;
import edu.nur.proyectos.service.EvaluacionService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.service.SeguridadService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Ventana principal de escritorio del Sistema de Control de Proyectos Académicos (Universidad NUR).
 * Recibe los servicios de negocio por inyección de dependencias (DIP) y coordina las vistas por pestañas.
 */
public final class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String TITULO_VENTANA = "Universidad NUR — Sistema de Control de Proyectos Académicos";
    private static final int ANCHO_VENTANA = 1260;
    private static final int ALTO_VENTANA = 780;

    private final transient ParticipanteService participanteService;
    private final transient ReporteService reporteService;
    private final transient SeguridadService seguridadService;
    private final transient List<Runnable> actualizadoresPestanas;

    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JLabel lblSubtitulo = new JLabel(
            "Gestión Académica, Trámites de Titulación y Contabilidad | Cargando usuarios activos...");
    private final JLabel lblEstadoBd = new JLabel("Conectando con base de datos...");
    private final JLabel lblSesion = new JLabel();

    public MainFrame(ProyectoService proyectoService,
                     ContabilidadService contabilidadService,
                     ParticipanteService participanteService,
                     CatalogoService catalogoService,
                     EntregaService entregaService,
                     EvaluacionService evaluacionService,
                     ReporteService reporteService) {
        this(proyectoService, contabilidadService, participanteService, catalogoService,
                entregaService, evaluacionService, reporteService, null);
    }

    public MainFrame(ProyectoService proyectoService,
                     ContabilidadService contabilidadService,
                     ParticipanteService participanteService,
                     CatalogoService catalogoService,
                     EntregaService entregaService,
                     EvaluacionService evaluacionService,
                     ReporteService reporteService,
                     SeguridadService seguridadService) {
        Objects.requireNonNull(proyectoService, "El servicio de proyectos es obligatorio.");
        Objects.requireNonNull(contabilidadService, "El servicio de contabilidad es obligatorio.");
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");
        Objects.requireNonNull(catalogoService, "El servicio de catálogos es obligatorio.");
        Objects.requireNonNull(entregaService, "El servicio de entregas es obligatorio.");
        Objects.requireNonNull(evaluacionService, "El servicio de evaluaciones es obligatorio.");
        this.reporteService = Objects.requireNonNull(
                reporteService, "El servicio de reportes es obligatorio.");
        this.seguridadService = seguridadService;

        ProyectosPanel proyectosPanel = new ProyectosPanel(
                proyectoService, participanteService, catalogoService, seguridadService);
        ContabilidadPanel contabilidadPanel = new ContabilidadPanel(
                contabilidadService, proyectoService, participanteService);
        ParticipantesPanel participantesPanel = new ParticipantesPanel(
                participanteService, catalogoService, seguridadService);
        EntregasEvaluacionesPanel entregasEvaluacionesPanel = new EntregasEvaluacionesPanel(
                proyectoService, participanteService, entregaService, evaluacionService);
        ReportesPanel reportesPanel = new ReportesPanel(reporteService, seguridadService);

        this.actualizadoresPestanas = List.of(
                reportesPanel::cargarDatos,
                proyectosPanel::cargarDatos,
                contabilidadPanel::cargarDatos,
                participantesPanel::cargarDatos,
                entregasEvaluacionesPanel::cargarDatos);

        configurarVentana(
                proyectosPanel,
                contabilidadPanel,
                participantesPanel,
                entregasEvaluacionesPanel,
                reportesPanel);
        actualizarBarraEstadoBd();
        refrescarPestanaActiva();
    }

    private void configurarVentana(ProyectosPanel proyectosPanel,
                                   ContabilidadPanel contabilidadPanel,
                                   ParticipantesPanel participantesPanel,
                                   EntregasEvaluacionesPanel entregasEvaluacionesPanel,
                                   ReportesPanel reportesPanel) {
        setTitle(TITULO_VENTANA);
        setSize(ANCHO_VENTANA, ALTO_VENTANA);
        setMinimumSize(new Dimension(1040, 660));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(UiTheme.COLOR_FONDO);

        raiz.add(crearEncabezadoInstitucional(), BorderLayout.NORTH);

        tabbedPane.setFont(UiTheme.FUENTE_NEGRITA);
        tabbedPane.setBackground(UiTheme.COLOR_FONDO);
        tabbedPane.setForeground(UiTheme.COLOR_PRIMARIO);
        tabbedPane.addTab("Reportes", reportesPanel);
        tabbedPane.addTab("Proyectos", proyectosPanel);
        tabbedPane.addTab("Contabilidad y Titulación", contabilidadPanel);
        tabbedPane.addTab("Participantes", participantesPanel);
        tabbedPane.addTab("Entregas y Evaluaciones", entregasEvaluacionesPanel);
        tabbedPane.addChangeListener(e -> {
            refrescarPestanaActiva();
            actualizarBarraEstadoBd();
        });

        raiz.add(tabbedPane, BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);

        setContentPane(raiz);
    }

    private JPanel crearEncabezadoInstitucional() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(UiTheme.COLOR_PRIMARIO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBackground(UiTheme.COLOR_PRIMARIO);

        JLabel lblTitulo = new JLabel("UNIVERSIDAD NUR — Sistema de Control de Proyectos Académicos");
        lblTitulo.setFont(UiTheme.FUENTE_TITULO_APP);
        lblTitulo.setForeground(Color.WHITE);

        lblSubtitulo.setFont(UiTheme.FUENTE_SUBTITULO_APP);
        lblSubtitulo.setForeground(new Color(0xCB, 0xD5, 0xE0));

        textos.add(lblTitulo);
        textos.add(lblSubtitulo);
        encabezado.add(textos, BorderLayout.WEST);

        return encabezado;
    }

    private JPanel crearBarraEstado() {
        JPanel barraEstado = new JPanel(new BorderLayout());
        barraEstado.setBackground(UiTheme.COLOR_SUPERFICIE);
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.COLOR_BORDE),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        lblEstadoBd.setFont(UiTheme.FUENTE_NORMAL);
        lblEstadoBd.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        barraEstado.add(lblEstadoBd, BorderLayout.WEST);

        lblSesion.setFont(UiTheme.FUENTE_NEGRITA);
        lblSesion.setForeground(UiTheme.COLOR_PRIMARIO);
        lblSesion.setText(construirTextoSesion() + "  |  Facultad de Ingeniería — Universidad NUR");
        barraEstado.add(lblSesion, BorderLayout.EAST);

        return barraEstado;
    }

    private String construirTextoSesion() {
        UsuarioSistema usuario = seguridadService != null ? seguridadService.getUsuarioActual() : null;
        if (usuario == null) {
            return "Sesión: sistema [INVITADO]";
        }
        return "Sesión: " + usuario.getUsername() + " [" + usuario.getRolSistema() + "]";
    }

    private void refrescarPestanaActiva() {
        int indice = tabbedPane.getSelectedIndex();
        if (indice >= 0 && indice < actualizadoresPestanas.size()) {
            actualizadoresPestanas.get(indice).run();
        }
    }

    private void actualizarBarraEstadoBd() {
        try {
            String diagnostico = reporteService.obtenerDiagnosticoSistemaBd();
            int totalUsuarios = participanteService.contarTotalUsuarios();
            String textoUsuarios = String.format(Locale.US, "%,d usuarios activos", totalUsuarios);
            lblSubtitulo.setText(
                    "Gestión Académica, Contabilidad y Trámites de Titulación | " + textoUsuarios);
            lblEstadoBd.setText("Estado BD: " + diagnostico + " | " + textoUsuarios);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            lblEstadoBd.setText("Estado BD: No disponible (" + ex.getMessage() + ")");
        }
    }
}
