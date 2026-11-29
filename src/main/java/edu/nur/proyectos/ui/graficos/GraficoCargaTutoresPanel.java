package edu.nur.proyectos.ui.graficos;

import edu.nur.proyectos.model.dto.CargaTutorDTO;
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
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Gráfico 3 (Tutores y Jurados): Barras horizontales apiladas con el Top 6 de docentes
 * con mayor carga académica (proyectos como Tutor + proyectos como Jurado).
 */
public final class GraficoCargaTutoresPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color COLOR_TUTOR = new Color(27, 54, 93);
    private static final Color COLOR_JURADO = new Color(56, 189, 248);
    private static final Color COLOR_OTRO = new Color(148, 163, 184);

    private transient List<CargaTutorDTO> topDocentes = List.of();

    public GraficoCargaTutoresPanel() {
        setBackground(UiTheme.COLOR_SUPERFICIE);
        setPreferredSize(new Dimension(460, 270));
        setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    public void actualizarDatos(List<CargaTutorDTO> nuevosDocentes) {
        this.topDocentes = nuevosDocentes == null ? List.of() : List.copyOf(nuevosDocentes);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            dibujarTituloYLeyenda(g2);
            if (topDocentes.isEmpty()) {
                dibujarVacio(g2, "Sin asignaciones docentes registradas.");
                return;
            }
            dibujarBarrasHorizontales(g2);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarTituloYLeyenda(Graphics2D g2) {
        g2.setColor(UiTheme.COLOR_PRIMARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g2.drawString("4. Top 6 Docentes con Mayor Carga Académica", 14, 24);

        dibujarLeyendaItem(g2, 16, 34, COLOR_TUTOR, "Tutor");
        dibujarLeyendaItem(g2, 82, 34, COLOR_JURADO, "Jurado");
        dibujarLeyendaItem(g2, 156, 34, COLOR_OTRO, "Otros roles");
    }

    private void dibujarBarrasHorizontales(Graphics2D g2) {
        int margenIzq = 158;
        int margenDer = 56;
        int inicioY = 58;
        int anchoDisp = Math.max(80, getWidth() - margenIzq - margenDer);
        int altoDisp = Math.max(80, getHeight() - inicioY - 14);
        int n = topDocentes.size();
        int pasoY = altoDisp / n;
        int altoBarra = Math.max(14, Math.min(24, pasoY - 8));

        int maxCarga = 1;
        for (CargaTutorDTO d : topDocentes) {
            maxCarga = Math.max(maxCarga, d.totalAsignaciones());
        }

        for (int i = 0; i < n; i++) {
            CargaTutorDTO d = topDocentes.get(i);
            int y = inicioY + i * pasoY + (pasoY - altoBarra) / 2;

            // Nombre del docente
            String nombre = acortar(d.nombreDocente(), 21);
            g2.setColor(UiTheme.COLOR_TEXTO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nombre, margenIzq - fm.stringWidth(nombre) - 8, y + altoBarra - 5);

            // Segmentos apilados: Tutor + Jurado + Otros
            int tutor = d.proyectosComoTutor();
            int jurado = d.proyectosComoJurado();
            int total = d.totalAsignaciones();
            int otros = Math.max(0, total - tutor - jurado);

            int wTutor = (int) Math.round((tutor * (double) anchoDisp) / maxCarga);
            int wJurado = (int) Math.round((jurado * (double) anchoDisp) / maxCarga);
            int wOtros = (int) Math.round((otros * (double) anchoDisp) / maxCarga);

            int xActual = margenIzq;
            if (wTutor > 0) {
                g2.setColor(COLOR_TUTOR);
                g2.fill(new RoundRectangle2D.Double(xActual, y, wTutor, altoBarra, 4, 4));
                xActual += wTutor;
            }
            if (wJurado > 0) {
                g2.setColor(COLOR_JURADO);
                g2.fill(new RoundRectangle2D.Double(xActual, y, wJurado, altoBarra, 4, 4));
                xActual += wJurado;
            }
            if (wOtros > 0) {
                g2.setColor(COLOR_OTRO);
                g2.fill(new RoundRectangle2D.Double(xActual, y, wOtros, altoBarra, 4, 4));
                xActual += wOtros;
            }

            // Total al final de la barra
            g2.setColor(UiTheme.COLOR_PRIMARIO);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g2.drawString(total + " asig.", xActual + 6, y + altoBarra - 5);
        }
    }

    private static void dibujarLeyendaItem(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Double(x, y, 10, 10, 3, 3));
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.drawString(texto, x + 14, y + 9);
    }

    private static String acortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }

    private void dibujarVacio(Graphics2D g2, String mensaje) {
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(UiTheme.FUENTE_NORMAL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
    }
}
