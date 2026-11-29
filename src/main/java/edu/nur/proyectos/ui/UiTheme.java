package edu.nur.proyectos.ui;

import edu.nur.proyectos.exception.EntidadNoEncontradaException;
import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Function;
import javax.swing.JOptionPane;

/**
 * Utilidad centralizada de estilos, paleta institucional NUR, componentes Swing reutilizables
 * y presentación consistente de mensajes de usuario.
 */
public final class UiTheme {

    public static final Color COLOR_PRIMARIO = new Color(0x1B, 0x36, 0x5D);
    public static final Color COLOR_ACENTO = new Color(0x2B, 0x6C, 0xB0);
    public static final Color COLOR_FONDO = new Color(0xF4, 0xF6, 0xF9);
    public static final Color COLOR_SUPERFICIE = Color.WHITE;
    public static final Color COLOR_TEXTO = new Color(0x1A, 0x20, 0x2C);
    public static final Color COLOR_TEXTO_SECUNDARIO = new Color(0x4A, 0x55, 0x68);
    public static final Color COLOR_BORDE = new Color(0xCB, 0xD5, 0xE0);
    public static final Color COLOR_SELECCION = new Color(0xD6, 0xE6, 0xF5);

    public static final Font FUENTE_TITULO_APP = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO_APP = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FUENTE_TITULO_PANEL = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FUENTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FUENTE_MONOSPACED = new Font("Consolas", Font.PLAIN, 13);

    public static final String VALOR_VACIO = "-";

    private static final String LOOK_AND_FEEL_NIMBUS = "Nimbus";
    private static final int ALTURA_FILA_TABLA = 26;
    private static final int ALTURA_ENCABEZADO_TABLA = 30;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private UiTheme() {
        // Clase utilitaria no instanciable.
    }

    /**
     * Aplica el Look & Feel Nimbus con respaldo automático al Look & Feel del sistema operativo.
     */
    public static void aplicarLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (LOOK_AND_FEEL_NIMBUS.equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    configurarColoresBaseNimbus();
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException ignored) {
            // Se mantiene el Look & Feel por defecto de la JVM si ninguno está disponible.
        }
    }

    private static void configurarColoresBaseNimbus() {
        UIManager.put("control", COLOR_FONDO);
        UIManager.put("nimbusBase", COLOR_PRIMARIO);
        UIManager.put("nimbusFocus", COLOR_ACENTO);
        UIManager.put("nimbusSelectionBackground", COLOR_ACENTO);
        UIManager.put("text", COLOR_TEXTO);
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_NEGRITA);
        boton.setBackground(COLOR_ACENTO);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_PRIMARIO, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        return boton;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_NORMAL);
        boton.setBackground(COLOR_SUPERFICIE);
        boton.setForeground(COLOR_PRIMARIO);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        return boton;
    }

    public static JLabel crearTituloPanel(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(FUENTE_TITULO_PANEL);
        titulo.setForeground(COLOR_PRIMARIO);
        return titulo;
    }

    public static JLabel crearSubtituloSeccion(String texto) {
        JLabel subtitulo = new JLabel(texto);
        subtitulo.setFont(FUENTE_SUBTITULO);
        subtitulo.setForeground(COLOR_PRIMARIO);
        return subtitulo;
    }

    public static void estilizarTabla(JTable tabla) {
        Objects.requireNonNull(tabla, "La tabla a estilizar es obligatoria.");
        tabla.setFont(FUENTE_NORMAL);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setBackground(COLOR_SUPERFICIE);
        tabla.setRowHeight(ALTURA_FILA_TABLA);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(COLOR_SELECCION);
        tabla.setSelectionForeground(COLOR_PRIMARIO);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        if (header != null) {
            header.setFont(FUENTE_NEGRITA);
            header.setBackground(COLOR_PRIMARIO);
            header.setForeground(Color.WHITE);
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, ALTURA_ENCABEZADO_TABLA));
        }
    }

    public static DefaultTableModel crearModeloNoEditable(String[] columnas) {
        Objects.requireNonNull(columnas, "El arreglo de columnas es obligatorio.");
        return new ModeloTablaNoEditable(columnas);
    }

    public static JScrollPane crearScrollConBorde(Component componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(crearBordeLinea());
        scroll.getViewport().setBackground(COLOR_SUPERFICIE);
        return scroll;
    }

    public static Border crearBordeLinea() {
        return BorderFactory.createLineBorder(COLOR_BORDE, 1);
    }

    public static JPanel crearBarraAcciones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        barra.setBackground(COLOR_FONDO);
        return barra;
    }

    public static <T> ListCellRenderer<T> crearRendererTexto(Function<T, String> formateador, String textoNulo) {
        Objects.requireNonNull(formateador, "El formateador de texto es obligatorio.");
        DefaultListCellRenderer delegado = new DefaultListCellRenderer();
        return (list, value, index, isSelected, cellHasFocus) -> {
            String etiqueta = value == null ? textoNulo : formateador.apply(value);
            return delegado.getListCellRendererComponent(list, etiqueta, index, isSelected, cellHasFocus);
        };
    }

    public static void mostrarError(Component padre, String titulo, Throwable error) {
        String tituloSeguro = (titulo == null || titulo.isBlank()) ? "Error del Sistema" : titulo;
        String mensaje = construirMensajeAmigable(error);
        int tipoMensaje = (error instanceof ReglaNegocioException || error instanceof IllegalArgumentException)
                ? JOptionPane.WARNING_MESSAGE
                : JOptionPane.ERROR_MESSAGE;
        JOptionPane.showMessageDialog(padre, mensaje, tituloSeguro, tipoMensaje);
    }

    public static void mostrarExito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(
                padre,
                mensaje,
                "Operación Exitosa",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarAdvertencia(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(
                padre,
                mensaje,
                "Atención",
                JOptionPane.WARNING_MESSAGE);
    }

    public static String formatearFecha(LocalDate fecha) {
        return fecha == null ? VALOR_VACIO : fecha.format(FORMATO_FECHA);
    }

    public static String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora == null ? VALOR_VACIO : fechaHora.format(FORMATO_FECHA_HORA);
    }

    public static String formatearTextoSeguro(String texto) {
        return (texto == null || texto.isBlank()) ? VALOR_VACIO : texto;
    }

    private static String construirMensajeAmigable(Throwable error) {
        if (error == null) {
            return "Ocurrió un error inesperado en la operación.";
        }
        String detalle = (error.getMessage() == null || error.getMessage().isBlank())
                ? error.getClass().getSimpleName()
                : error.getMessage();

        if (error instanceof ReglaNegocioException || error instanceof IllegalArgumentException) {
            return "Validación de negocio:\n" + detalle;
        }
        if (error instanceof EntidadNoEncontradaException) {
            return "Registro no encontrado:\n" + detalle;
        }
        if (error instanceof PersistenciaException) {
            return "Error de acceso a la base de datos:\n" + detalle;
        }
        return "Error inesperado:\n" + detalle;
    }

    private static final class ModeloTablaNoEditable extends DefaultTableModel {

        private static final long serialVersionUID = 1L;

        private ModeloTablaNoEditable(String[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
