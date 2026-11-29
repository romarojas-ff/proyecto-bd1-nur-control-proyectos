package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Documento;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.Evaluacion;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.model.enums.TipoEntrega;
import edu.nur.proyectos.service.EntregaService;
import edu.nur.proyectos.service.EvaluacionService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Panel maestro-detalle para la gestión de entregas, documentos versionados y evaluaciones
 * transaccionales asociadas a cada proyecto académico.
 */
public final class EntregasEvaluacionesPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNAS_ENTREGAS = {
            "ID", "Fase", "Tipo", "Título", "F. Programada", "F. Real", "Estado", "Observaciones"
    };
    private static final String[] COLUMNAS_EVALUACIONES = {
            "ID", "ID Docente", "Nota", "Ponderación %", "Aporte Ponderado", "Comentarios", "Fecha"
    };
    private static final String[] COLUMNAS_DOCUMENTOS = {
            "ID", "Versión", "Archivo", "Formato", "Tamaño (KB)", "Ruta de Almacenamiento", "Fecha Subida"
    };

    private final transient ProyectoService proyectoService;
    private final transient ParticipanteService participanteService;
    private final transient EntregaService entregaService;
    private final transient EvaluacionService evaluacionService;

    private final JComboBox<Proyecto> cmbProyecto = new JComboBox<>();
    private final DefaultTableModel modeloEntregas;
    private final JTable tablaEntregas;
    private final DefaultTableModel modeloEvaluaciones;
    private final JTable tablaEvaluaciones;
    private final JLabel lblInfoEvaluaciones = new JLabel("Seleccione una entrega para ver sus evaluaciones.");

    private transient List<Entrega> entregasActuales = new ArrayList<>();
    private boolean actualizandoComboProyecto;

    public EntregasEvaluacionesPanel(ProyectoService proyectoService,
                                     ParticipanteService participanteService,
                                     EntregaService entregaService,
                                     EvaluacionService evaluacionService) {
        this.proyectoService = Objects.requireNonNull(
                proyectoService, "El servicio de proyectos es obligatorio.");
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");
        this.entregaService = Objects.requireNonNull(
                entregaService, "El servicio de entregas es obligatorio.");
        this.evaluacionService = Objects.requireNonNull(
                evaluacionService, "El servicio de evaluaciones es obligatorio.");

        this.modeloEntregas = UiTheme.crearModeloNoEditable(COLUMNAS_ENTREGAS);
        this.tablaEntregas = new JTable(modeloEntregas);
        this.modeloEvaluaciones = UiTheme.crearModeloNoEditable(COLUMNAS_EVALUACIONES);
        this.tablaEvaluaciones = new JTable(modeloEvaluaciones);

        configurarInterfaz();
    }

    public void cargarDatos() {
        Proyecto seleccionadoPrevio = (Proyecto) cmbProyecto.getSelectedItem();
        Integer idPrevio = seleccionadoPrevio != null ? seleccionadoPrevio.getId() : null;

        actualizandoComboProyecto = true;
        try {
            List<Proyecto> proyectos = proyectoService.listarProyectos();
            cmbProyecto.removeAllItems();
            Proyecto proyectoARestaurar = null;
            for (Proyecto proyecto : proyectos) {
                cmbProyecto.addItem(proyecto);
                if (idPrevio != null && proyecto.getId() == idPrevio) {
                    proyectoARestaurar = proyecto;
                }
            }
            if (proyectoARestaurar != null) {
                cmbProyecto.setSelectedItem(proyectoARestaurar);
            } else if (!proyectos.isEmpty()) {
                cmbProyecto.setSelectedIndex(0);
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar proyectos", ex);
        } finally {
            actualizandoComboProyecto = false;
        }
        cargarEntregasDelProyectoSeleccionado();
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(crearPanelSuperior(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                crearPanelEntregas(),
                crearPanelEvaluaciones());
        splitPane.setResizeWeight(0.52);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setBackground(UiTheme.COLOR_FONDO);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel crearPanelSuperior() {
        JPanel contenedor = new JPanel(new BorderLayout(6, 6));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.add(UiTheme.crearTituloPanel("Entregas, Documentos y Evaluaciones"), BorderLayout.NORTH);

        JPanel barra = UiTheme.crearBarraAcciones();
        JLabel lblProyecto = new JLabel("Proyecto:");
        lblProyecto.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblProyecto);

        cmbProyecto.setPreferredSize(new Dimension(520, 30));
        cmbProyecto.setRenderer(UiTheme.crearRendererTexto(
                proyecto -> proyecto.getCodigoProyecto() + " - " + proyecto.getTitulo(),
                "(Sin proyectos registrados)"));
        cmbProyecto.addActionListener(e -> {
            if (!actualizandoComboProyecto) {
                cargarEntregasDelProyectoSeleccionado();
            }
        });
        barra.add(cmbProyecto);

        JButton btnActualizar = UiTheme.crearBotonSecundario("Actualizar");
        btnActualizar.addActionListener(e -> cargarDatos());
        barra.add(btnActualizar);

        contenedor.add(barra, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearPanelEntregas() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UiTheme.COLOR_FONDO);

        JPanel cabecera = new JPanel(new BorderLayout(8, 4));
        cabecera.setBackground(UiTheme.COLOR_FONDO);
        cabecera.add(UiTheme.crearSubtituloSeccion("Entregas Programadas del Proyecto"), BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        acciones.setBackground(UiTheme.COLOR_FONDO);

        JButton btnProgramar = UiTheme.crearBotonPrimario("Programar Entrega");
        btnProgramar.addActionListener(e -> abrirDialogoProgramarEntrega());
        acciones.add(btnProgramar);

        JButton btnPresentacion = UiTheme.crearBotonSecundario("Registrar Presentación");
        btnPresentacion.addActionListener(e -> abrirDialogoRegistrarPresentacion());
        acciones.add(btnPresentacion);

        JButton btnDocumentos = UiTheme.crearBotonSecundario("Documentos");
        btnDocumentos.addActionListener(e -> abrirDialogoDocumentos());
        acciones.add(btnDocumentos);

        cabecera.add(acciones, BorderLayout.EAST);
        panel.add(cabecera, BorderLayout.NORTH);

        UiTheme.estilizarTabla(tablaEntregas);
        tablaEntregas.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaEntregas.getColumnModel().getColumn(1).setPreferredWidth(50);
        tablaEntregas.getColumnModel().getColumn(2).setPreferredWidth(120);
        tablaEntregas.getColumnModel().getColumn(3).setPreferredWidth(240);
        tablaEntregas.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablaEntregas.getColumnModel().getColumn(5).setPreferredWidth(100);
        tablaEntregas.getColumnModel().getColumn(6).setPreferredWidth(130);
        tablaEntregas.getColumnModel().getColumn(7).setPreferredWidth(230);

        tablaEntregas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarEvaluacionesDeEntregaSeleccionada();
            }
        });

        panel.add(UiTheme.crearScrollConBorde(tablaEntregas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEvaluaciones() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(UiTheme.COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel cabecera = new JPanel(new BorderLayout(8, 4));
        cabecera.setBackground(UiTheme.COLOR_FONDO);
        cabecera.add(UiTheme.crearSubtituloSeccion("Evaluaciones de la Entrega Seleccionada"), BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        acciones.setBackground(UiTheme.COLOR_FONDO);

        JButton btnCalificar = UiTheme.crearBotonPrimario("Calificar Entrega (Transacción)");
        btnCalificar.addActionListener(e -> abrirDialogoCalificarEntrega());
        acciones.add(btnCalificar);

        cabecera.add(acciones, BorderLayout.EAST);
        panel.add(cabecera, BorderLayout.NORTH);

        UiTheme.estilizarTabla(tablaEvaluaciones);
        tablaEvaluaciones.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaEvaluaciones.getColumnModel().getColumn(1).setPreferredWidth(85);
        tablaEvaluaciones.getColumnModel().getColumn(2).setPreferredWidth(75);
        tablaEvaluaciones.getColumnModel().getColumn(3).setPreferredWidth(110);
        tablaEvaluaciones.getColumnModel().getColumn(4).setPreferredWidth(120);
        tablaEvaluaciones.getColumnModel().getColumn(5).setPreferredWidth(360);
        tablaEvaluaciones.getColumnModel().getColumn(6).setPreferredWidth(135);

        panel.add(UiTheme.crearScrollConBorde(tablaEvaluaciones), BorderLayout.CENTER);

        lblInfoEvaluaciones.setFont(UiTheme.FUENTE_NORMAL);
        lblInfoEvaluaciones.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        panel.add(lblInfoEvaluaciones, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarEntregasDelProyectoSeleccionado() {
        modeloEntregas.setRowCount(0);
        modeloEvaluaciones.setRowCount(0);
        entregasActuales = new ArrayList<>();

        Proyecto proyecto = (Proyecto) cmbProyecto.getSelectedItem();
        if (proyecto == null) {
            lblInfoEvaluaciones.setText("No hay un proyecto seleccionado.");
            return;
        }
        try {
            entregasActuales = new ArrayList<>(entregaService.listarEntregasPorProyecto(proyecto.getId()));
            for (Entrega entrega : entregasActuales) {
                modeloEntregas.addRow(new Object[]{
                        entrega.getId(),
                        entrega.getNumeroFase(),
                        entrega.getTipoEntrega().name(),
                        entrega.getTituloEntrega(),
                        UiTheme.formatearFecha(entrega.getFechaProgramada()),
                        UiTheme.formatearFecha(entrega.getFechaEntregaReal()),
                        entrega.getEstado().name(),
                        UiTheme.formatearTextoSeguro(entrega.getObservaciones())
                });
            }
            if (!entregasActuales.isEmpty()) {
                tablaEntregas.setRowSelectionInterval(0, 0);
            } else {
                lblInfoEvaluaciones.setText("El proyecto seleccionado aún no tiene entregas programadas.");
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar entregas", ex);
        }
    }

    private void cargarEvaluacionesDeEntregaSeleccionada() {
        modeloEvaluaciones.setRowCount(0);
        Entrega entrega = obtenerEntregaSeleccionadaSinAviso();
        if (entrega == null) {
            lblInfoEvaluaciones.setText("Seleccione una entrega para ver sus evaluaciones.");
            return;
        }
        try {
            List<Evaluacion> evaluaciones = evaluacionService.listarEvaluacionesPorEntrega(entrega.getId());
            for (Evaluacion evaluacion : evaluaciones) {
                modeloEvaluaciones.addRow(new Object[]{
                        evaluacion.getId(),
                        evaluacion.getIdDocente(),
                        evaluacion.getNotaObtenida().toPlainString(),
                        evaluacion.getPorcentajePonderacion().toPlainString() + "%",
                        evaluacion.calcularAportePonderado().toPlainString(),
                        UiTheme.formatearTextoSeguro(evaluacion.getComentarios()),
                        UiTheme.formatearFechaHora(evaluacion.getFechaEvaluacion())
                });
            }
            lblInfoEvaluaciones.setText(
                    "Entrega #" + entrega.getId() + " (" + entrega.getTituloEntrega()
                            + ") — Evaluaciones registradas: " + evaluaciones.size());
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar evaluaciones", ex);
        }
    }

    private void abrirDialogoProgramarEntrega() {
        Proyecto proyecto = (Proyecto) cmbProyecto.getSelectedItem();
        if (proyecto == null) {
            UiTheme.mostrarAdvertencia(this, "Seleccione primero un proyecto para programar una entrega.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Programar Entrega — " + proyecto.getCodigoProyecto(),
                JDialog.ModalityType.APPLICATION_MODAL);

        int faseSugerida = Math.min(entregasActuales.size() + 1, Entrega.FASE_MAXIMA);
        JSpinner spnFase = new JSpinner(new SpinnerNumberModel(
                faseSugerida, Entrega.FASE_MINIMA, Entrega.FASE_MAXIMA, 1));
        JComboBox<TipoEntrega> cmbTipo = new JComboBox<>(TipoEntrega.values());
        JTextField txtTitulo = new JTextField(28);
        JTextField txtFechaProgramada = new JTextField(LocalDate.now().plusWeeks(3).toString(), 14);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "Proyecto:", new JLabel(proyecto.getCodigoProyecto() + " - " + proyecto.getTitulo()));
        agregarFila(formulario, fila++, "Número de Fase (1-6):", spnFase);
        agregarFila(formulario, fila++, "Tipo de Entrega:", cmbTipo);
        agregarFila(formulario, fila++, "Título de Entrega:", txtTitulo);
        agregarFila(formulario, fila, "Fecha Programada (YYYY-MM-DD):", txtFechaProgramada);

        JButton btnGuardar = UiTheme.crearBotonPrimario("Programar Entrega");
        btnGuardar.addActionListener(e -> {
            try {
                int fase = ((Number) spnFase.getValue()).intValue();
                TipoEntrega tipo = (TipoEntrega) cmbTipo.getSelectedItem();
                LocalDate fechaProgramada = parsearFecha(txtFechaProgramada.getText(), "Fecha programada");

                Entrega entrega = new Entrega(
                        proyecto.getId(), fase, tipo, txtTitulo.getText(), fechaProgramada);
                Entrega guardada = entregaService.programarEntrega(entrega);
                UiTheme.mostrarExito(dialogo,
                        "Entrega programada correctamente (ID " + guardada.getId() + ").");
                dialogo.dispose();
                cargarEntregasDelProyectoSeleccionado();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo programar la entrega", ex);
            }
        });

        mostrarDialogoFormulario(dialogo, "Programar Nueva Entrega", formulario, btnGuardar, 560, 320);
    }

    private void abrirDialogoRegistrarPresentacion() {
        Entrega entrega = obtenerEntregaSeleccionada();
        if (entrega == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Registrar Presentación — Entrega #" + entrega.getId(),
                JDialog.ModalityType.APPLICATION_MODAL);

        LocalDate fechaInicial = entrega.getFechaEntregaReal() != null
                ? entrega.getFechaEntregaReal()
                : LocalDate.now();
        JTextField txtFechaReal = new JTextField(fechaInicial.toString(), 14);
        JComboBox<EstadoEntrega> cmbEstado = new JComboBox<>(EstadoEntrega.values());
        cmbEstado.setSelectedItem(
                entrega.getEstado() == EstadoEntrega.PENDIENTE ? EstadoEntrega.ENTREGADA : entrega.getEstado());

        JTextArea txtObservaciones = new JTextArea(
                entrega.getObservaciones() != null ? entrega.getObservaciones() : "", 4, 28);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setFont(UiTheme.FUENTE_NORMAL);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "Entrega:", new JLabel("Fase " + entrega.getNumeroFase() + " — " + entrega.getTituloEntrega()));
        agregarFila(formulario, fila++, "Fecha Real (YYYY-MM-DD):", txtFechaReal);
        agregarFila(formulario, fila++, "Estado:", cmbEstado);
        agregarFila(formulario, fila, "Observaciones:", new JScrollPane(txtObservaciones));

        JButton btnGuardar = UiTheme.crearBotonPrimario("Guardar Presentación");
        btnGuardar.addActionListener(e -> {
            try {
                LocalDate fechaReal = parsearFecha(txtFechaReal.getText(), "Fecha real");
                EstadoEntrega estado = (EstadoEntrega) cmbEstado.getSelectedItem();
                entregaService.registrarPresentacionEntrega(
                        entrega.getId(), fechaReal, estado, txtObservaciones.getText());
                UiTheme.mostrarExito(dialogo, "Presentación registrada correctamente.");
                dialogo.dispose();
                cargarEntregasDelProyectoSeleccionado();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo registrar la presentación", ex);
            }
        });

        mostrarDialogoFormulario(dialogo, "Registrar Presentación de Entrega", formulario, btnGuardar, 540, 340);
    }

    private void abrirDialogoDocumentos() {
        Entrega entrega = obtenerEntregaSeleccionada();
        if (entrega == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Documentos Versionados — Entrega #" + entrega.getId(),
                JDialog.ModalityType.APPLICATION_MODAL);

        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        contenedor.add(
                UiTheme.crearTituloPanel("Documentos — Fase " + entrega.getNumeroFase() + ": " + entrega.getTituloEntrega()),
                BorderLayout.NORTH);

        DefaultTableModel modeloDocs = UiTheme.crearModeloNoEditable(COLUMNAS_DOCUMENTOS);
        JTable tablaDocs = new JTable(modeloDocs);
        UiTheme.estilizarTabla(tablaDocs);
        tablaDocs.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaDocs.getColumnModel().getColumn(1).setPreferredWidth(65);
        tablaDocs.getColumnModel().getColumn(2).setPreferredWidth(190);
        tablaDocs.getColumnModel().getColumn(3).setPreferredWidth(70);
        tablaDocs.getColumnModel().getColumn(4).setPreferredWidth(90);
        tablaDocs.getColumnModel().getColumn(5).setPreferredWidth(260);
        tablaDocs.getColumnModel().getColumn(6).setPreferredWidth(130);
        contenedor.add(UiTheme.crearScrollConBorde(tablaDocs), BorderLayout.CENTER);

        JTextField txtNombre = new JTextField(20);
        JTextField txtRuta = new JTextField("/repositorio/entregas/entrega_" + entrega.getId() + "/", 26);
        JTextField txtFormato = new JTextField("PDF", 8);
        JSpinner spnVersion = new JSpinner(new SpinnerNumberModel(1, Documento.VERSION_MINIMA, 99, 1));
        JSpinner spnTamano = new JSpinner(new SpinnerNumberModel(512, Documento.TAMANO_MINIMO_KB, 1_000_000, 64));

        Runnable recargarDocumentos = () -> {
            try {
                List<Documento> documentos = entregaService.listarDocumentosPorEntrega(entrega.getId());
                modeloDocs.setRowCount(0);
                int maxVersion = 0;
                for (Documento doc : documentos) {
                    modeloDocs.addRow(new Object[]{
                            doc.getId(),
                            "v" + doc.getVersion(),
                            doc.getNombreArchivo(),
                            doc.getFormato(),
                            doc.getTamanoKb(),
                            doc.getRutaAlmacenamiento(),
                            UiTheme.formatearFechaHora(doc.getFechaSubida())
                    });
                    if (doc.getVersion() > maxVersion) {
                        maxVersion = doc.getVersion();
                    }
                }
                spnVersion.setValue(Math.min(maxVersion + 1, 99));
            } catch (PersistenciaException | ReglaNegocioException ex) {
                UiTheme.mostrarError(dialogo, "Error al cargar documentos", ex);
            }
        };

        JPanel panelAdjuntar = new JPanel(new BorderLayout(8, 8));
        panelAdjuntar.setBackground(UiTheme.COLOR_FONDO);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "Nombre de Archivo:", txtNombre);
        agregarFila(formulario, fila++, "Ruta de Almacenamiento:", txtRuta);
        agregarFila(formulario, fila++, "Formato (PDF/DOCX/ZIP):", txtFormato);
        agregarFila(formulario, fila++, "Versión:", spnVersion);
        agregarFila(formulario, fila, "Tamaño (KB):", spnTamano);
        panelAdjuntar.add(formulario, BorderLayout.CENTER);

        JPanel barraBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        barraBotones.setBackground(UiTheme.COLOR_FONDO);

        JButton btnAdjuntar = UiTheme.crearBotonPrimario("Adjuntar Nueva Versión");
        btnAdjuntar.addActionListener(e -> {
            try {
                int version = ((Number) spnVersion.getValue()).intValue();
                int tamanoKb = ((Number) spnTamano.getValue()).intValue();
                Documento nuevoDoc = new Documento(
                        entrega.getId(),
                        txtNombre.getText(),
                        txtRuta.getText(),
                        txtFormato.getText().toUpperCase(),
                        version,
                        tamanoKb);
                entregaService.adjuntarDocumento(nuevoDoc);
                UiTheme.mostrarExito(dialogo, "Documento versión v" + version + " adjuntado correctamente.");
                txtNombre.setText("");
                recargarDocumentos.run();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo adjuntar el documento", ex);
            }
        });

        JButton btnCerrar = UiTheme.crearBotonSecundario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());

        barraBotones.add(btnAdjuntar);
        barraBotones.add(btnCerrar);
        panelAdjuntar.add(barraBotones, BorderLayout.SOUTH);

        contenedor.add(panelAdjuntar, BorderLayout.SOUTH);

        recargarDocumentos.run();
        dialogo.setContentPane(contenedor);
        dialogo.setSize(new Dimension(880, 560));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void abrirDialogoCalificarEntrega() {
        Entrega entrega = obtenerEntregaSeleccionada();
        if (entrega == null) {
            return;
        }

        List<Docente> docentes;
        try {
            docentes = participanteService.listarDocentes();
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar docentes", ex);
            return;
        }
        if (docentes.isEmpty()) {
            UiTheme.mostrarAdvertencia(this, "No existen docentes registrados para emitir calificaciones.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Calificar Entrega (Transacción) — Entrega #" + entrega.getId(),
                JDialog.ModalityType.APPLICATION_MODAL);

        JComboBox<Docente> cmbDocente = new JComboBox<>(docentes.toArray(new Docente[0]));
        cmbDocente.setRenderer(UiTheme.crearRendererTexto(
                doc -> doc.getGradoAcademico() + " " + doc.getNombreCompleto() + " (ID " + doc.getId() + ")",
                "(Seleccione docente)"));

        JTextField txtNota = new JTextField("85.00", 12);
        JTextField txtPonderacion = new JTextField("25.00", 12);
        JTextArea txtComentarios = new JTextArea(4, 28);
        txtComentarios.setLineWrap(true);
        txtComentarios.setWrapStyleWord(true);
        txtComentarios.setFont(UiTheme.FUENTE_NORMAL);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "Entrega:", new JLabel("Fase " + entrega.getNumeroFase() + " — " + entrega.getTituloEntrega()));
        agregarFila(formulario, fila++, "Docente Evaluador:", cmbDocente);
        agregarFila(formulario, fila++, "Nota (0 - 100):", txtNota);
        agregarFila(formulario, fila++, "Ponderación % (1 - 100):", txtPonderacion);
        agregarFila(formulario, fila, "Comentarios:", new JScrollPane(txtComentarios));

        JButton btnCalificar = UiTheme.crearBotonPrimario("Registrar Calificación");
        btnCalificar.addActionListener(e -> {
            try {
                Docente docente = (Docente) cmbDocente.getSelectedItem();
                if (docente == null) {
                    throw new ReglaNegocioException("Debe seleccionar un docente evaluador.");
                }
                BigDecimal nota = parsearDecimal(txtNota.getText(), "Nota");
                BigDecimal ponderacion = parsearDecimal(txtPonderacion.getText(), "Ponderación %");

                Evaluacion evaluacion = new Evaluacion(
                        entrega.getId(),
                        docente.getId(),
                        nota,
                        ponderacion,
                        txtComentarios.getText());

                Evaluacion registrada = evaluacionService.registrarEvaluacionYRecalcular(evaluacion);
                UiTheme.mostrarExito(dialogo,
                        "Evaluación #" + registrada.getId() + " registrada en transacción.\n"
                                + "Aporte ponderado: " + registrada.calcularAportePonderado().toPlainString() + "\n"
                                + "La nota final del proyecto ha sido recalculada automáticamente.");
                dialogo.dispose();
                cargarEvaluacionesDeEntregaSeleccionada();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo registrar la evaluación", ex);
            }
        });

        mostrarDialogoFormulario(dialogo, "Calificar Entrega y Recalcular Nota Final", formulario, btnCalificar, 560, 360);
    }

    private Entrega obtenerEntregaSeleccionada() {
        Entrega entrega = obtenerEntregaSeleccionadaSinAviso();
        if (entrega == null) {
            UiTheme.mostrarAdvertencia(this, "Seleccione una entrega de la tabla superior para continuar.");
        }
        return entrega;
    }

    private Entrega obtenerEntregaSeleccionadaSinAviso() {
        int fila = tablaEntregas.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        int idEntrega = (Integer) modeloEntregas.getValueAt(fila, 0);
        for (Entrega entrega : entregasActuales) {
            if (entrega.getId() == idEntrega) {
                return entrega;
            }
        }
        return null;
    }

    private JPanel crearPanelFormularioBase() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UiTheme.COLOR_SUPERFICIE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return formulario;
    }

    private void mostrarDialogoFormulario(JDialog dialogo,
                                          String titulo,
                                          JPanel formulario,
                                          JButton btnAccion,
                                          int anchoMinimo,
                                          int altoMinimo) {
        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        contenedor.add(UiTheme.crearTituloPanel(titulo), BorderLayout.NORTH);
        contenedor.add(formulario, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botones.setBackground(UiTheme.COLOR_FONDO);
        JButton btnCancelar = UiTheme.crearBotonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dialogo.dispose());
        botones.add(btnCancelar);
        botones.add(btnAccion);
        contenedor.add(botones, BorderLayout.SOUTH);

        dialogo.setContentPane(contenedor);
        dialogo.pack();
        dialogo.setMinimumSize(new Dimension(anchoMinimo, altoMinimo));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private static LocalDate parsearFecha(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("El campo '" + nombreCampo + "' es obligatorio (YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException(
                    "Formato de fecha inválido en '" + nombreCampo + "'. Utilice YYYY-MM-DD.", ex);
        }
    }

    private static BigDecimal parsearDecimal(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException(
                    "El campo '" + nombreCampo + "' debe ser un valor numérico válido.", ex);
        }
    }

    private static void agregarFila(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints gbcEtiqueta = new GridBagConstraints();
        gbcEtiqueta.gridx = 0;
        gbcEtiqueta.gridy = fila;
        gbcEtiqueta.anchor = GridBagConstraints.NORTHWEST;
        gbcEtiqueta.insets = new Insets(5, 4, 5, 10);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UiTheme.FUENTE_NEGRITA);
        lbl.setForeground(UiTheme.COLOR_TEXTO);
        panel.add(lbl, gbcEtiqueta);

        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = 1;
        gbcCampo.gridy = fila;
        gbcCampo.weightx = 1.0;
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(5, 0, 5, 4);
        panel.add(campo, gbcCampo);
    }
}
