package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.Persona;
import edu.nur.proyectos.model.dto.CatalogoItemDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.service.CatalogoService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.SeguridadService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Panel de administración de participantes académicos que demuestra herencia y polimorfismo
 * (Persona -> Estudiante / Docente) con búsqueda y paginación rápida para grandes volúmenes.
 */
public final class ParticipantesPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TAMANO_PAGINA = 25;
    private static final String FILTRO_TODOS = "Todos (Polimorfismo Persona)";
    private static final String FILTRO_ESTUDIANTES = "Solo Estudiantes";
    private static final String FILTRO_DOCENTES = "Solo Docentes";
    private static final String[] COLUMNAS = {
            "ID", "Tipo", "CI", "Nombre Completo", "Email", "Teléfono", "Perfil (Polimórfico)"
    };

    private final transient ParticipanteService participanteService;
    private final transient CatalogoService catalogoService;
    private final transient SeguridadService seguridadService;

    private final JComboBox<String> cmbFiltro = new JComboBox<>(
            new String[]{FILTRO_TODOS, FILTRO_ESTUDIANTES, FILTRO_DOCENTES});
    private final JTextField txtBuscar = new JTextField(18);
    private final DefaultTableModel modeloTabla;
    private final JTable tablaParticipantes;

    private final JLabel lblResumen = new JLabel("Total registrados: 0 usuarios");
    private final JButton btnAnterior = UiTheme.crearBotonSecundario("◀ Anterior");
    private final JLabel lblPaginacion = new JLabel("Página 1 de 1 (0 resultados)");
    private final JButton btnSiguiente = UiTheme.crearBotonSecundario("Siguiente ▶");

    private int paginaActual = 1;
    private transient List<Persona> personasPaginaActual = new ArrayList<>();

    public ParticipantesPanel(ParticipanteService participanteService, CatalogoService catalogoService) {
        this(participanteService, catalogoService, null);
    }

    public ParticipantesPanel(ParticipanteService participanteService,
                              CatalogoService catalogoService,
                              SeguridadService seguridadService) {
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");
        this.catalogoService = Objects.requireNonNull(
                catalogoService, "El servicio de catálogos es obligatorio.");
        this.seguridadService = seguridadService;

        this.modeloTabla = UiTheme.crearModeloNoEditable(COLUMNAS);
        this.tablaParticipantes = new JTable(modeloTabla);

        configurarInterfaz();
    }

    public void cargarDatos() {
        String vista = (String) cmbFiltro.getSelectedItem();
        String termino = txtBuscar.getText();
        try {
            int totalUsuariosSistema = participanteService.contarTotalUsuarios();
            lblResumen.setText(String.format(Locale.US, "Total registrados: %,d usuarios", totalUsuariosSistema));

            PaginaResultadoDTO<Persona> pagina = consultarPaginaPorVista(vista, termino, paginaActual);
            if (paginaActual > pagina.totalPaginas()) {
                paginaActual = pagina.totalPaginas();
                pagina = consultarPaginaPorVista(vista, termino, paginaActual);
            }
            poblarTablaPolimorfica(pagina);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar participantes", ex);
        }
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(crearPanelSuperior(), BorderLayout.NORTH);

        UiTheme.estilizarTabla(tablaParticipantes);
        configurarAnchosColumnas();
        add(UiTheme.crearScrollConBorde(tablaParticipantes), BorderLayout.CENTER);

        add(crearBarraPaginacion(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel contenedorSuperior = new JPanel(new BorderLayout(6, 6));
        contenedorSuperior.setBackground(UiTheme.COLOR_FONDO);
        contenedorSuperior.add(
                UiTheme.crearTituloPanel("Participantes Académicos — Herencia y Polimorfismo (Persona)"),
                BorderLayout.NORTH);

        JPanel barra = UiTheme.crearBarraAcciones();

        JLabel lblVista = new JLabel("Vista:");
        lblVista.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblVista);

        cmbFiltro.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(cmbFiltro);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblBuscar);

        txtBuscar.setToolTipText("Buscar por CI, nombre, apellido, correo o código");
        txtBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(txtBuscar);

        JButton btnBuscar = UiTheme.crearBotonSecundario("Buscar");
        btnBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(btnBuscar);

        JButton btnNuevoEstudiante = UiTheme.crearBotonPrimario("Nuevo Estudiante");
        btnNuevoEstudiante.addActionListener(e -> abrirDialogoEstudiante(null));
        barra.add(btnNuevoEstudiante);

        JButton btnNuevoDocente = UiTheme.crearBotonPrimario("Nuevo Docente");
        btnNuevoDocente.addActionListener(e -> abrirDialogoDocente(null));
        barra.add(btnNuevoDocente);

        JButton btnEditar = UiTheme.crearBotonSecundario("Editar");
        btnEditar.addActionListener(e -> editarParticipanteSeleccionado());
        barra.add(btnEditar);

        JButton btnDesactivar = UiTheme.crearBotonSecundario("Desactivar");
        btnDesactivar.addActionListener(e -> desactivarParticipanteSeleccionado());
        barra.add(btnDesactivar);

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
        tablaParticipantes.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaParticipantes.getColumnModel().getColumn(1).setPreferredWidth(95);
        tablaParticipantes.getColumnModel().getColumn(2).setPreferredWidth(95);
        tablaParticipantes.getColumnModel().getColumn(3).setPreferredWidth(185);
        tablaParticipantes.getColumnModel().getColumn(4).setPreferredWidth(195);
        tablaParticipantes.getColumnModel().getColumn(5).setPreferredWidth(95);
        tablaParticipantes.getColumnModel().getColumn(6).setPreferredWidth(330);
    }

    private void ejecutarBusquedaDesdeInicio() {
        paginaActual = 1;
        cargarDatos();
    }

    private PaginaResultadoDTO<Persona> consultarPaginaPorVista(String vista, String termino, int pagina) {
        if (FILTRO_ESTUDIANTES.equals(vista)) {
            PaginaResultadoDTO<Estudiante> resultado =
                    participanteService.listarEstudiantesPaginado(termino, pagina, TAMANO_PAGINA);
            return convertirAPaginaPersona(resultado);
        }
        if (FILTRO_DOCENTES.equals(vista)) {
            PaginaResultadoDTO<Docente> resultado =
                    participanteService.listarDocentesPaginado(termino, pagina, TAMANO_PAGINA);
            return convertirAPaginaPersona(resultado);
        }
        return cargarPaginaPolimorfica(termino, pagina);
    }

    private PaginaResultadoDTO<Persona> cargarPaginaPolimorfica(String termino, int pagina) {
        PaginaResultadoDTO<Estudiante> pagEstudiantes =
                participanteService.listarEstudiantesPaginado(termino, pagina, TAMANO_PAGINA);
        int totalEstudiantes = pagEstudiantes.totalRegistros();
        int totalDocentes = participanteService.listarDocentesPaginado(termino, 1, 1).totalRegistros();
        int totalCombinado = totalEstudiantes + totalDocentes;

        List<Persona> items = new ArrayList<>(TAMANO_PAGINA);
        int offsetGlobal = (pagina - 1) * TAMANO_PAGINA;

        if (offsetGlobal < totalEstudiantes) {
            items.addAll(pagEstudiantes.items());
            int faltantes = TAMANO_PAGINA - items.size();
            if (faltantes > 0 && totalDocentes > 0) {
                PaginaResultadoDTO<Docente> primerosDocentes =
                        participanteService.listarDocentesPaginado(termino, 1, faltantes);
                items.addAll(primerosDocentes.items());
            }
        } else if (totalDocentes > 0) {
            int offsetDocente = offsetGlobal - totalEstudiantes;
            int paginaDocente = (offsetDocente / TAMANO_PAGINA) + 1;
            int saltar = offsetDocente % TAMANO_PAGINA;

            List<Docente> bloquePrincipal = participanteService
                    .listarDocentesPaginado(termino, paginaDocente, TAMANO_PAGINA)
                    .items();
            for (int i = saltar; i < bloquePrincipal.size() && items.size() < TAMANO_PAGINA; i++) {
                items.add(bloquePrincipal.get(i));
            }
            if (saltar > 0 && items.size() < TAMANO_PAGINA) {
                List<Docente> siguienteBloque = participanteService
                        .listarDocentesPaginado(termino, paginaDocente + 1, TAMANO_PAGINA)
                        .items();
                for (int i = 0; i < siguienteBloque.size() && items.size() < TAMANO_PAGINA; i++) {
                    items.add(siguienteBloque.get(i));
                }
            }
        }

        return new PaginaResultadoDTO<>(items, pagina, TAMANO_PAGINA, totalCombinado);
    }

    private static <T extends Persona> PaginaResultadoDTO<Persona> convertirAPaginaPersona(
            PaginaResultadoDTO<T> origen) {
        List<Persona> personas = new ArrayList<>(origen.items());
        return new PaginaResultadoDTO<>(
                personas, origen.paginaActual(), origen.tamanoPagina(), origen.totalRegistros());
    }

    private void poblarTablaPolimorfica(PaginaResultadoDTO<Persona> pagina) {
        personasPaginaActual = new ArrayList<>(pagina.items());
        modeloTabla.setRowCount(0);
        for (Persona persona : personasPaginaActual) {
            modeloTabla.addRow(new Object[]{
                    persona.getId(),
                    persona.getTipoParticipante(),
                    persona.getCi(),
                    persona.getNombreCompleto(),
                    persona.getEmail(),
                    UiTheme.formatearTextoSeguro(persona.getTelefono()),
                    persona.getResumenPerfil()
            });
        }

        lblPaginacion.setText(String.format(
                Locale.US,
                "Página %d de %d (%,d resultados)",
                pagina.paginaActual(),
                pagina.totalPaginas(),
                pagina.totalRegistros()));
        btnAnterior.setEnabled(pagina.tieneAnterior());
        btnSiguiente.setEnabled(pagina.tieneSiguiente());
    }

    private void editarParticipanteSeleccionado() {
        Persona persona = obtenerPersonaSeleccionada();
        if (persona == null) {
            return;
        }
        if (persona instanceof Estudiante estudiante) {
            abrirDialogoEstudiante(estudiante);
        } else if (persona instanceof Docente docente) {
            abrirDialogoDocente(docente);
        }
    }

    private void desactivarParticipanteSeleccionado() {
        Persona persona = obtenerPersonaSeleccionada();
        if (persona == null) {
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de desactivar al " + persona.getTipoParticipante().toLowerCase(Locale.ROOT)
                        + ":\n" + persona.getNombreCompleto() + " (ID " + persona.getId() + ")?",
                "Confirmar Desactivación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (persona instanceof Estudiante) {
                participanteService.desactivarEstudiante(persona.getId());
            } else if (persona instanceof Docente) {
                participanteService.desactivarDocente(persona.getId());
            } else {
                UiTheme.mostrarAdvertencia(this, "Tipo de participante no soportado para desactivación.");
                return;
            }
            registrarOperacionCrud("Desactivación de " + persona.getTipoParticipante()
                    + " ID " + persona.getId() + " (" + persona.getNombreCompleto() + ")");
            UiTheme.mostrarExito(this,
                    "Participante desactivado correctamente: " + persona.getNombreCompleto() + ".");
            cargarDatos();
        } catch (ReglaNegocioException | EntidadNoEncontradaException | PersistenciaException ex) {
            UiTheme.mostrarError(this, "No se pudo desactivar el participante", ex);
        }
    }

    private Persona obtenerPersonaSeleccionada() {
        int fila = tablaParticipantes.getSelectedRow();
        if (fila < 0 || fila >= personasPaginaActual.size()) {
            UiTheme.mostrarAdvertencia(this, "Seleccione un participante de la tabla para continuar.");
            return null;
        }
        return personasPaginaActual.get(fila);
    }

    private void abrirDialogoEstudiante(Estudiante existente) {
        List<CatalogoItemDTO> carreras;
        try {
            carreras = catalogoService.listarCarreras();
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar carreras", ex);
            return;
        }
        if (carreras.isEmpty()) {
            UiTheme.mostrarAdvertencia(this, "No existen carreras registradas en el catálogo.");
            return;
        }

        boolean esEdicion = existente != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        String tituloVentana = esEdicion
                ? "Editar Estudiante — ID " + existente.getId()
                : "Registrar Nuevo Estudiante";
        JDialog dialogo = new JDialog(owner, tituloVentana, JDialog.ModalityType.APPLICATION_MODAL);

        JTextField txtCi = new JTextField(esEdicion ? existente.getCi() : "", 20);
        JTextField txtNombres = new JTextField(esEdicion ? existente.getNombres() : "", 24);
        JTextField txtApellidos = new JTextField(esEdicion ? existente.getApellidos() : "", 24);
        JTextField txtEmail = new JTextField(esEdicion ? existente.getEmail() : "", 24);
        JTextField txtTelefono = new JTextField(
                esEdicion && existente.getTelefono() != null ? existente.getTelefono() : "", 16);
        JTextField txtCodigoRegistro = new JTextField(esEdicion ? existente.getCodigoRegistro() : "", 18);
        JComboBox<CatalogoItemDTO> cmbCarrera = new JComboBox<>(carreras.toArray(new CatalogoItemDTO[0]));
        if (esEdicion) {
            seleccionarCarreraPorId(cmbCarrera, carreras, existente.getIdCarrera());
        }
        int semestreInicial = esEdicion ? existente.getSemestreActual() : 8;
        JSpinner spnSemestre = new JSpinner(new SpinnerNumberModel(
                semestreInicial, Estudiante.SEMESTRE_MINIMO, Estudiante.SEMESTRE_MAXIMO, 1));

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "CI:", txtCi);
        agregarFila(formulario, fila++, "Nombres:", txtNombres);
        agregarFila(formulario, fila++, "Apellidos:", txtApellidos);
        agregarFila(formulario, fila++, "Correo Electrónico:", txtEmail);
        agregarFila(formulario, fila++, "Teléfono (opcional):", txtTelefono);
        agregarFila(formulario, fila++, "Código de Registro:", txtCodigoRegistro);
        agregarFila(formulario, fila++, "Carrera:", cmbCarrera);
        agregarFila(formulario, fila, "Semestre Actual:", spnSemestre);

        JButton btnGuardar = UiTheme.crearBotonPrimario(
                esEdicion ? "Guardar Cambios" : "Registrar Estudiante");
        btnGuardar.addActionListener(e -> {
            try {
                CatalogoItemDTO carrera = (CatalogoItemDTO) cmbCarrera.getSelectedItem();
                if (carrera == null) {
                    throw new ReglaNegocioException("Debe seleccionar una carrera.");
                }
                int semestre = ((Number) spnSemestre.getValue()).intValue();
                if (esEdicion) {
                    Estudiante actualizado = new Estudiante(
                            existente.getId(),
                            txtCi.getText(),
                            txtNombres.getText(),
                            txtApellidos.getText(),
                            txtEmail.getText(),
                            txtTelefono.getText(),
                            existente.isActivo(),
                            txtCodigoRegistro.getText(),
                            carrera.id(),
                            semestre);
                    participanteService.actualizarEstudiante(actualizado);
                    registrarOperacionCrud("Actualización de estudiante ID " + actualizado.getId()
                            + " (" + actualizado.getNombreCompleto() + ")");
                    UiTheme.mostrarExito(dialogo,
                            "Estudiante actualizado correctamente: " + actualizado.getNombreCompleto() + ".");
                } else {
                    Estudiante estudiante = new Estudiante(
                            txtCi.getText(),
                            txtNombres.getText(),
                            txtApellidos.getText(),
                            txtEmail.getText(),
                            txtTelefono.getText(),
                            txtCodigoRegistro.getText(),
                            carrera.id(),
                            semestre);
                    Estudiante guardado = participanteService.registrarEstudiante(estudiante);
                    registrarOperacionCrud("Registro de estudiante ID " + guardado.getId()
                            + " (" + guardado.getNombreCompleto() + ")");
                    UiTheme.mostrarExito(dialogo,
                            "Estudiante registrado correctamente: " + guardado.getNombreCompleto()
                                    + " (ID " + guardado.getId() + ").");
                }
                dialogo.dispose();
                cargarDatos();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo,
                        esEdicion ? "No se pudo actualizar el estudiante" : "No se pudo registrar el estudiante",
                        ex);
            }
        });

        mostrarDialogoFormulario(
                dialogo,
                esEdicion ? "Editar Estudiante" : "Nuevo Estudiante",
                formulario,
                btnGuardar);
    }

    private void abrirDialogoDocente(Docente existente) {
        boolean esEdicion = existente != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        String tituloVentana = esEdicion
                ? "Editar Docente — ID " + existente.getId()
                : "Registrar Nuevo Docente";
        JDialog dialogo = new JDialog(owner, tituloVentana, JDialog.ModalityType.APPLICATION_MODAL);

        JTextField txtCi = new JTextField(esEdicion ? existente.getCi() : "", 20);
        JTextField txtNombres = new JTextField(esEdicion ? existente.getNombres() : "", 24);
        JTextField txtApellidos = new JTextField(esEdicion ? existente.getApellidos() : "", 24);
        JTextField txtEmail = new JTextField(esEdicion ? existente.getEmail() : "", 24);
        JTextField txtTelefono = new JTextField(
                esEdicion && existente.getTelefono() != null ? existente.getTelefono() : "", 16);
        JTextField txtGrado = new JTextField(esEdicion ? existente.getGradoAcademico() : "M.Sc.", 18);
        JTextField txtEspecialidad = new JTextField(esEdicion ? existente.getEspecialidadPrincipal() : "", 24);
        JCheckBox chkExterno = new JCheckBox("Docente externo / invitado", esEdicion && existente.isExterno());
        chkExterno.setBackground(UiTheme.COLOR_SUPERFICIE);
        chkExterno.setFont(UiTheme.FUENTE_NORMAL);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "CI:", txtCi);
        agregarFila(formulario, fila++, "Nombres:", txtNombres);
        agregarFila(formulario, fila++, "Apellidos:", txtApellidos);
        agregarFila(formulario, fila++, "Correo Electrónico:", txtEmail);
        agregarFila(formulario, fila++, "Teléfono (opcional):", txtTelefono);
        agregarFila(formulario, fila++, "Grado Académico:", txtGrado);
        agregarFila(formulario, fila++, "Especialidad Principal:", txtEspecialidad);
        agregarFila(formulario, fila, "Condición:", chkExterno);

        JButton btnGuardar = UiTheme.crearBotonPrimario(
                esEdicion ? "Guardar Cambios" : "Registrar Docente");
        btnGuardar.addActionListener(e -> {
            try {
                if (esEdicion) {
                    Docente actualizado = new Docente(
                            existente.getId(),
                            txtCi.getText(),
                            txtNombres.getText(),
                            txtApellidos.getText(),
                            txtEmail.getText(),
                            txtTelefono.getText(),
                            existente.isActivo(),
                            txtGrado.getText(),
                            txtEspecialidad.getText(),
                            chkExterno.isSelected());
                    participanteService.actualizarDocente(actualizado);
                    registrarOperacionCrud("Actualización de docente ID " + actualizado.getId()
                            + " (" + actualizado.getNombreCompleto() + ")");
                    UiTheme.mostrarExito(dialogo,
                            "Docente actualizado correctamente: " + actualizado.getResumenPerfil() + ".");
                } else {
                    Docente docente = new Docente(
                            txtCi.getText(),
                            txtNombres.getText(),
                            txtApellidos.getText(),
                            txtEmail.getText(),
                            txtTelefono.getText(),
                            txtGrado.getText(),
                            txtEspecialidad.getText(),
                            chkExterno.isSelected());
                    Docente guardado = participanteService.registrarDocente(docente);
                    registrarOperacionCrud("Registro de docente ID " + guardado.getId()
                            + " (" + guardado.getNombreCompleto() + ")");
                    UiTheme.mostrarExito(dialogo,
                            "Docente registrado correctamente: " + guardado.getResumenPerfil()
                                    + " (ID " + guardado.getId() + ").");
                }
                dialogo.dispose();
                cargarDatos();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo,
                        esEdicion ? "No se pudo actualizar el docente" : "No se pudo registrar el docente",
                        ex);
            }
        });

        mostrarDialogoFormulario(
                dialogo,
                esEdicion ? "Editar Docente" : "Nuevo Docente",
                formulario,
                btnGuardar);
    }

    private void registrarOperacionCrud(String detalle) {
        if (seguridadService != null) {
            seguridadService.registrarOperacionCrud("Participantes", detalle);
        }
    }

    private static void seleccionarCarreraPorId(JComboBox<CatalogoItemDTO> combo,
                                                List<CatalogoItemDTO> carreras,
                                                int idCarrera) {
        for (CatalogoItemDTO carrera : carreras) {
            if (carrera.id() == idCarrera) {
                combo.setSelectedItem(carrera);
                return;
            }
        }
    }

    private JPanel crearPanelFormularioBase() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UiTheme.COLOR_SUPERFICIE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return formulario;
    }

    private void mostrarDialogoFormulario(JDialog dialogo, String tituloPanel, JPanel formulario, JButton btnGuardar) {
        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        contenedor.add(UiTheme.crearTituloPanel(tituloPanel), BorderLayout.NORTH);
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
        dialogo.setMinimumSize(new Dimension(500, 380));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private static void agregarFila(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints gbcEtiqueta = new GridBagConstraints();
        gbcEtiqueta.gridx = 0;
        gbcEtiqueta.gridy = fila;
        gbcEtiqueta.anchor = GridBagConstraints.WEST;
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
