package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.service.CatalogoService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Diálogo modal para registrar un proyecto académico completo de forma transaccional,
 * con búsqueda rápida paginada sobre estudiantes y docentes y generación automática
 * de cuentas del trámite de titulación.
 */
public final class NuevoProyectoDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final int LIMITE_FILTRO_USUARIOS = 30;
    private static final String GESTION_POR_DEFECTO = "2-2026";
    private static final String PLACEHOLDER_SIN_JURADO = "(Sin asignar - Opcional)";
    private static final Color COLOR_FONDO_GUIA = new Color(0xEB, 0xF4, 0xFF);

    private final transient ProyectoService proyectoService;
    private final transient ParticipanteService participanteService;
    private final transient CatalogoService catalogoService;

    private final JTextField txtCodigo = new JTextField(20);
    private final JTextField txtTitulo = new JTextField(32);
    private final JTextArea txtDescripcion = new JTextArea(3, 32);
    private final JComboBox<CatalogoItemDTO> cmbCarrera = new JComboBox<>();
    private final JComboBox<CatalogoItemDTO> cmbModalidad = new JComboBox<>();
    private final JComboBox<AreaTematica> cmbArea = new JComboBox<>();
    private final JTextField txtGestion = new JTextField(GESTION_POR_DEFECTO, 12);
    private final JTextField txtFechaInicio = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField txtFechaLimite = new JTextField(LocalDate.now().plusMonths(6).toString(), 12);

    private final JTextField txtBuscarEstudiante = new JTextField(18);
    private final DefaultListModel<Estudiante> modeloEstudiantes = new DefaultListModel<>();
    private final JList<Estudiante> lstEstudiantes = new JList<>(modeloEstudiantes);

    private final JTextField txtBuscarDocente = new JTextField(18);
    private final JComboBox<Docente> cmbTutor = new JComboBox<>();
    private final JComboBox<Docente> cmbPresidenteJurado = new JComboBox<>();

    private boolean guardado;

    public NuevoProyectoDialog(Window owner,
                               ProyectoService proyectoService,
                               ParticipanteService participanteService,
                               CatalogoService catalogoService) {
        super(owner, "Registrar Nuevo Proyecto Académico", ModalityType.APPLICATION_MODAL);
        this.proyectoService = Objects.requireNonNull(
                proyectoService, "El servicio de proyectos es obligatorio.");
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");
        this.catalogoService = Objects.requireNonNull(
                catalogoService, "El servicio de catálogos es obligatorio.");

        configurarInterfaz();
        cargarCatalogosIniciales();
        filtrarEstudiantes("");
        filtrarDocentes("");
        pack();
        setMinimumSize(new Dimension(700, 690));
        setLocationRelativeTo(owner);
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void configurarInterfaz() {
        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel encabezado = new JPanel(new BorderLayout(0, 6));
        encabezado.setBackground(UiTheme.COLOR_FONDO);
        encabezado.add(UiTheme.crearTituloPanel("Registro Integral de Proyecto Académico"), BorderLayout.NORTH);
        encabezado.add(crearBannerGuiaTitulacion(), BorderLayout.SOUTH);

        contenedor.add(encabezado, BorderLayout.NORTH);
        contenedor.add(crearPanelFormulario(), BorderLayout.CENTER);
        contenedor.add(crearPanelBotones(), BorderLayout.SOUTH);

        setContentPane(contenedor);
    }

    private JLabel crearBannerGuiaTitulacion() {
        JLabel lblGuia = new JLabel(
                "<html><b>Trámite de Titulación automático:</b> Al guardar el proyecto, el sistema generará "
                        + "automáticamente las cuentas por cobrar (arancel, perfil, tutoría y defensa) según la "
                        + "modalidad elegida.</html>");
        lblGuia.setFont(UiTheme.FUENTE_NORMAL);
        lblGuia.setForeground(UiTheme.COLOR_PRIMARIO);
        lblGuia.setOpaque(true);
        lblGuia.setBackground(COLOR_FONDO_GUIA);
        lblGuia.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.COLOR_ACENTO, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return lblGuia;
    }

    private JPanel crearPanelFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UiTheme.COLOR_SUPERFICIE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        txtCodigo.setToolTipText("Ejemplo: PRY-2026-010");
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setFont(UiTheme.FUENTE_NORMAL);

        cmbArea.setRenderer(UiTheme.crearRendererTexto(
                area -> area.getCodigo() + " - " + area.getNombre(),
                "(Seleccione área temática)"));

        lstEstudiantes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lstEstudiantes.setVisibleRowCount(4);
        lstEstudiantes.setCellRenderer(UiTheme.crearRendererTexto(
                est -> est.getCodigoRegistro() + " - " + est.getNombreCompleto() + " (CI: " + est.getCi() + ")",
                ""));

        cmbTutor.setRenderer(UiTheme.crearRendererTexto(
                doc -> doc.getGradoAcademico() + " " + doc.getNombreCompleto() + " (" + doc.getEspecialidadPrincipal() + ")",
                "(Seleccione tutor)"));

        cmbPresidenteJurado.setRenderer(UiTheme.crearRendererTexto(
                doc -> doc.getGradoAcademico() + " " + doc.getNombreCompleto() + " (" + doc.getEspecialidadPrincipal() + ")",
                PLACEHOLDER_SIN_JURADO));

        int fila = 0;
        agregarFila(formulario, fila++, "Código (PRY-2026-XXX):", txtCodigo);
        agregarFila(formulario, fila++, "Título:", txtTitulo);
        agregarFilaConPeso(formulario, fila++, "Descripción:", new JScrollPane(txtDescripcion), 0.12);
        agregarFila(formulario, fila++, "Carrera:", cmbCarrera);
        agregarFila(formulario, fila++, "Modalidad:", cmbModalidad);
        agregarFila(formulario, fila++, "Área Temática:", cmbArea);
        agregarFila(formulario, fila++, "Gestión:", txtGestion);
        agregarFila(formulario, fila++, "Fecha Inicio (YYYY-MM-DD):", txtFechaInicio);
        agregarFila(formulario, fila++, "Fecha Límite (YYYY-MM-DD):", txtFechaLimite);
        agregarFilaConPeso(formulario, fila++, "Estudiantes (1 o 2, Ctrl+clic):",
                crearPanelSeleccionEstudiantes(), 0.28);
        agregarFila(formulario, fila++, "Filtrar Docentes (Tutor/Jurado):", crearPanelFiltroDocentes());
        agregarFila(formulario, fila++, "Docente Tutor:", cmbTutor);
        agregarFila(formulario, fila, "Presidente de Jurado (Opcional):", cmbPresidenteJurado);

        return formulario;
    }

    private JPanel crearPanelSeleccionEstudiantes() {
        JPanel panel = new JPanel(new BorderLayout(6, 5));
        panel.setBackground(UiTheme.COLOR_SUPERFICIE);

        JPanel barraFiltro = new JPanel(new BorderLayout(6, 0));
        barraFiltro.setBackground(UiTheme.COLOR_SUPERFICIE);

        txtBuscarEstudiante.setToolTipText("Escriba nombre, apellido, CI o código (muestra hasta 30 coincidencias)");
        txtBuscarEstudiante.addActionListener(e -> filtrarEstudiantes(txtBuscarEstudiante.getText()));
        JButton btnFiltrar = UiTheme.crearBotonSecundario("Filtrar");
        btnFiltrar.addActionListener(e -> filtrarEstudiantes(txtBuscarEstudiante.getText()));

        barraFiltro.add(txtBuscarEstudiante, BorderLayout.CENTER);
        barraFiltro.add(btnFiltrar, BorderLayout.EAST);

        panel.add(barraFiltro, BorderLayout.NORTH);
        panel.add(new JScrollPane(lstEstudiantes), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelFiltroDocentes() {
        JPanel barraFiltro = new JPanel(new BorderLayout(6, 0));
        barraFiltro.setBackground(UiTheme.COLOR_SUPERFICIE);

        txtBuscarDocente.setToolTipText("Escriba nombre, apellido o especialidad para filtrar docentes");
        txtBuscarDocente.addActionListener(e -> filtrarDocentes(txtBuscarDocente.getText()));
        JButton btnFiltrar = UiTheme.crearBotonSecundario("Filtrar");
        btnFiltrar.addActionListener(e -> filtrarDocentes(txtBuscarDocente.getText()));

        barraFiltro.add(txtBuscarDocente, BorderLayout.CENTER);
        barraFiltro.add(btnFiltrar, BorderLayout.EAST);
        return barraFiltro;
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        panelBotones.setBackground(UiTheme.COLOR_FONDO);

        JButton btnCancelar = UiTheme.crearBotonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        JButton btnGuardar = UiTheme.crearBotonPrimario("Guardar Proyecto (Transacción)");
        btnGuardar.addActionListener(e -> guardarProyecto());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        return panelBotones;
    }

    private void cargarCatalogosIniciales() {
        try {
            cmbCarrera.removeAllItems();
            for (CatalogoItemDTO carrera : catalogoService.listarCarreras()) {
                cmbCarrera.addItem(carrera);
            }

            cmbModalidad.removeAllItems();
            for (CatalogoItemDTO modalidad : catalogoService.listarModalidades()) {
                cmbModalidad.addItem(modalidad);
            }

            cmbArea.removeAllItems();
            for (AreaTematica area : catalogoService.listarAreasTematicas()) {
                cmbArea.addItem(area);
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar catálogos", ex);
        }
    }

    private void filtrarEstudiantes(String texto) {
        try {
            List<Estudiante> yaSeleccionados = new ArrayList<>(lstEstudiantes.getSelectedValuesList());
            PaginaResultadoDTO<Estudiante> pagina =
                    participanteService.listarEstudiantesPaginado(texto, 1, LIMITE_FILTRO_USUARIOS);

            modeloEstudiantes.clear();
            List<Integer> indicesSeleccion = new ArrayList<>();

            for (Estudiante seleccionado : yaSeleccionados) {
                indicesSeleccion.add(modeloEstudiantes.size());
                modeloEstudiantes.addElement(seleccionado);
            }
            for (Estudiante encontrado : pagina.items()) {
                if (!contieneEstudiante(yaSeleccionados, encontrado.getId())) {
                    modeloEstudiantes.addElement(encontrado);
                }
            }
            if (!indicesSeleccion.isEmpty()) {
                int[] indices = new int[indicesSeleccion.size()];
                for (int i = 0; i < indicesSeleccion.size(); i++) {
                    indices[i] = indicesSeleccion.get(i);
                }
                lstEstudiantes.setSelectedIndices(indices);
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al filtrar estudiantes", ex);
        }
    }

    private void filtrarDocentes(String texto) {
        try {
            Docente tutorPrevio = (Docente) cmbTutor.getSelectedItem();
            Docente presidentePrevio = (Docente) cmbPresidenteJurado.getSelectedItem();
            PaginaResultadoDTO<Docente> pagina =
                    participanteService.listarDocentesPaginado(texto, 1, LIMITE_FILTRO_USUARIOS);

            List<Docente> docentes = new ArrayList<>();
            if (tutorPrevio != null) {
                docentes.add(tutorPrevio);
            }
            if (presidentePrevio != null && !contieneDocente(docentes, presidentePrevio.getId())) {
                docentes.add(presidentePrevio);
            }
            for (Docente docente : pagina.items()) {
                if (!contieneDocente(docentes, docente.getId())) {
                    docentes.add(docente);
                }
            }

            cmbTutor.removeAllItems();
            cmbPresidenteJurado.removeAllItems();
            cmbPresidenteJurado.addItem(null);
            for (Docente docente : docentes) {
                cmbTutor.addItem(docente);
                cmbPresidenteJurado.addItem(docente);
            }

            if (tutorPrevio != null) {
                cmbTutor.setSelectedItem(tutorPrevio);
            }
            if (presidentePrevio != null) {
                cmbPresidenteJurado.setSelectedItem(presidentePrevio);
            }
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al filtrar docentes", ex);
        }
    }

    private static boolean contieneEstudiante(List<Estudiante> lista, int idEstudiante) {
        for (Estudiante estudiante : lista) {
            if (estudiante.getId() == idEstudiante) {
                return true;
            }
        }
        return false;
    }

    private static boolean contieneDocente(List<Docente> lista, int idDocente) {
        for (Docente docente : lista) {
            if (docente.getId() == idDocente) {
                return true;
            }
        }
        return false;
    }

    private void guardarProyecto() {
        try {
            CatalogoItemDTO carrera = (CatalogoItemDTO) cmbCarrera.getSelectedItem();
            CatalogoItemDTO modalidad = (CatalogoItemDTO) cmbModalidad.getSelectedItem();
            AreaTematica area = (AreaTematica) cmbArea.getSelectedItem();
            Docente tutor = (Docente) cmbTutor.getSelectedItem();
            Docente presidente = (Docente) cmbPresidenteJurado.getSelectedItem();
            List<Estudiante> estudiantesSeleccionados = lstEstudiantes.getSelectedValuesList();

            validarSeleccionesObligatorias(carrera, modalidad, area, tutor, presidente, estudiantesSeleccionados);

            LocalDate fechaInicio = parsearFecha(txtFechaInicio.getText(), "Fecha de inicio");
            LocalDate fechaLimite = parsearFecha(txtFechaLimite.getText(), "Fecha límite");

            Proyecto proyecto = new Proyecto(
                    txtCodigo.getText(),
                    txtTitulo.getText(),
                    txtDescripcion.getText(),
                    carrera.id(),
                    modalidad.id(),
                    area.getId(),
                    txtGestion.getText(),
                    fechaInicio,
                    fechaLimite);

            List<Integer> idsEstudiantes = new ArrayList<>(estudiantesSeleccionados.size());
            for (Estudiante estudiante : estudiantesSeleccionados) {
                idsEstudiantes.add(estudiante.getId());
            }

            Map<Integer, RolAcademico> docentesPorRol = new LinkedHashMap<>();
            docentesPorRol.put(tutor.getId(), RolAcademico.TUTOR);
            if (presidente != null) {
                docentesPorRol.put(presidente.getId(), RolAcademico.PRESIDENTE_JURADO);
            }

            Proyecto registrado = proyectoService.registrarProyectoCompleto(proyecto, idsEstudiantes, docentesPorRol);
            guardado = true;
            UiTheme.mostrarExito(this,
                    "Proyecto registrado correctamente.\nID: " + registrado.getId()
                            + " | Código: " + registrado.getCodigoProyecto()
                            + "\n\nSe generaron automáticamente las obligaciones del Trámite de Titulación.");
            dispose();
        } catch (ReglaNegocioException | EntidadNoEncontradaException
                 | PersistenciaException | IllegalArgumentException ex) {
            UiTheme.mostrarError(this, "No se pudo registrar el proyecto", ex);
        }
    }

    private void validarSeleccionesObligatorias(CatalogoItemDTO carrera,
                                                CatalogoItemDTO modalidad,
                                                AreaTematica area,
                                                Docente tutor,
                                                Docente presidente,
                                                List<Estudiante> estudiantesSeleccionados) {
        if (carrera == null) {
            throw new ReglaNegocioException("Debe seleccionar una carrera para el proyecto.");
        }
        if (modalidad == null) {
            throw new ReglaNegocioException("Debe seleccionar una modalidad de graduación.");
        }
        if (area == null) {
            throw new ReglaNegocioException("Debe seleccionar un área temática.");
        }
        if (estudiantesSeleccionados == null || estudiantesSeleccionados.isEmpty()) {
            throw new ReglaNegocioException("Debe seleccionar al menos 1 estudiante (máximo 2).");
        }
        if (estudiantesSeleccionados.size() > ProyectoService.MAXIMO_ESTUDIANTES_POR_PROYECTO) {
            throw new ReglaNegocioException(
                    "Solo puede seleccionar hasta " + ProyectoService.MAXIMO_ESTUDIANTES_POR_PROYECTO + " estudiantes.");
        }
        if (tutor == null) {
            throw new ReglaNegocioException("Debe seleccionar un docente tutor.");
        }
        if (presidente != null && presidente.getId() == tutor.getId()) {
            throw new ReglaNegocioException(
                    "El Presidente de Jurado debe ser un docente diferente al Tutor asignado.");
        }
    }

    private static LocalDate parsearFecha(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("El campo '" + nombreCampo + "' es obligatorio (formato YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException(
                    "Formato inválido en '" + nombreCampo + "'. Utilice YYYY-MM-DD (ejemplo: 2026-08-15).", ex);
        }
    }

    private static void agregarFila(JPanel panel, int fila, String etiqueta, JComponent campo) {
        agregarFilaConPeso(panel, fila, etiqueta, campo, 0.0);
    }

    private static void agregarFilaConPeso(JPanel panel, int fila, String etiqueta, JComponent campo, double pesoY) {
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
        gbcCampo.weighty = pesoY;
        gbcCampo.fill = pesoY > 0.0 ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(5, 0, 5, 4);
        panel.add(campo, gbcCampo);
    }
}
