package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.service.SeguridadService;
import edu.nur.proyectos.service.reporte.GeneradorReporte;
import edu.nur.proyectos.ui.graficos.PanelGraficosEstadisticos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.List;
import java.util.Objects;

/**
 * Panel dinámico de reportes gerenciales y operativos que consume polimórficamente
 * las implementaciones de {@link GeneradorReporte} (cumpliendo OCP y LSP).
 */
public final class ReportesPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LIMITE_LOGS_CONSULTA = 100;
    private static final long NANOSEGUNDOS_POR_MILISEGUNDO = 1_000_000L;
    private static final String[] COLUMNAS_VACIAS = {"Seleccione un reporte para visualizar resultados"};
    private static final String[] COLUMNAS_LOGS = {
            "ID", "Fecha/Hora", "Usuario", "Tipo Evento", "Módulo", "Detalle", "Duración ms"
    };

    private final transient ReporteService reporteService;
    private final transient SeguridadService seguridadService;

    private final JComboBox<GeneradorReporte> cmbGeneradores = new JComboBox<>();
    private final JLabel lblDescripcion = new JLabel(" ");
    private final JTable tablaReporte = new JTable();
    private final JLabel lblResumen = new JLabel("Registros generados: 0");
    private final JTabbedPane subPestanas = new JTabbedPane();
    private final PanelGraficosEstadisticos panelGraficos;

    public ReportesPanel(ReporteService reporteService) {
        this(reporteService, null);
    }

    public ReportesPanel(ReporteService reporteService, SeguridadService seguridadService) {
        this.reporteService = Objects.requireNonNull(
                reporteService, "El servicio de reportes es obligatorio.");
        this.seguridadService = seguridadService;
        this.panelGraficos = new PanelGraficosEstadisticos(this.reporteService);

        configurarInterfaz();
        cargarGeneradoresDisponibles();
    }

    public void cargarDatos() {
        generarReporteSeleccionado();
        panelGraficos.cargarDatos();
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(UiTheme.crearTituloPanel("Reportes Gerenciales y Gráficos Estadísticos"), BorderLayout.NORTH);

        // Subpestaña 1: Tablas de Reportes (6 reportes polimórficos)
        JPanel panelTablas = new JPanel(new BorderLayout(8, 8));
        panelTablas.setBackground(UiTheme.COLOR_FONDO);
        panelTablas.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        panelTablas.add(crearPanelControlesTabla(), BorderLayout.NORTH);

        tablaReporte.setModel(UiTheme.crearModeloNoEditable(COLUMNAS_VACIAS));
        UiTheme.estilizarTabla(tablaReporte);
        tablaReporte.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        panelTablas.add(UiTheme.crearScrollConBorde(tablaReporte), BorderLayout.CENTER);

        lblResumen.setFont(UiTheme.FUENTE_NORMAL);
        lblResumen.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        panelTablas.add(lblResumen, BorderLayout.SOUTH);

        subPestanas.setFont(UiTheme.FUENTE_NEGRITA);
        subPestanas.addTab("Tablas de Reportes (6)", panelTablas);
        subPestanas.addTab("Gráficos Estadísticos (4: Torta, Barras, Histograma)", panelGraficos);
        subPestanas.addChangeListener(e -> {
            if (subPestanas.getSelectedIndex() == 1) {
                panelGraficos.cargarDatos();
            }
        });

        add(subPestanas, BorderLayout.CENTER);
    }

    private JPanel crearPanelControlesTabla() {
        JPanel contenedor = new JPanel(new BorderLayout(6, 6));
        contenedor.setBackground(UiTheme.COLOR_FONDO);

        JPanel barra = UiTheme.crearBarraAcciones();

        JLabel lblReporte = new JLabel("Reporte:");
        lblReporte.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblReporte);

        cmbGeneradores.setPreferredSize(new Dimension(340, 30));
        cmbGeneradores.setRenderer(UiTheme.crearRendererTexto(
                GeneradorReporte::getTitulo,
                "(Sin reportes configurados)"));
        cmbGeneradores.addActionListener(e -> actualizarDescripcionSeleccionada());
        barra.add(cmbGeneradores);

        JButton btnGenerar = UiTheme.crearBotonPrimario("Generar Reporte");
        btnGenerar.addActionListener(e -> generarReporteSeleccionado());
        barra.add(btnGenerar);

        JButton btnGraficos = UiTheme.crearBotonSecundario("Ver Gráficos");
        btnGraficos.addActionListener(e -> subPestanas.setSelectedIndex(1));
        barra.add(btnGraficos);

        JButton btnTexto = UiTheme.crearBotonSecundario("Ver Formato Texto");
        btnTexto.addActionListener(e -> mostrarFormatoTexto());
        barra.add(btnTexto);

        JButton btnDiagnostico = UiTheme.crearBotonSecundario("Diagnóstico BD");
        btnDiagnostico.addActionListener(e -> mostrarDiagnosticoBd());
        barra.add(btnDiagnostico);

        JButton btnLogs = UiTheme.crearBotonSecundario("Logs de Acceso y Consultas");
        btnLogs.addActionListener(e -> mostrarLogsAccesoConsultas());
        barra.add(btnLogs);

        contenedor.add(barra, BorderLayout.CENTER);

        lblDescripcion.setFont(UiTheme.FUENTE_NORMAL);
        lblDescripcion.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        lblDescripcion.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        lblDescripcion.setOpaque(true);
        lblDescripcion.setBackground(UiTheme.COLOR_SUPERFICIE);
        contenedor.add(lblDescripcion, BorderLayout.SOUTH);

        return contenedor;
    }

    private void cargarGeneradoresDisponibles() {
        cmbGeneradores.removeAllItems();
        for (GeneradorReporte generador : reporteService.listarGeneradores()) {
            cmbGeneradores.addItem(generador);
        }
        actualizarDescripcionSeleccionada();
    }

    private void actualizarDescripcionSeleccionada() {
        GeneradorReporte generador = (GeneradorReporte) cmbGeneradores.getSelectedItem();
        if (generador == null) {
            lblDescripcion.setText("No existen generadores de reportes disponibles.");
            return;
        }
        lblDescripcion.setText(generador.getDescripcion());
    }

    private void generarReporteSeleccionado() {
        GeneradorReporte generador = (GeneradorReporte) cmbGeneradores.getSelectedItem();
        if (generador == null) {
            UiTheme.mostrarAdvertencia(this, "No hay ningún reporte seleccionado.");
            return;
        }
        try {
            actualizarDescripcionSeleccionada();
            long inicioNs = System.nanoTime();
            String[] columnas = generador.getColumnas();
            List<Object[]> filas = generador.generarFilas();
            int duracionMs = calcularDuracionMs(inicioNs);

            DefaultTableModel modelo = UiTheme.crearModeloNoEditable(columnas);
            for (Object[] fila : filas) {
                modelo.addRow(normalizarFila(fila, columnas.length));
            }
            tablaReporte.setModel(modelo);
            ajustarAnchosDinamicos(columnas);
            lblResumen.setText(generador.getTitulo()
                    + " — Registros generados: " + filas.size()
                    + " (" + duracionMs + " ms)");

            if (seguridadService != null) {
                seguridadService.registrarConsulta(
                        "Reportes",
                        "Generación de " + generador.getTitulo(),
                        duracionMs);
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al generar reporte", ex);
        }
    }

    private void mostrarFormatoTexto() {
        GeneradorReporte generador = (GeneradorReporte) cmbGeneradores.getSelectedItem();
        if (generador == null) {
            UiTheme.mostrarAdvertencia(this, "Seleccione un reporte para visualizar en formato texto.");
            return;
        }
        try {
            String contenidoTexto = generador.generarTexto();
            abrirDialogoTexto(generador.getTitulo(), contenidoTexto);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al generar texto del reporte", ex);
        }
    }

    private void abrirDialogoTexto(String titulo, String contenidoTexto) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Vista de Texto — " + titulo, JDialog.ModalityType.APPLICATION_MODAL);

        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        contenedor.add(UiTheme.crearTituloPanel(titulo), BorderLayout.NORTH);

        JTextArea areaTexto = new JTextArea(contenidoTexto);
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaTexto.setForeground(UiTheme.COLOR_TEXTO);
        areaTexto.setBackground(UiTheme.COLOR_SUPERFICIE);
        areaTexto.setCaretPosition(0);

        JScrollPane scroll = UiTheme.crearScrollConBorde(areaTexto);
        contenedor.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pie.setBackground(UiTheme.COLOR_FONDO);
        JButton btnCerrar = UiTheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        pie.add(btnCerrar);
        contenedor.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenedor);
        dialogo.setSize(new Dimension(920, 540));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void mostrarLogsAccesoConsultas() {
        if (seguridadService == null) {
            UiTheme.mostrarAdvertencia(this, "El servicio de seguridad y logs no está configurado.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Logs de Acceso y Consultas", JDialog.ModalityType.APPLICATION_MODAL);

        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        contenedor.add(
                UiTheme.crearTituloPanel("Bitácora de Accesos, Consultas y Operaciones CRUD (Últimos "
                        + LIMITE_LOGS_CONSULTA + ")"),
                BorderLayout.NORTH);

        DefaultTableModel modeloLogs = UiTheme.crearModeloNoEditable(COLUMNAS_LOGS);
        JTable tablaLogs = new JTable(modeloLogs);
        UiTheme.estilizarTabla(tablaLogs);
        tablaLogs.getColumnModel().getColumn(0).setPreferredWidth(55);
        tablaLogs.getColumnModel().getColumn(1).setPreferredWidth(135);
        tablaLogs.getColumnModel().getColumn(2).setPreferredWidth(105);
        tablaLogs.getColumnModel().getColumn(3).setPreferredWidth(135);
        tablaLogs.getColumnModel().getColumn(4).setPreferredWidth(115);
        tablaLogs.getColumnModel().getColumn(5).setPreferredWidth(330);
        tablaLogs.getColumnModel().getColumn(6).setPreferredWidth(85);
        contenedor.add(UiTheme.crearScrollConBorde(tablaLogs), BorderLayout.CENTER);

        JLabel lblTotalLogs = new JLabel("Registros cargados: 0");
        lblTotalLogs.setFont(UiTheme.FUENTE_NORMAL);
        lblTotalLogs.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);

        Runnable recargarLogs = () -> {
            try {
                List<LogAccesoConsulta> logs = seguridadService.listarLogsRecientes(LIMITE_LOGS_CONSULTA);
                modeloLogs.setRowCount(0);
                for (LogAccesoConsulta log : logs) {
                    modeloLogs.addRow(new Object[]{
                            log.getId(),
                            UiTheme.formatearFechaHora(log.getFechaHora()),
                            log.getUsuarioApp(),
                            log.getTipoEvento(),
                            log.getModulo(),
                            log.getDetalleConsulta(),
                            log.getDuracionMs()
                    });
                }
                lblTotalLogs.setText("Registros cargados: " + logs.size());
            } catch (PersistenciaException | ReglaNegocioException ex) {
                UiTheme.mostrarError(dialogo, "Error al consultar logs de acceso", ex);
            }
        };
        recargarLogs.run();

        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setBackground(UiTheme.COLOR_FONDO);
        pie.add(lblTotalLogs, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botones.setBackground(UiTheme.COLOR_FONDO);

        JButton btnRefrescar = UiTheme.crearBotonSecundario("Actualizar");
        btnRefrescar.addActionListener(e -> recargarLogs.run());
        botones.add(btnRefrescar);

        JButton btnCerrar = UiTheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        botones.add(btnCerrar);

        pie.add(botones, BorderLayout.EAST);
        contenedor.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenedor);
        dialogo.setSize(new Dimension(980, 520));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private static int calcularDuracionMs(long inicioNs) {
        long ms = (System.nanoTime() - inicioNs) / NANOSEGUNDOS_POR_MILISEGUNDO;
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, ms));
    }

    private void mostrarDiagnosticoBd() {
        try {
            String diagnostico = reporteService.obtenerDiagnosticoSistemaBd();
            JOptionPane.showMessageDialog(
                    this,
                    "Diagnóstico del Motor de Base de Datos:\n\n" + diagnostico,
                    "Diagnóstico de Base de Datos",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al consultar diagnóstico BD", ex);
        }
    }

    private void ajustarAnchosDinamicos(String[] columnas) {
        if (columnas.length <= 6) {
            tablaReporte.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        } else {
            tablaReporte.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        }
        for (int i = 0; i < columnas.length; i++) {
            int anchoEstimado = Math.max(130, columnas[i].length() * 10 + 30);
            tablaReporte.getColumnModel().getColumn(i).setPreferredWidth(anchoEstimado);
        }
    }

    private static Object[] normalizarFila(Object[] fila, int totalColumnas) {
        Object[] salida = new Object[totalColumnas];
        for (int i = 0; i < totalColumnas; i++) {
            Object valor = (fila != null && i < fila.length) ? fila[i] : null;
            salida[i] = valor == null ? UiTheme.VALOR_VACIO : valor;
        }
        return salida;
    }
}
