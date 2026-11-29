package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;
import edu.nur.proyectos.model.enums.MetodoPago;
import edu.nur.proyectos.service.ContabilidadService;
import edu.nur.proyectos.service.ParticipanteService;
import edu.nur.proyectos.service.ProyectoService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Panel del módulo de Contabilidad y Trámites de Titulación.
 * Muestra indicadores financieros en vivo, tabla paginada de obligaciones de pago,
 * cobros con emisión de recibo, egresos a jurados y consulta del libro diario.
 */
public final class ContabilidadPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TAMANO_PAGINA = 25;
    private static final int LIMITE_LIBRO_DIARIO = 100;
    private static final int LIMITE_COMBO_FILTRO = 30;
    private static final String FILTRO_TODOS = "TODOS";

    private static final Color COLOR_RECAUDADO = new Color(0x1E, 0x7E, 0x4A);
    private static final Color COLOR_POR_COBRAR = new Color(0xB7, 0x79, 0x1F);
    private static final Color COLOR_EGRESOS = new Color(0x9B, 0x2C, 0x2C);
    private static final Color COLOR_BALANCE = UiTheme.COLOR_PRIMARIO;
    private static final Font FUENTE_KPI_VALOR = new Font("SansSerif", Font.BOLD, 18);

    private static final String[] COLUMNAS_OBLIGACIONES = {
            "ID", "Proyecto", "Estudiante", "Concepto",
            "Total (Bs.)", "Pagado (Bs.)", "Saldo (Bs.)", "Vencimiento", "Estado"
    };
    private static final String[] COLUMNAS_LIBRO_DIARIO = {
            "Fecha", "Código Proyecto", "Cuenta Contable", "Tipo", "Glosa", "Debe Bs.", "Haber Bs."
    };

    private final transient ContabilidadService contabilidadService;
    private final transient ProyectoService proyectoService;
    private final transient ParticipanteService participanteService;

    private final JLabel lblTotalRecaudado = new JLabel("Bs. 0.00");
    private final JLabel lblSaldoPorCobrar = new JLabel("Bs. 0.00");
    private final JLabel lblEgresosJurados = new JLabel("Bs. 0.00");
    private final JLabel lblBalanceNeto = new JLabel("Bs. 0.00");

    private final JTextField txtBuscar = new JTextField(16);
    private final JComboBox<String> cmbFiltroEstado = new JComboBox<>();
    private final DefaultTableModel modeloTabla;
    private final JTable tablaObligaciones;

    private final JLabel lblPendientesResumen = new JLabel("Obligaciones pendientes: 0");
    private final JButton btnAnterior = UiTheme.crearBotonSecundario("◀ Anterior");
    private final JLabel lblPaginacion = new JLabel("Página 1 de 1 (0 obligaciones)");
    private final JButton btnSiguiente = UiTheme.crearBotonSecundario("Siguiente ▶");

    private int paginaActual = 1;
    private transient List<ObligacionPago> obligacionesPaginaActual = new ArrayList<>();

    public ContabilidadPanel(ContabilidadService contabilidadService,
                             ProyectoService proyectoService,
                             ParticipanteService participanteService) {
        this.contabilidadService = Objects.requireNonNull(
                contabilidadService, "El servicio de contabilidad es obligatorio.");
        this.proyectoService = Objects.requireNonNull(
                proyectoService, "El servicio de proyectos es obligatorio.");
        this.participanteService = Objects.requireNonNull(
                participanteService, "El servicio de participantes es obligatorio.");

        this.modeloTabla = UiTheme.crearModeloNoEditable(COLUMNAS_OBLIGACIONES);
        this.tablaObligaciones = new JTable(modeloTabla);

        configurarInterfaz();
    }

    public void cargarDatos() {
        try {
            actualizarTarjetasFinancieras();
            cargarPaginaObligaciones();
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al cargar datos de contabilidad", ex);
        }
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        add(crearPanelSuperior(), BorderLayout.NORTH);

        UiTheme.estilizarTabla(tablaObligaciones);
        configurarAnchosColumnas();
        add(UiTheme.crearScrollConBorde(tablaObligaciones), BorderLayout.CENTER);

        add(crearBarraPaginacion(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel contenedor = new JPanel(new BorderLayout(8, 8));
        contenedor.setBackground(UiTheme.COLOR_FONDO);

        contenedor.add(
                UiTheme.crearTituloPanel("Contabilidad y Trámites de Titulación"),
                BorderLayout.NORTH);
        contenedor.add(crearPanelTarjetasFinancieras(), BorderLayout.CENTER);
        contenedor.add(crearBarraControles(), BorderLayout.SOUTH);

        return contenedor;
    }

    private JPanel crearPanelTarjetasFinancieras() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setBackground(UiTheme.COLOR_FONDO);

        grid.add(crearTarjetaFinanciera("Total Recaudado (Bs.)", lblTotalRecaudado, COLOR_RECAUDADO));
        grid.add(crearTarjetaFinanciera("Saldo por Cobrar (Bs.)", lblSaldoPorCobrar, COLOR_POR_COBRAR));
        grid.add(crearTarjetaFinanciera("Egresos Jurados (Bs.)", lblEgresosJurados, COLOR_EGRESOS));
        grid.add(crearTarjetaFinanciera("Balance Neto (Bs.)", lblBalanceNeto, COLOR_BALANCE));

        return grid;
    }

    private JPanel crearTarjetaFinanciera(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(UiTheme.COLOR_SUPERFICIE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, colorAcento),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 1, 1, UiTheme.COLOR_BORDE),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12))));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(UiTheme.FUENTE_NORMAL);
        lblTitulo.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);

        lblValor.setFont(FUENTE_KPI_VALOR);
        lblValor.setForeground(colorAcento);

        tarjeta.add(lblTitulo);
        tarjeta.add(lblValor);
        return tarjeta;
    }

    private JPanel crearBarraControles() {
        JPanel barra = UiTheme.crearBarraAcciones();

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblBuscar);

        txtBuscar.setToolTipText("Filtrar por código de proyecto, estudiante o concepto");
        txtBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(txtBuscar);

        JLabel lblEstado = new JLabel("Estado:");
        lblEstado.setFont(UiTheme.FUENTE_NEGRITA);
        barra.add(lblEstado);

        cmbFiltroEstado.addItem(FILTRO_TODOS);
        for (EstadoPago estado : EstadoPago.values()) {
            cmbFiltroEstado.addItem(estado.name());
        }
        cmbFiltroEstado.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(cmbFiltroEstado);

        JButton btnBuscar = UiTheme.crearBotonSecundario("Buscar");
        btnBuscar.addActionListener(e -> ejecutarBusquedaDesdeInicio());
        barra.add(btnBuscar);

        JButton btnCobrar = UiTheme.crearBotonPrimario("Cobrar / Registrar Pago");
        btnCobrar.addActionListener(e -> abrirDialogoCobrarPago());
        barra.add(btnCobrar);

        JButton btnEgreso = UiTheme.crearBotonSecundario("Egreso Jurado");
        btnEgreso.addActionListener(e -> abrirDialogoEgresoJurado());
        barra.add(btnEgreso);

        JButton btnLibroDiario = UiTheme.crearBotonSecundario("Libro Diario");
        btnLibroDiario.addActionListener(e -> abrirDialogoLibroDiario());
        barra.add(btnLibroDiario);

        return barra;
    }

    private JPanel crearBarraPaginacion() {
        JPanel pie = new JPanel(new BorderLayout(8, 0));
        pie.setBackground(UiTheme.COLOR_FONDO);

        lblPendientesResumen.setFont(UiTheme.FUENTE_NORMAL);
        lblPendientesResumen.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        pie.add(lblPendientesResumen, BorderLayout.WEST);

        JPanel controlesPagina = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        controlesPagina.setBackground(UiTheme.COLOR_FONDO);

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

        controlesPagina.add(btnAnterior);
        controlesPagina.add(lblPaginacion);
        controlesPagina.add(btnSiguiente);
        pie.add(controlesPagina, BorderLayout.EAST);

        return pie;
    }

    private void configurarAnchosColumnas() {
        tablaObligaciones.getColumnModel().getColumn(0).setPreferredWidth(45);
        tablaObligaciones.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablaObligaciones.getColumnModel().getColumn(2).setPreferredWidth(185);
        tablaObligaciones.getColumnModel().getColumn(3).setPreferredWidth(210);
        tablaObligaciones.getColumnModel().getColumn(4).setPreferredWidth(90);
        tablaObligaciones.getColumnModel().getColumn(5).setPreferredWidth(90);
        tablaObligaciones.getColumnModel().getColumn(6).setPreferredWidth(90);
        tablaObligaciones.getColumnModel().getColumn(7).setPreferredWidth(95);
        tablaObligaciones.getColumnModel().getColumn(8).setPreferredWidth(95);
    }

    private void ejecutarBusquedaDesdeInicio() {
        paginaActual = 1;
        cargarDatos();
    }

    private void actualizarTarjetasFinancieras() {
        ResumenFinancieroGlobalDTO resumen = contabilidadService.obtenerResumenFinancieroGlobal();
        lblTotalRecaudado.setText("Bs. " + formatearMontoVisual(resumen.totalRecaudado()));
        lblSaldoPorCobrar.setText("Bs. " + formatearMontoVisual(resumen.saldoPorCobrar()));
        lblEgresosJurados.setText("Bs. " + formatearMontoVisual(resumen.totalEgresos()));
        lblBalanceNeto.setText("Bs. " + formatearMontoVisual(resumen.balanceNeto()));
        lblPendientesResumen.setText(
                "Obligaciones con saldo pendiente: " + resumen.obligacionesPendientes());
    }

    private void cargarPaginaObligaciones() {
        EstadoPago estadoSeleccionado = obtenerEstadoSeleccionado();
        String filtro = txtBuscar.getText();
        PaginaResultadoDTO<ObligacionPago> pagina = contabilidadService.listarObligacionesPaginado(
                filtro, estadoSeleccionado, paginaActual, TAMANO_PAGINA);

        if (paginaActual > pagina.totalPaginas()) {
            paginaActual = pagina.totalPaginas();
            pagina = contabilidadService.listarObligacionesPaginado(
                    filtro, estadoSeleccionado, paginaActual, TAMANO_PAGINA);
        }

        obligacionesPaginaActual = new ArrayList<>(pagina.items());
        modeloTabla.setRowCount(0);
        for (ObligacionPago obligacion : obligacionesPaginaActual) {
            modeloTabla.addRow(new Object[]{
                    obligacion.getId(),
                    UiTheme.formatearTextoSeguro(obligacion.getCodigoProyecto()),
                    UiTheme.formatearTextoSeguro(obligacion.getNombreEstudiante()),
                    UiTheme.formatearTextoSeguro(obligacion.getNombreConcepto()),
                    formatearMontoTabla(obligacion.getMontoTotal()),
                    formatearMontoTabla(obligacion.getMontoPagado()),
                    formatearMontoTabla(obligacion.getSaldoPendiente()),
                    UiTheme.formatearFecha(obligacion.getFechaVencimiento()),
                    obligacion.getEstadoPago().name()
            });
        }

        lblPaginacion.setText(
                "Página " + pagina.paginaActual() + " de " + pagina.totalPaginas()
                        + " (" + pagina.totalRegistros() + " obligaciones)");
        btnAnterior.setEnabled(pagina.tieneAnterior());
        btnSiguiente.setEnabled(pagina.tieneSiguiente());
    }

    private EstadoPago obtenerEstadoSeleccionado() {
        String seleccionado = (String) cmbFiltroEstado.getSelectedItem();
        if (seleccionado == null || FILTRO_TODOS.equals(seleccionado)) {
            return null;
        }
        return EstadoPago.valueOf(seleccionado);
    }

    private ObligacionPago obtenerObligacionSeleccionada() {
        int fila = tablaObligaciones.getSelectedRow();
        if (fila < 0) {
            UiTheme.mostrarAdvertencia(this, "Seleccione una obligación de la tabla para cobrar.");
            return null;
        }
        int idObligacion = (Integer) modeloTabla.getValueAt(fila, 0);
        for (ObligacionPago obligacion : obligacionesPaginaActual) {
            if (obligacion.getId() == idObligacion) {
                return obligacion;
            }
        }
        UiTheme.mostrarAdvertencia(this, "No se encontró la obligación seleccionada. Actualice la tabla.");
        return null;
    }

    private void abrirDialogoCobrarPago() {
        ObligacionPago obligacion = obtenerObligacionSeleccionada();
        if (obligacion == null) {
            return;
        }
        EstadoPago estado = obligacion.getEstadoPago();
        if (estado == EstadoPago.PAGADO || estado == EstadoPago.ANULADO || estado == EstadoPago.EXONERADO) {
            UiTheme.mostrarAdvertencia(
                    this,
                    "La obligación #" + obligacion.getId()
                            + " se encuentra en estado " + estado.name() + " y no admite nuevos pagos.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(owner, "Cobrar / Registrar Pago", JDialog.ModalityType.APPLICATION_MODAL);

        JPanel formulario = crearPanelFormularioBase();
        JLabel lblProyecto = new JLabel(UiTheme.formatearTextoSeguro(obligacion.getCodigoProyecto()));
        JLabel lblEstudiante = new JLabel(UiTheme.formatearTextoSeguro(obligacion.getNombreEstudiante()));
        JLabel lblConcepto = new JLabel(UiTheme.formatearTextoSeguro(obligacion.getNombreConcepto()));
        JLabel lblSaldoActual = new JLabel("Bs. " + formatearMontoTabla(obligacion.getSaldoPendiente()));
        lblSaldoActual.setFont(UiTheme.FUENTE_NEGRITA);
        lblSaldoActual.setForeground(COLOR_POR_COBRAR);

        JTextField txtMonto = new JTextField(formatearMontoTabla(obligacion.getSaldoPendiente()), 14);
        JComboBox<MetodoPago> cmbMetodo = new JComboBox<>(MetodoPago.values());
        JTextField txtObservacion = new JTextField(24);

        int fila = 0;
        agregarFila(formulario, fila++, "Proyecto:", lblProyecto);
        agregarFila(formulario, fila++, "Estudiante:", lblEstudiante);
        agregarFila(formulario, fila++, "Concepto:", lblConcepto);
        agregarFila(formulario, fila++, "Saldo Actual:", lblSaldoActual);
        agregarFila(formulario, fila++, "Monto a Cobrar (Bs.):", txtMonto);
        agregarFila(formulario, fila++, "Método de Pago:", cmbMetodo);
        agregarFila(formulario, fila, "Observación (opcional):", txtObservacion);

        JButton btnGuardar = UiTheme.crearBotonPrimario("Registrar Pago");
        btnGuardar.addActionListener(e -> {
            try {
                BigDecimal monto = parsearMontoPositivo(txtMonto.getText(), "Monto a cobrar");
                MetodoPago metodo = (MetodoPago) cmbMetodo.getSelectedItem();
                PagoProyecto pago = contabilidadService.registrarPago(
                        obligacion.getId(), monto, metodo, txtObservacion.getText());
                UiTheme.mostrarExito(
                        dialogo,
                        "Pago registrado correctamente.\n"
                                + "Número de Recibo: " + pago.getNumeroRecibo() + "\n"
                                + "Monto Abonado: Bs. " + formatearMontoTabla(pago.getMontoAbonado()) + "\n"
                                + "Método: " + pago.getMetodoPago().name());
                dialogo.dispose();
                cargarDatos();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo registrar el pago", ex);
            }
        });

        mostrarDialogoFormulario(dialogo, "Cobro de Obligación #" + obligacion.getId(), formulario, btnGuardar);
    }

    private void abrirDialogoEgresoJurado() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner, "Registrar Egreso — Honorarios de Jurado", JDialog.ModalityType.APPLICATION_MODAL);

        JTextField txtFiltroProyecto = new JTextField(14);
        JButton btnFiltrarProyecto = UiTheme.crearBotonSecundario("Filtrar");
        JComboBox<Proyecto> cmbProyecto = new JComboBox<>();
        cmbProyecto.setRenderer(UiTheme.crearRendererTexto(
                p -> p.getCodigoProyecto() + " - " + truncarTexto(p.getTitulo(), 40),
                "(Sin proyectos)"));

        JTextField txtFiltroDocente = new JTextField(14);
        JButton btnFiltrarDocente = UiTheme.crearBotonSecundario("Filtrar");
        JComboBox<Docente> cmbDocente = new JComboBox<>();
        cmbDocente.setRenderer(UiTheme.crearRendererTexto(
                d -> d.getGradoAcademico() + " " + d.getNombreCompleto(),
                "(Sin docentes)"));

        JTextField txtMonto = new JTextField("350.00", 14);
        JTextField txtGlosa = new JTextField("Honorarios por evaluación como jurado de defensa", 26);

        Runnable cargarProyectos = () -> {
            try {
                PaginaResultadoDTO<Proyecto> pagina = proyectoService.listarProyectosPaginado(
                        txtFiltroProyecto.getText(), null, 1, LIMITE_COMBO_FILTRO);
                cmbProyecto.removeAllItems();
                for (Proyecto proyecto : pagina.items()) {
                    cmbProyecto.addItem(proyecto);
                }
            } catch (PersistenciaException | ReglaNegocioException ex) {
                UiTheme.mostrarError(dialogo, "Error al filtrar proyectos", ex);
            }
        };

        Runnable cargarDocentes = () -> {
            try {
                PaginaResultadoDTO<Docente> pagina = participanteService.listarDocentesPaginado(
                        txtFiltroDocente.getText(), 1, LIMITE_COMBO_FILTRO);
                cmbDocente.removeAllItems();
                for (Docente docente : pagina.items()) {
                    cmbDocente.addItem(docente);
                }
            } catch (PersistenciaException | ReglaNegocioException ex) {
                UiTheme.mostrarError(dialogo, "Error al filtrar docentes", ex);
            }
        };

        btnFiltrarProyecto.addActionListener(e -> cargarProyectos.run());
        txtFiltroProyecto.addActionListener(e -> cargarProyectos.run());
        btnFiltrarDocente.addActionListener(e -> cargarDocentes.run());
        txtFiltroDocente.addActionListener(e -> cargarDocentes.run());

        cargarProyectos.run();
        cargarDocentes.run();

        JPanel panelFiltroProyecto = crearPanelFiltroCombo(txtFiltroProyecto, btnFiltrarProyecto, cmbProyecto);
        JPanel panelFiltroDocente = crearPanelFiltroCombo(txtFiltroDocente, btnFiltrarDocente, cmbDocente);

        JPanel formulario = crearPanelFormularioBase();
        int fila = 0;
        agregarFila(formulario, fila++, "Proyecto:", panelFiltroProyecto);
        agregarFila(formulario, fila++, "Docente Jurado:", panelFiltroDocente);
        agregarFila(formulario, fila++, "Monto del Egreso (Bs.):", txtMonto);
        agregarFila(formulario, fila, "Glosa / Concepto:", txtGlosa);

        JButton btnGuardar = UiTheme.crearBotonPrimario("Registrar Egreso");
        btnGuardar.addActionListener(e -> {
            try {
                Proyecto proyecto = (Proyecto) cmbProyecto.getSelectedItem();
                if (proyecto == null) {
                    throw new ReglaNegocioException("Debe seleccionar un proyecto.");
                }
                Docente docente = (Docente) cmbDocente.getSelectedItem();
                if (docente == null) {
                    throw new ReglaNegocioException("Debe seleccionar un docente jurado.");
                }
                BigDecimal monto = parsearMontoPositivo(txtMonto.getText(), "Monto del egreso");
                MovimientoContable movimiento = contabilidadService.registrarEgresoJurado(
                        proyecto.getId(), docente.getId(), monto, txtGlosa.getText());
                UiTheme.mostrarExito(
                        dialogo,
                        "Egreso registrado en el Libro Diario.\n"
                                + "Asiento #" + movimiento.getId()
                                + " | Proyecto: " + proyecto.getCodigoProyecto()
                                + " | Haber: Bs. " + formatearMontoTabla(movimiento.getHaber()));
                dialogo.dispose();
                cargarDatos();
            } catch (ReglaNegocioException | EntidadNoEncontradaException
                     | PersistenciaException | IllegalArgumentException ex) {
                UiTheme.mostrarError(dialogo, "No se pudo registrar el egreso", ex);
            }
        });

        mostrarDialogoFormulario(dialogo, "Egreso por Honorarios de Jurado", formulario, btnGuardar);
    }

    private void abrirDialogoLibroDiario() {
        List<MovimientoContable> movimientos;
        try {
            movimientos = contabilidadService.listarLibroDiario(LIMITE_LIBRO_DIARIO);
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al consultar libro diario", ex);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(
                owner, "Libro Diario Contable (Últimos " + LIMITE_LIBRO_DIARIO + " Movimientos)",
                JDialog.ModalityType.APPLICATION_MODAL);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBackground(UiTheme.COLOR_FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        contenido.add(UiTheme.crearTituloPanel("Libro Diario Contable"), BorderLayout.NORTH);

        DefaultTableModel modeloDiario = UiTheme.crearModeloNoEditable(COLUMNAS_LIBRO_DIARIO);
        for (MovimientoContable mov : movimientos) {
            modeloDiario.addRow(new Object[]{
                    UiTheme.formatearFechaHora(mov.getFechaMovimiento()),
                    UiTheme.formatearTextoSeguro(mov.getCodigoProyecto()),
                    mov.getCuentaContable(),
                    mov.getTipoMovimiento().name(),
                    mov.getConceptoGlosa(),
                    formatearMontoTabla(mov.getDebe()),
                    formatearMontoTabla(mov.getHaber())
            });
        }

        JTable tablaDiario = new JTable(modeloDiario);
        UiTheme.estilizarTabla(tablaDiario);
        tablaDiario.getColumnModel().getColumn(0).setPreferredWidth(125);
        tablaDiario.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablaDiario.getColumnModel().getColumn(2).setPreferredWidth(230);
        tablaDiario.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaDiario.getColumnModel().getColumn(4).setPreferredWidth(270);
        tablaDiario.getColumnModel().getColumn(5).setPreferredWidth(85);
        tablaDiario.getColumnModel().getColumn(6).setPreferredWidth(85);

        contenido.add(UiTheme.crearScrollConBorde(tablaDiario), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(UiTheme.COLOR_FONDO);

        JLabel lblConteo = new JLabel("Asientos mostrados: " + movimientos.size());
        lblConteo.setFont(UiTheme.FUENTE_NORMAL);
        lblConteo.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        pie.add(lblConteo, BorderLayout.WEST);

        JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelCerrar.setBackground(UiTheme.COLOR_FONDO);
        JButton btnCerrar = UiTheme.crearBotonPrimario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        panelCerrar.add(btnCerrar);
        pie.add(panelCerrar, BorderLayout.EAST);

        contenido.add(pie, BorderLayout.SOUTH);

        dialogo.setContentPane(contenido);
        dialogo.setSize(new Dimension(1020, 480));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private static JPanel crearPanelFiltroCombo(JTextField txtFiltro, JButton btnFiltrar, JComboBox<?> combo) {
        JPanel panel = new JPanel(new BorderLayout(6, 4));
        panel.setBackground(UiTheme.COLOR_SUPERFICIE);

        JPanel filaBusqueda = new JPanel(new BorderLayout(6, 0));
        filaBusqueda.setBackground(UiTheme.COLOR_SUPERFICIE);
        txtFiltro.setToolTipText("Escriba para buscar y presione Filtrar");
        filaBusqueda.add(txtFiltro, BorderLayout.CENTER);
        filaBusqueda.add(btnFiltrar, BorderLayout.EAST);

        panel.add(filaBusqueda, BorderLayout.NORTH);
        panel.add(combo, BorderLayout.CENTER);
        return panel;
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
        dialogo.setMinimumSize(new Dimension(540, 340));
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private static void agregarFila(JPanel panel, int fila, String etiqueta, JComponent campo) {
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
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(6, 0, 6, 4);
        panel.add(campo, gbcCampo);
    }

    private static BigDecimal parsearMontoPositivo(String texto, String nombreCampo) {
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        String normalizado = texto.trim().replace(',', '.');
        try {
            BigDecimal monto = new BigDecimal(normalizado).setScale(2, RoundingMode.HALF_UP);
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ReglaNegocioException("El campo '" + nombreCampo + "' debe ser mayor que cero.");
            }
            return monto;
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException(
                    "Formato numérico inválido en '" + nombreCampo + "'. Ejemplo válido: 350.00", ex);
        }
    }

    private static String formatearMontoTabla(BigDecimal monto) {
        BigDecimal seguro = monto == null ? BigDecimal.ZERO : monto;
        return seguro.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String formatearMontoVisual(BigDecimal monto) {
        BigDecimal seguro = monto == null ? BigDecimal.ZERO : monto;
        return String.format(Locale.US, "%,.2f", seguro.setScale(2, RoundingMode.HALF_UP));
    }

    private static String truncarTexto(String texto, int maximo) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, maximo - 3) + "...";
    }
}
