package edu.nur.proyectos.ui.graficos;

import edu.nur.proyectos.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gráfico 2 (Académico): Gráfico de Dona (Pie Chart) mostrando la distribución porcentual
 * de los proyectos académicos según su estado actual.
 */
public final class GraficoDonaEstadosPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color[] PALETA = {
            new Color(21, 128, 61),   // Verde (APROBADO)
            new Color(37, 99, 235),   // Azul (EN_DESARROLLO)
            new Color(14, 116, 144),  // Teal (DEFENSA_PROGRAMADA)
            new Color(217, 119, 6),   // Ámbar (EN_REVISION)
            new Color(109, 40, 217),  // Violeta (PROPUESTO)
            new Color(220, 38, 38),   // Rojo (REPROBADO)
            new Color(100, 116, 139)  // Gris (ANULADO)
    };

    private transient Map<String, Integer> conteosPorEstado = Map.of();

    public GraficoDonaEstadosPanel() {
        setBackground(UiTheme.COLOR_SUPERFICIE);
        setPreferredSize(new Dimension(460, 270));
        setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    public void actualizarDatos(Map<String, Integer> nuevosConteos) {
        this.conteosPorEstado = nuevosConteos == null
                ? Map.of()
                : new LinkedHashMap<>(nuevosConteos);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(UiTheme.COLOR_PRIMARIO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            g2.drawString("2. Distribución de Proyectos por Estado", 14, 24);

            int total = conteosPorEstado.values().stream().mapToInt(Integer::intValue).sum();
            if (total <= 0) {
                dibujarVacio(g2, "Sin proyectos registrados.");
                return;
            }
            dibujarDonaYLeyenda(g2, total);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarDonaYLeyenda(Graphics2D g2, int total) {
        int diametro = Math.max(110, Math.min(getHeight() - 62, (getWidth() / 2) - 24));
        int xDona = 24;
        int yDona = 44 + Math.max(0, (getHeight() - 56 - diametro) / 2);

        double anguloInicio = 90.0;
        int indiceColor = 0;

        for (Map.Entry<String, Integer> entry : conteosPorEstado.entrySet()) {
            double angulo = (entry.getValue() * 360.0) / total;
            g2.setColor(colorParaEstado(entry.getKey(), indiceColor++));
            g2.fill(new Arc2D.Double(xDona, yDona, diametro, diametro, anguloInicio, -angulo, Arc2D.PIE));
            anguloInicio -= angulo;
        }

        // Hueco central de la dona
        int margenHueco = (int) Math.round(diametro * 0.28);
        int diamHueco = diametro - margenHueco * 2;
        g2.setColor(UiTheme.COLOR_SUPERFICIE);
        g2.fill(new Ellipse2D.Double(xDona + margenHueco, yDona + margenHueco, diamHueco, diamHueco));

        // Total en el centro
        int cx = xDona + diametro / 2;
        int cy = yDona + diametro / 2;
        g2.setColor(UiTheme.COLOR_PRIMARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        String txtTotal = String.valueOf(total);
        FontMetrics fmNum = g2.getFontMetrics();
        g2.drawString(txtTotal, cx - fmNum.stringWidth(txtTotal) / 2, cy + 2);

        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        String sub = "Proyectos";
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(sub, cx - fmSub.stringWidth(sub) / 2, cy + 17);

        // Leyenda lateral derecha
        int lx = xDona + diametro + 22;
        int ly = yDona + 12;
        int filaAlto = 24;
        indiceColor = 0;
        for (Map.Entry<String, Integer> entry : conteosPorEstado.entrySet()) {
            Color color = colorParaEstado(entry.getKey(), indiceColor++);
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(lx, ly - 10, 12, 12, 3, 3));

            double pct = (entry.getValue() * 100.0) / total;
            String texto = String.format("%s: %d (%.1f%%)",
                    formatearEstado(entry.getKey()), entry.getValue(), pct);
            g2.setColor(UiTheme.COLOR_TEXTO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g2.drawString(texto, lx + 18, ly);
            ly += filaAlto;
        }
    }

    private static Color colorParaEstado(String estado, int indice) {
        if (estado == null) {
            return PALETA[indice % PALETA.length];
        }
        return switch (estado) {
            case "APROBADO" -> PALETA[0];
            case "EN_DESARROLLO" -> PALETA[1];
            case "DEFENSA_PROGRAMADA" -> PALETA[2];
            case "EN_REVISION" -> PALETA[3];
            case "PROPUESTO" -> PALETA[4];
            case "REPROBADO" -> PALETA[5];
            case "ANULADO" -> PALETA[6];
            default -> PALETA[indice % PALETA.length];
        };
    }

    private static String formatearEstado(String estado) {
        return estado == null ? "N/D" : estado.replace('_', ' ');
    }

    private void dibujarVacio(Graphics2D g2, String mensaje) {
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(UiTheme.FUENTE_NORMAL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
    }
}
