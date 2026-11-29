package edu.nur.proyectos.ui.graficos;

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
import java.awt.Stroke;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gráfico estadístico de Histograma de Frecuencias de Calificaciones Finales.
 * Dibuja barras contiguas sin separación sobre los 5 intervalos continuos (0-50 a 91-100),
 * diferenciando el rango reprobado, los rangos aprobados y el umbral de aprobación (51 pts).
 */
public final class GraficoHistogramaNotasPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final List<String> INTERVALOS_ORDENADOS = List.of(
            "0-50", "51-65", "66-80", "81-90", "91-100");
    private static final Color[] COLORES_INTERVALO = {
            new Color(185, 28, 28),  // 0-50 (Reprobado - rojo sobrio)
            new Color(59, 130, 246), // 51-65 (Aprobado - azul)
            new Color(14, 116, 144), // 66-80 (Aprobado - azul petróleo)
            new Color(22, 163, 74),  // 81-90 (Aprobado - verde)
            new Color(21, 128, 61)   // 91-100 (Aprobado - verde esmeralda)
    };
    private static final Color COLOR_UMBRAL = new Color(153, 27, 27);
    private static final Color COLOR_GRILLA = new Color(226, 232, 240);
    private static final int LINEAS_GRILLA = 4;

    private transient Map<String, Integer> distribucion = crearMapaVacio();
    private transient BigDecimal promedioGeneral = BigDecimal.ZERO;

    public GraficoHistogramaNotasPanel() {
        setBackground(UiTheme.COLOR_SUPERFICIE);
        setPreferredSize(new Dimension(460, 270));
        setBorder(BorderFactory.createCompoundBorder(
                UiTheme.crearBordeLinea(),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
    }

    public void actualizarDatos(Map<String, Integer> distribucion, BigDecimal promedioGeneral) {
        Map<String, Integer> normalizada = crearMapaVacio();
        if (distribucion != null) {
            for (String intervalo : INTERVALOS_ORDENADOS) {
                Integer frecuencia = distribucion.get(intervalo);
                if (frecuencia != null && frecuencia > 0) {
                    normalizada.put(intervalo, frecuencia);
                }
            }
        }
        this.distribucion = normalizada;
        this.promedioGeneral = promedioGeneral != null ? promedioGeneral : BigDecimal.ZERO;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            configurarCalidad(g2);
            int totalCalificados = calcularTotalCalificados();
            dibujarEncabezado(g2, totalCalificados);

            if (totalCalificados <= 0) {
                dibujarMensajeVacio(g2, "Sin calificaciones finales registradas.");
                return;
            }
            dibujarHistograma(g2);
        } finally {
            g2.dispose();
        }
    }

    private void dibujarEncabezado(Graphics2D g2, int totalCalificados) {
        g2.setColor(UiTheme.COLOR_PRIMARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g2.drawString("3. Histograma de Calificaciones Finales (Frecuencias)", 14, 22);

        String promedioFormateado = promedioGeneral.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String subtitulo = String.format(
                Locale.US,
                "Promedio General: %s pts  |  Total calificados: %d proyectos",
                promedioFormateado,
                totalCalificados);
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.drawString(subtitulo, 14, 38);
    }

    private void dibujarHistograma(Graphics2D g2) {
        int margenIzq = 48;
        int margenDer = 20;
        int margenSup = 58;
        int margenInf = 44;

        int anchoArea = Math.max(150, getWidth() - margenIzq - margenDer);
        int altoArea = Math.max(90, getHeight() - margenSup - margenInf);
        int baseY = margenSup + altoArea;

        int maxFrecuencia = calcularMaximoFrecuencia();

        // Grilla horizontal y eje Y (Frecuencia)
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        FontMetrics fmY = g2.getFontMetrics();
        for (int i = 0; i <= LINEAS_GRILLA; i++) {
            double fraccion = (double) i / LINEAS_GRILLA;
            int y = baseY - (int) Math.round(altoArea * fraccion);
            g2.setColor(COLOR_GRILLA);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(margenIzq, y, margenIzq + anchoArea, y);

            int valorEje = (int) Math.round(maxFrecuencia * fraccion);
            String txtEje = String.valueOf(valorEje);
            g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
            g2.drawString(txtEje, margenIzq - fmY.stringWidth(txtEje) - 8, y + 4);
        }

        // Barras contiguas sin separación entre intervalos
        int cantidadIntervalos = INTERVALOS_ORDENADOS.size();
        int altoUtilBarras = Math.max(20, altoArea - 18);

        for (int i = 0; i < cantidadIntervalos; i++) {
            String intervalo = INTERVALOS_ORDENADOS.get(i);
            int frecuencia = distribucion.getOrDefault(intervalo, 0);

            int xInicio = margenIzq + (i * anchoArea) / cantidadIntervalos;
            int xFin = margenIzq + ((i + 1) * anchoArea) / cantidadIntervalos;
            int anchoBarra = Math.max(1, xFin - xInicio);

            int altoBarra = maxFrecuencia > 0
                    ? (int) Math.round((frecuencia * (double) altoUtilBarras) / maxFrecuencia)
                    : 0;
            if (frecuencia > 0 && altoBarra < 4) {
                altoBarra = 4;
            }
            int yBarra = baseY - altoBarra;

            if (altoBarra > 0) {
                g2.setColor(COLORES_INTERVALO[i]);
                g2.fillRect(xInicio, yBarra, anchoBarra, altoBarra);
                g2.setColor(UiTheme.COLOR_SUPERFICIE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRect(xInicio, yBarra, anchoBarra, altoBarra);
            }

            // Frecuencia encima de la barra
            String txtFrecuencia = String.valueOf(frecuencia);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            FontMetrics fmFreq = g2.getFontMetrics();
            g2.setColor(UiTheme.COLOR_TEXTO);
            int centroX = xInicio + anchoBarra / 2;
            g2.drawString(txtFrecuencia, centroX - fmFreq.stringWidth(txtFrecuencia) / 2, yBarra - 5);

            // Etiqueta de intervalo en eje X
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            FontMetrics fmX = g2.getFontMetrics();
            g2.setColor(i == 0 ? COLORES_INTERVALO[0] : UiTheme.COLOR_TEXTO);
            g2.drawString(intervalo, centroX - fmX.stringWidth(intervalo) / 2, baseY + 17);
        }

        // Ejes X e Y
        g2.setColor(UiTheme.COLOR_BORDE);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawLine(margenIzq, margenSup, margenIzq, baseY);
        g2.drawLine(margenIzq, baseY, margenIzq + anchoArea, baseY);

        // Línea vertical punteada del umbral de aprobación (51 pts) entre 0-50 y 51-65
        int xUmbral = margenIzq + anchoArea / cantidadIntervalos;
        dibujarLineaUmbralAprobacion(g2, xUmbral, margenSup - 4, baseY);

        // Etiqueta inferior del eje X
        String etiquetaEjeX = "Rangos de calificación (pts)";
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        FontMetrics fmPie = g2.getFontMetrics();
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.drawString(etiquetaEjeX, margenIzq + (anchoArea - fmPie.stringWidth(etiquetaEjeX)) / 2, baseY + 33);
    }

    private static void dibujarLineaUmbralAprobacion(Graphics2D g2, int xUmbral, int ySuperior, int yBase) {
        Stroke trazoAnterior = g2.getStroke();
        g2.setColor(COLOR_UMBRAL);
        g2.setStroke(new BasicStroke(
                1.8f,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10f,
                new float[]{5f, 4f},
                0f));
        g2.drawLine(xUmbral, ySuperior, xUmbral, yBase);
        g2.setStroke(trazoAnterior);

        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        g2.drawString("Umbral 51 pts", xUmbral + 5, ySuperior + 9);
    }

    private int calcularTotalCalificados() {
        int total = 0;
        for (Integer frecuencia : distribucion.values()) {
            if (frecuencia != null && frecuencia > 0) {
                total += frecuencia;
            }
        }
        return total;
    }

    private int calcularMaximoFrecuencia() {
        int max = 4;
        for (Integer frecuencia : distribucion.values()) {
            if (frecuencia != null && frecuencia > max) {
                max = frecuencia;
            }
        }
        int paso = max <= 20 ? 4 : 10;
        return ((max + paso - 1) / paso) * paso;
    }

    private void dibujarMensajeVacio(Graphics2D g2, String mensaje) {
        g2.setColor(UiTheme.COLOR_TEXTO_SECUNDARIO);
        g2.setFont(UiTheme.FUENTE_NORMAL);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
    }

    private static Map<String, Integer> crearMapaVacio() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        for (String intervalo : INTERVALOS_ORDENADOS) {
            mapa.put(intervalo, 0);
        }
        return mapa;
    }

    private static void configurarCalidad(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
