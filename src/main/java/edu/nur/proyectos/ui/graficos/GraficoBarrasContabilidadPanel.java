package edu.nur.proyectos.ui.graficos;

import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Gráfico 1 (Contabilidad): Barras agrupadas comparando el monto Recaudado (Bs.)
 * frente al Saldo por Cobrar (Bs.) por cada modalidad de graduación.
 */
public final class GraficoBarrasContabilidadPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color COLOR_RECAUDADO = new Color(21, 128, 61);
    private static final Color COLOR_POR_COBRAR = new Color(217, 119, 6);
    private static final Color COLOR_GRILLA = new Color(226, 232, 240);
    private static final int LINEAS_GRILLA = 4;

    private transient List<ResumenContableModalidadDTO> datos = List.of();

    public GraficoBarrasContabilidadPanel() {
        setBackground(UiTheme.COLOR_SUPERFICIE);
        setPreferredSize(new Dimension(760, 290));
        setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    public void actualizarDatos(List<ResumenContableModalidadDTO> nuevosDatos) {
        this.datos = nuevosDatos == null ? List.of() : List.copyOf(nuevosDatos);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            configurarCalidad(g2);
            dibujarTituloYLeyenda(g2);

            if (datos.isEmpty()) {
                dibujarMensajeVacio(g2, "Sin datos contables disponibles.");
                return;
            }
            dibujarBarrasAgrupadas(g2);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarTituloYLeyenda(Graphics2D g2) {
        g2.setColor(UiTheme.COLOR_PRIMARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g2.drawString("1. Contabilidad por Modalidad: Recaudado vs. Saldo por Cobrar (Bs.)", 14, 22);

        dibujarItemLeyenda(g2, 16, 31, COLOR_RECAUDADO, "Recaudado (Bs.)");
        dibujarItemLeyenda(g2, 152, 31, COLOR_POR_COBRAR, "Por Cobrar (Bs.)");
    }

    private void dibujarBarrasAgrupadas(Graphics2D g2) {
        int margenIzq = 78;
        int margenDer = 24;
        int margenSup = 58;
        int margenInf = 48;

        int anchoArea = Math.max(120, getWidth() - margenIzq - margenDer);
        int altoArea = Math.max(90, getHeight() - margenSup - margenInf);
        int baseY = margenSup + altoArea;

        double maxValor = calcularMaximoValor();
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.US);

        // Grilla horizontal y eje Y
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        FontMetrics fmY = g2.getFontMetrics();
        for (int i = 0; i <= LINEAS_GRILLA; i++) {
            double fraccion = (double) i / LINEAS_GRILLA;
            int y = baseY - (int) Math.round(altoArea * fraccion);
            g2.setColor(COLOR_GRILLA);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(margenIzq, y, margenIzq + anchoArea, y);

            long valorEtiqueta = Math.round(maxValor * fraccion);
            String txt = "Bs." + fmt.format(valorEtiqueta);
            g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
            g2.drawString(txt, margenIzq - fmY.stringWidth(txt) - 8, y + 4);
        }

        // Eje base
        g2.setColor(UiTheme.COLOR_BORDE);
        g2.drawLine(margenIzq, baseY, margenIzq + anchoArea, baseY);

        int cantidad = datos.size();
        int anchoGrupo = anchoArea / cantidad;
        int anchoBarra = Math.max(18, Math.min(46, (anchoGrupo - 34) / 2));
        int separacionBarras = 6;

        for (int i = 0; i < cantidad; i++) {
            ResumenContableModalidadDTO item = datos.get(i);
            int centroX = margenIzq + i * anchoGrupo + anchoGrupo / 2;
            int xRec = centroX - anchoBarra - separacionBarras / 2;
            int xCob = centroX + separacionBarras / 2;

            double recaudado = aDouble(item.totalRecaudado());
            double porCobrar = aDouble(item.saldoPorCobrar());

            dibujarBarra(g2, xRec, baseY, anchoBarra, altoArea, recaudado, maxValor, COLOR_RECAUDADO, fmt);
            dibujarBarra(g2, xCob, baseY, anchoBarra, altoArea, porCobrar, maxValor, COLOR_POR_COBRAR, fmt);

            // Etiqueta de modalidad en eje X
            String nombre = acortarTexto(item.modalidad(), 22);
            g2.setColor(UiTheme.COLOR_TEXTO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            FontMetrics fmX = g2.getFontMetrics();
            g2.drawString(nombre, centroX - fmX.stringWidth(nombre) / 2, baseY + 18);

            String sub = item.totalProyectos() + " proy.";
            g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(sub, centroX - fmSub.stringWidth(sub) / 2, baseY + 32);
        }
    }

    private void dibujarBarra(Graphics2D g2, int x, int baseY, int ancho, int altoArea,
                              double valor, double maxValor, Color color, NumberFormat fmt) {
        int alto = maxValor > 0 ? (int) Math.round((valor / maxValor) * (altoArea - 18)) : 0;
        if (valor > 0 && alto < 4) {
            alto = 4;
        }
        int y = baseY - alto;
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Double(x, y, ancho, alto, 6, 6));

        String etiqueta = fmt.format(Math.round(valor));
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(UiTheme.COLOR_TEXTO);
        g2.drawString(etiqueta, x + (ancho - fm.stringWidth(etiqueta)) / 2, y - 4);
    }

    private double calcularMaximoValor() {
        double max = 1000.0;
        for (ResumenContableModalidadDTO item : datos) {
            max = Math.max(max, aDouble(item.totalRecaudado()));
            max = Math.max(max, aDouble(item.saldoPorCobrar()));
        }
        return Math.ceil(max / 10000.0) * 10000.0;
    }

    private static double aDouble(BigDecimal valor) {
        return valor == null ? 0.0 : valor.doubleValue();
    }

    private static void dibujarItemLeyenda(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Double(x, y, 12, 12, 3, 3));
        g2.setColor(UiTheme.COLOR_TEXTO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.drawString(texto, x + 17, y + 10);
    }

    private void dibujarMensajeVacio(Graphics2D g2, String mensaje) {
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(UiTheme.FUENTE_NORMAL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
    }

    private static String acortarTexto(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }

    private static void configurarCalidad(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
