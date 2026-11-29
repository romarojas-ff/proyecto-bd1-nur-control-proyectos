package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.service.SeguridadService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.Arrays;
import java.util.Objects;

/**
 * Ventana modal de inicio de sesión institucional (Universidad NUR).
 * Valida credenciales a través de {@link SeguridadService} sin acoplarse a detalles JDBC.
 */
public final class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final Color COLOR_FONDO_AYUDA = new Color(0xED, 0xF2, 0xF7);
    private static final Color COLOR_SUBTITULO_HEADER = new Color(0xCB, 0xD5, 0xE0);

    private final transient SeguridadService seguridadService;

    private final JTextField txtUsuario = new JTextField(22);
    private final JPasswordField txtPassword = new JPasswordField(22);
    private boolean autenticado;

    public LoginDialog(Window owner, SeguridadService seguridadService) {
        super(owner, "Iniciar Sesión — Universidad NUR", ModalityType.APPLICATION_MODAL);
        this.seguridadService = Objects.requireNonNull(
                seguridadService, "El servicio de seguridad es obligatorio.");

        configurarDialogo();
    }

    public boolean isAutenticado() {
        return autenticado;
    }

    private void configurarDialogo() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(UiTheme.COLOR_FONDO);

        raiz.add(crearEncabezado(), BorderLayout.NORTH);
        raiz.add(crearCuerpoFormulario(), BorderLayout.CENTER);
        raiz.add(crearBarraBotones(), BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setMinimumSize(new Dimension(440, 320));
        setLocationRelativeTo(getOwner());
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        encabezado.setBackground(UiTheme.COLOR_PRIMARIO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblTitulo = new JLabel("UNIVERSIDAD NUR");
        lblTitulo.setFont(UiTheme.FUENTE_TITULO_APP);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Sistema de Control de Proyectos Académicos — Acceso Seguro");
        lblSubtitulo.setFont(UiTheme.FUENTE_SUBTITULO_APP);
        lblSubtitulo.setForeground(COLOR_SUBTITULO_HEADER);

        encabezado.add(lblTitulo);
        encabezado.add(lblSubtitulo);
        return encabezado;
    }

    private JPanel crearCuerpoFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setBackground(UiTheme.COLOR_FONDO);
        contenedor.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(UiTheme.COLOR_SUPERFICIE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        txtUsuario.setFont(UiTheme.FUENTE_NORMAL);
        txtPassword.setFont(UiTheme.FUENTE_NORMAL);
        txtUsuario.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> intentarAutenticacion());

        agregarCampo(formulario, 0, "Usuario:", txtUsuario);
        agregarCampo(formulario, 1, "Contraseña:", txtPassword);

        contenedor.add(formulario, BorderLayout.CENTER);
        contenedor.add(crearPanelCuentasDemo(), BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelCuentasDemo() {
        JPanel ayuda = new JPanel();
        ayuda.setLayout(new BoxLayout(ayuda, BoxLayout.Y_AXIS));
        ayuda.setBackground(COLOR_FONDO_AYUDA);
        ayuda.setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        Font fuenteNota = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
        Font fuenteNotaNegrita = new Font(Font.SANS_SERIF, Font.BOLD, 11);

        JLabel lblTituloNota = new JLabel("Cuentas de acceso demo:");
        lblTituloNota.setFont(fuenteNotaNegrita);
        lblTituloNota.setForeground(UiTheme.COLOR_PRIMARIO);

        JLabel lblCuentas = new JLabel(
                "coordinador / Nur2026!   |   contabilidad / Cont2026!   |   docente / Doc2026!");
        lblCuentas.setFont(fuenteNota);
        lblCuentas.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);

        ayuda.add(lblTituloNota);
        ayuda.add(lblCuentas);
        return ayuda;
    }

    private JPanel crearBarraBotones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        barra.setBackground(UiTheme.COLOR_FONDO);
        barra.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 14));

        JButton btnSalir = UiTheme.crearBotonSecundario("Salir");
        btnSalir.addActionListener(e -> {
            autenticado = false;
            dispose();
        });

        JButton btnIngresar = UiTheme.crearBotonPrimario("Ingresar");
        btnIngresar.addActionListener(e -> intentarAutenticacion());
        getRootPane().setDefaultButton(btnIngresar);

        barra.add(btnSalir);
        barra.add(btnIngresar);
        return barra;
    }

    private void intentarAutenticacion() {
        String usuario = txtUsuario.getText();
        char[] passwordChars = txtPassword.getPassword();
        try {
            seguridadService.iniciarSesion(usuario, new String(passwordChars));
            autenticado = true;
            dispose();
        } catch (ReglaNegocioException ex) {
            UiTheme.mostrarAdvertencia(this, ex.getMessage());
            txtPassword.setText("");
            if (usuario == null || usuario.isBlank()) {
                txtUsuario.requestFocusInWindow();
            } else {
                txtPassword.requestFocusInWindow();
            }
        } catch (PersistenciaException ex) {
            UiTheme.mostrarError(this, "Error de autenticación", ex);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    private static void agregarCampo(JPanel panel, int fila, String etiqueta, JTextField campo) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = fila;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(6, 4, 6, 12);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(UiTheme.FUENTE_NEGRITA);
        lbl.setForeground(UiTheme.COLOR_TEXTO);
        panel.add(lbl, gbcLabel);

        GridBagConstraints gbcCampo = new GridBagConstraints();
        gbcCampo.gridx = 1;
        gbcCampo.gridy = fila;
        gbcCampo.weightx = 1.0;
        gbcCampo.fill = GridBagConstraints.HORIZONTAL;
        gbcCampo.insets = new Insets(6, 0, 6, 4);
        panel.add(campo, gbcCampo);
    }
}
