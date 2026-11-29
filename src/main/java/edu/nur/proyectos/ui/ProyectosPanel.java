package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Persona;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.service.CatalogoService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.SeguridadService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Panel principal de gestión de proyectos académicos con búsqueda, filtro por estado,
 * paginación de 25 registros, alta transaccional y control de cambio de estado.
 */
public final class ProyectosPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TAMANO_PAGINA = 25;
    private static final String FILTRO_TODOS = "TODOS";
    private static final String[] COLUMNAS_PROYECTOS = {
            "ID", "Código", "Título", "Gestión", "Fecha Inicio", "Fecha Límite", "Estado", "Nota Final"
    };
    private static final String[] COLUMNAS_PARTICIPANTES = {
            "Tipo (Polimórfico)", "CI", "Nombre Completo", "Email", "Resumen de Perfil (Polimórfico)"
    };

    private final transient ProyectoService proyectoService;
    private final transient ParticipanteService participanteService;
    private final transient CatalogoService catalogoService;
    private final transient SeguridadService seguridadService;

    private final JTextField txtBuscar = new JTextField(16);
    private final JComboBox<String> cmbFiltroEstado = new JComboBox<>();
    private final DefaultTableModel modeloTabla;
    private final JTable tablaProyectos;

    private final JLabel lblResumen = new JLabel("Proyectos mostrados: 0");
    private final JButton btnAnterior = UiTheme.crearBotonSecundario("◀ Anterior");
    private final JLabel lblPaginacion = new JLabel("Página 1 de 1 (0 proyectos)");
    private final JButton btnSiguiente = UiTheme.crearBotonSecundario("Siguiente ▶");

    private int paginaActual = 1;
    private transient List<Proyecto> proyectosPaginaActual = new ArrayList<>();

    public ProyectosPanel(ProyectoService proyectoService,
                          ParticipanteService participanteService,
                          CatalogoService catalogoService) {
        this(proyectoService, participanteService, catalogoService, null);
    }

    public ProyectosPanel(ProyectoService proyectoService,
                          ParticipanteService participanteService,
                          CatalogoService catalogoService,
                          SeguridadService seguridadService) {
        this.proyectoService = Objects.requireNonNull(
                proyectoService, "El servicio de proyectos es obligatorio.");
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");
        this.catalogoService = Objects.requireNonNull(
                catalogoService, "El servicio de catálogos es obligatorio.");
        this.seguridadService = seguridadService;

        this.modeloTabla = UiTheme.crearModeloNoEditable(COLUMNAS_PROYECTOS);
        this.tablaProyectos = new JTable(modeloTabla);

        configurarInterfaz();
    }

    public void cargarDatos() {
        try {
            EstadoProyecto estadoFiltro = obtenerEstadoSeleccionado();
            String filtroTexto = txtBuscar.getText();
            PaginaResultadoDTO<Proyecto> pagina = proyectoService.listarProyectosPaginado(
                    filtroTexto, estadoFiltro, paginaActual, TAMANO_PAGINA);

            if (paginaActual > pagina.totalPaginas()) {
                paginaActual = pagina.totalPaginas();
                pagina = proyectoService.listarProyectosPaginado(
                        filtroTexto, estadoFiltro, paginaActual, TAMANO_PAGINA);
            }
            poblarTablaProyectos(pagina);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar proyectos", ex);
        }
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(crearPanelSuperior(), BorderLayout.NORTH);

        UiTheme.estilizarTabla(tablaProyectos);
        configurarAnchosColumnas();
        add(UiTheme.crearScrollConBorde(tablaProyectos), BorderLayout.CENTER);

        add(crearBarraPaginacion(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel contenedorSuperior = new JPanel(new BorderLayout(6, 6));
        contenedorSuperior.setBackground(UiTheme.COLOR_FONDO);
        contenedorSuperior.add(UiTheme.crearTituloPanel("Gestión de Proyectos Académicos"), BorderLayout.NORTH);

        JPanel barra = UiTheme.crearBarraAcciones();

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblBuscar);

        txtBuscar.setToolTipText("Buscar por código, título o gestión");
        txtBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(txtBuscar);

        JLabel lblFiltro = new JLabel("Estado:");
        lblFiltro.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblFiltro);

        cmbFiltroEstado.addItem(FILTRO_TODOS);
        for (EstadoProyecto estado : EstadoProyecto.values()) {
            cmbFiltroEstado.addItem(estado.name());
        }
        cmbFiltroEstado.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(cmbFiltroEstado);

        JButton btnBuscar = UiTheme.crearBotonSecundario("Buscar");
        btnBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(btnBuscar);

        JButton btnNuevo = UiTheme.crearBotonPrimario("Nuevo Proyecto");
        btnNuevo.addActionListener(e -> abrirDialogoNuevoProyecto());
        barra.add(btnNuevo);

        JButton btnEditar = UiTheme.crearBotonSecundario("Editar Proyecto");
        btnEditar.addActionListener(e -> abrirDialogoEditarProyecto());
        barra.add(btnEditar);

        JButton btnParticipantes = UiTheme.crearBotonSecundario("Ver Participantes (POO)");
        btnParticipantes.addActionListener(e -> mostrarParticipantesProyectoSeleccionado());
        barra.add(btnParticipantes);

        JButton btnCambiarEstado = UiTheme.crearBotonSecundario("Cambiar Estado");
        btnCambiarEstado.addActionListener(e -> cambiarEstadoProyectoSeleccionado());
        barra.add(btnCambiarEstado);

        JButton btnActualizar = UiTheme.crearBotonSecundario("Actualizar");
        btnActualizar.addActionListener(e -> cargarDatos());
        barra.add(btnActualizar);

        contenedorSuperior.add(barra, BorderLayout.CENTER);
        return contenedorSuperior;
    }

    private JPanel crearBarraPaginacion() {
        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setBackground(UiTheme.COLOR_FONDO);

        lblResumen.setFont(UiTheme.FUENTE_NORMAL);
        lblResumen.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        pie.add(lblResumen, BorderLayout.WEST);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        controles.setBackground(UiTheme.COLOR_FONDO);

        btnAnterior.addActionListener(e -> {
            if (paginaActual > 1) {
                paginaActual--;
                cargarDatos();
            }
        });
        btnSiguiente.addActionListener(e -> {
            paginaActual++;
            cargarDatos();
        });

        lblPaginacion.setFont(UiTheme.FUENTE_NEGRITA);
        lblPaginacion.setForeground(UiTheme.COLOR_PRIMARIO);

        controles.add(btnAnterior);
        controles.add(lblPaginacion);
        controles.add(btnSiguiente);
        pie.add(controles, BorderLayout.EAST);

        return pie;
    }

    private void configurarAnchosColumnas() {
        tablaProyectos.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaProyectos.getColumnModel().getColumn(1).setPreferredWidth(115);
        tablaProyectos.getColumnModel().getColumn(2).setPreferredWidth(320);
        tablaProyectos.getColumnModel().getColumn(3).setPreferredWidth(75);
        tablaProyectos.getColumnModel().getColumn(4).setPreferredWidth(100);
        tablaProyectos.getColumnModel().getColumn(5).setPreferredWidth(100);
        tablaProyectos.getColumnModel().getColumn(6).setPreferredWidth(135);
        tablaProyectos.getColumnModel().getColumn(7).setPreferredWidth(85);
    }

    private void ejecutarBusquedaDesdeInicio() {
        paginaActual = 1;
        cargarDatos();
    }

    private EstadoProyecto obtenerEstadoSeleccionado() {
        String seleccionado = (String) cmbFiltroEstado.getSelectedItem();
        if (seleccionado == null || FILTRO_TODOS.equals(seleccionado)) {
            return null;
        }
        return EstadoProyecto.valueOf(seleccionado);
    }

    private void poblarTablaProyectos(PaginaResultadoDTO<Proyecto> pagina) {
        proyectosPaginaActual = new ArrayList<>(pagina.items());
        modeloTabla.setRowCount(0);

        for (Proyecto proyecto : proyectosPaginaActual) {
            modeloTabla.addRow(new Object[]{
                    proyecto.getId(),
                    proyecto.getCodigoProyecto(),
                    proyecto.getTitulo(),
                    proyecto.getGestion(),
                    UiTheme.formatearFecha(proyecto.getFechaInicio()),
                    UiTheme.formatearFecha(proyecto.getFechaLimite()),
                    proyecto.getEstado().name(),
                    proyecto.getNotaFinal() != null ? proyecto.getNotaFinal().toPlainString() : UiTheme.VALOR_VACIO
            });
        }

        lblResumen.setText("Proyectos en esta página: " + proyectosPaginaActual.size());
        lblPaginacion.setText(
                "Página " + pagina.paginaActual() + " de " + pagina.totalPaginas()
                        + " (" + pagina.totalRegistros() + " proyectos)");
        btnAnterior.setEnabled(pagina.tieneAnterior());
        btnSiguiente.setEnabled(pagina.tieneSiguiente());
    }

    private void abrirDialogoNuevoProyecto() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        NuevoProyectoDialog dialogo = new NuevoProyectoDialog(
                owner, proyectoService, participanteService, catalogoService);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            registrarOperacionCrud("Registro de nuevo proyecto académico");
            cargarDatos();
        }
    }

    private void abrirDialogoEditarProyecto() {
        Proyecto proyecto = obtenerProyectoSeleccionado();
        if (proyecto == null) {
            return;
        }
        if (proyecto.getEstado().esTerminal()) {
            UiTheme.mostrarAdvertencia(this,
                    "No se puede editar el proyecto " + proyecto.getCodigoProyecto()
                            + " porque se encuentra en estado terminal (" + proyecto.getEstado().name() + ").");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Editar Proyecto — " + proyecto.getCodigoProyecto(),
                JDialog.ModalityType.APPLICATION_MODAL);

        JLabel lblCodigo = new JLabel(proyecto.getCodigoProyecto()
                + "  (Inicio: " + UiTheme.formatearFecha(proyecto.getFechaInicio()) + ")");
        lblCodigo.setFont(UiTheme.FUENTE_NEGRITA);
        lblCodigo.setForeground(UiTheme.COLOR_PRIMARIO);

        JTextField txtTitulo = new JTextField(proyecto.getTitulo(), 32);
        JTextArea txtDescripcion = new JTextArea(
                proyecto.getDescripcion() != null ? proyecto.getDescripcion() : "", 4, 32);
        txtDescripcion.setFont(UiTheme.FUENTE_NORMAL);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scrollDescripcion = UiTheme.crearScrollConBorde(txtDescripcion);

        JTextField txtGestion = new JTextField(proyecto.getGestion(), 14);
        JTextField txtFechaLimite = new JTextField(proyecto.getFechaLimite().toString(), 14);
        txtFechaLimite.setToolTipText("Formato ISO: yyyy-MM-dd");

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UiTheme.COLOR_SUPERFICIE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        int fila = 0;
        agregarFilaFormulario(formulario, fila++, "Proyecto:", lblCodigo, false);
        agregarFilaFormulario(formulario, fila++, "Título:", txtTitulo, false);
        agregarFilaFormulario(formulario, fila++, "Descripción:", scrollDescripcion, true);
        agregarFilaFormulario(formulario, fila++, "Gestión:", txtGestion, false);
        agregarFilaFormulario(formulario, fila, "Fecha Límite (yyyy-MM-dd):", txtFechaLimite, false);

        JButton btnGuardar = UiTheme.crearBotonPrimario("Guardar Cambios");
        btnGuardar.addActionListener(e -> {
            try {
                LocalDate nuevaFechaLimite = parsearFechaLimite(txtFechaLimite.getText());
                Proyecto actualizado = new Proyecto(
                        proyecto.getId(),
                        proyecto.getCodigoProyecto(),
                        txtTitulo.getText(),
                        txtDescripcion.getText(),
                        proyecto.getIdCarrera(),
                        proyecto.getIdModalidad(),
                        proyecto.getIdArea(),
                        txtGestion.getText(),
                        proyecto.getFechaInicio(),
                        nuevaFechaLimite,
                        proyecto.getFechaDefensa(),
                        proyecto.getEstado(),
                        proyecto.getNotaFinal());
                proyectoService.actualizarProyecto(actualizado);
                registrarOperacionCrud("Actualización del proyecto " + actualizado.getCodigoProyecto()
                        + " (ID " + actualizado.getId() + ")");
                UiTheme.mostrarExito(dialogo,
                        "Proyecto actualizado correctamente: " + actualizado.getCodigoProyecto() + ".");
                dialogo.dispose();
                cargarDatos();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo actualizar el proyecto", ex);
            }
        });

        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        contenedor.add(UiTheme.crearTituloPanel("Editar Proyecto " + proyecto.getCodigoProyecto()),
                BorderLayout.NORTH);
        contenedor.add(formulario, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botones.setBackground(UiTheme.COLOR_FONDO);
        JButton btnCancelar = UiTheme.crearBotonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dialogo.dispose());
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        contenedor.add(botones, BorderLayout.SOUTH);

        dialogo.setContentPane(contenedor);
        dialogo.pack();
        dialogo.setMinimumSize(new Dimension(560, 360));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void registrarOperacionCrud(String detalle) {
        if (seguridadService != null) {
            seguridadService.registrarOperacionCrud("Proyectos", detalle);
        }
    }

    private static LocalDate parsearFechaLimite(String textoFecha) {
        if (textoFecha == null || textoFecha.isBlank()) {
            throw new ReglaNegocioException("La fecha límite es obligatoria (formato yyyy-MM-dd).");
        }
        try {
            return LocalDate.parse(textoFecha.trim());
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException(
                    "Formato de fecha límite inválido. Utilice yyyy-MM-dd (ej. 2026-11-30).");
        }
    }

    private static void agregarFilaFormulario(JPanel panel,
                                              int fila,
                                              String etiqueta,
                                              JComponent campo,
                                              boolean expandirVertical) {
        GridBagConstraints gbcEtiqueta = new GridBagConstraints();
        gbcEtiqueta.gridx = 0;
        gbcEtiqueta.gridy = fila;
        gbcEtiqueta.anchor = GridBagConstraints.NORTHWEST;
        gbcEtiqueta.insets = new Insets(6, 4, 6, 10);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UiTheme.FUENTE_NEGRITA);
        lbl.setForeground(UiTheme.COLOR_TEXTO);
        panel.add(lbl, gbcEtiqueta);

        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = 1;
        gbcCampo.gridy = fila;
        gbcCampo.weightx = 1.0;
        gbcCampo.weighty = expandirVertical ? 1.0 : 0.0;
        gbcCampo.fill = expandirVertical ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(6, 0, 6, 4);
        panel.add(campo, gbcCampo);
    }

    private void mostrarParticipantesProyectoSeleccionado() {
        Proyecto proyecto = obtenerProyectoSeleccionado();
        if (proyecto == null) {
            return;
        }
        try {
            List<Persona> participantes = participanteService.listarParticipantesDeProyecto(proyecto.getId());
            abrirDialogoParticipantes(proyecto, participantes);
        } catch (ReglaNegocioException | EntidadNoEncontradaException | PersistenciaException ex) {
            UiTheme.mostrarError(this, "Error al consultar participantes", ex);
        }
    }

    private void abrirDialogoParticipantes(Proyecto proyecto, List<Persona> participantes) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner,
                "Participantes (Polimorfismo Persona) — " + proyecto.getCodigoProyecto(),
                JDialog.ModalityType.APPLICATION_MODAL);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBackground(UiTheme.COLOR_FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel titulo = UiTheme.crearTituloPanel(
                proyecto.getCodigoProyecto() + " — " + proyecto.getTitulo());
        contenido.add(titulo, BorderLayout.NORTH);

        DefaultTableModel modeloParticipantes = UiTheme.crearModeloNoEditable(COLUMNAS_PARTICIPANTES);
        for (Persona persona : participantes) {
            modeloParticipantes.addRow(new Object[]{
                    persona.getTipoParticipante(),
                    persona.getCi(),
                    persona.getNombreCompleto(),
                    persona.getEmail(),
                    persona.getResumenPerfil()
            });
        }
        JTable tabla = new JTable(modeloParticipantes);
        UiTheme.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(320);
        contenido.add(UiTheme.crearScrollConBorde(tabla), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(UiTheme.COLOR_FONDO);
        JLabel lblConteo = new JLabel("Total participantes polimórficos (List<Persona>): " + participantes.size());
        lblConteo.setFont(UiTheme.FUENTE_NORMAL);
        pie.add(lblConteo, BorderLayout.WEST);

        JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelCerrar.setBackground(UiTheme.COLOR_FONDO);
        JButton btnCerrar = UiTheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        panelCerrar.add(btnCerrar);
        pie.add(panelCerrar, BorderLayout.EAST);

        contenido.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.setSize(new Dimension(880, 380));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void cambiarEstadoProyectoSeleccionado() {
        Proyecto proyecto = obtenerProyectoSeleccionado();
        if (proyecto == null) {
            return;
        }
        EstadoProyecto nuevoEstado = (EstadoProyecto) JOptionPane.showInputDialog(
                this,
                "Seleccione el nuevo estado para el proyecto " + proyecto.getCodigoProyecto() + ":",
                "Cambiar Estado de Proyecto",
                JOptionPane.QUESTION_MESSAGE,
                null,
                EstadoProyecto.values(),
                proyecto.getEstado());

        if (nuevoEstado == null) {
            return;
        }
        try {
            proyectoService.cambiarEstado(proyecto.getId(), nuevoEstado);
            registrarOperacionCrud("Cambio de estado del proyecto " + proyecto.getCodigoProyecto()
                    + " a " + nuevoEstado.name());
            UiTheme.mostrarExito(this,
                    "Estado actualizado correctamente a " + nuevoEstado.name()
                            + " para el proyecto " + proyecto.getCodigoProyecto() + ".");
            cargarDatos();
        } catch (ReglaNegocioException ex) {
            mostrarMensajeBloqueoEstado(proyecto, nuevoEstado, ex);
        } catch (EntidadNoEncontradaException | PersistenciaException | IllegalArgumentException ex) {
            UiTheme.mostrarError(this, "No se pudo cambiar el estado", ex);
        }
    }

    private void mostrarMensajeBloqueoEstado(Proyecto proyecto,
                                             EstadoProyecto nuevoEstado,
                                             ReglaNegocioException ex) {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("No se pudo cambiar el proyecto ")
                .append(proyecto.getCodigoProyecto())
                .append(" a ")
                .append(nuevoEstado.name())
                .append(".\n\nMotivo:\n")
                .append(ex.getMessage());

        if (nuevoEstado == EstadoProyecto.DEFENSA_PROGRAMADA || nuevoEstado == EstadoProyecto.APROBADO) {
            mensaje.append("\n\nSugerencia: Verifique y cobre las obligaciones pendientes en la pestaña ")
                    .append("'Contabilidad y Titulación'.");
        }

        JOptionPane.showMessageDialog(
                this,
                mensaje.toString(),
                "Cambio de Estado Bloqueado — Regla de Negocio",
                JOptionPane.WARNING_MESSAGE);
    }

    private Proyecto obtenerProyectoSeleccionado() {
        int fila = tablaProyectos.getSelectedRow();
        if (fila < 0) {
            UiTheme.mostrarAdvertencia(this, "Seleccione un proyecto de la tabla para continuar.");
            return null;
        }
        int idProyecto = (Integer) modeloTabla.getValueAt(fila, 0);
        for (Proyecto proyecto : proyectosPaginaActual) {
            if (proyecto.getId() == idProyecto) {
                return proyecto;
            }
        }
        UiTheme.mostrarAdvertencia(this, "No se encontró el proyecto seleccionado. Actualice la tabla.");
        return null;
    }
}
