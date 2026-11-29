package edu.nur.proyectos.ui.graficos;

import edu.nur.proyectos.exception.PersistenciaException;
import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Objects;

/**
 * Panel contenedor de los 4 gráficos estadísticos en vivo en grilla 2×2
 * (Barras de Contabilidad, Torta/Dona de Estados, Histograma de Calificaciones y
 * Barras Horizontales de Carga Docente), dibujados en Java Swing puro.
 */
public final class PanelGraficosEstadisticos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TOP_DOCENTES = 6;

    private final transient ReporteService reporteService;
    private final GraficoBarrasContabilidadPanel graficoContabilidad = new GraficoBarrasContabilidadPanel();
    private final GraficoDonaEstadosPanel graficoEstados = new GraficoDonaEstadosPanel();
    private final GraficoHistogramaNotasPanel graficoHistograma = new GraficoHistogramaNotasPanel();
    private final GraficoCargaTutoresPanel graficoTutores = new GraficoCargaTutoresPanel();

    public PanelGraficosEstadisticos(ReporteService reporteService) {
        this.reporteService = Objects.requireNonNull(
                reporteService, "El servicio de reportes es obligatorio.");
        configurarInterfaz();
    }

    public void cargarDatos() {
        try {
            graficoContabilidad.actualizarDatos(
                    reporteService.obtenerResumenContableAgrupadoPorModalidad());
            graficoEstados.actualizarDatos(
                    reporteService.obtenerProyectosPorEstado());
            graficoHistograma.actualizarDatos(
                    reporteService.obtenerDistribucionNotasHistograma(),
                    reporteService.obtenerPromedioGeneralNotas());
            graficoTutores.actualizarDatos(
                    reporteService.obtenerTopDocentesPorCarga(TOP_DOCENTES));
        } catch (PersistenciaException | ReglaNegocioException ex) {
            UiTheme.mostrarError(this, "Error al actualizar gráficos estadísticos", ex);
        }
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));

        JPanel barraSuperior = new JPanel(new BorderLayout(8, 0));
        barraSuperior.setBackground(UiTheme.COLOR_FONDO);

        JLabel lblInfo = new JLabel(
                "4 indicadores visuales en tiempo real desde MySQL 8.4 (Barras, Torta, Histograma y Carga Docente)");
        lblInfo.setFont(UiTheme.FUENTE_NORMAL);
        lblInfo.setForeground(UiTheme.COLOR_TEXTO_SECUNDARIO);
        barraSuperior.add(lblInfo, BorderLayout.WEST);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBtn.setBackground(UiTheme.COLOR_FONDO);
        JButton btnActualizar = UiTheme.crearBotonPrimario("Actualizar Gráficos");
        btnActualizar.addActionListener(e -> cargarDatos());
        panelBtn.add(btnActualizar);
        barraSuperior.add(panelBtn, BorderLayout.EAST);

        add(barraSuperior, BorderLayout.NORTH);

        // Grilla 2×2: Barras Contabilidad | Torta Estados / Histograma Notas | Carga Tutores
        JPanel grilla = new JPanel(new GridLayout(2, 2, 12, 12));
        grilla.setBackground(UiTheme.COLOR_FONDO);
        grilla.add(graficoContabilidad);
        grilla.add(graficoEstados);
        grilla.add(graficoHistograma);
        grilla.add(graficoTutores);

        add(grilla, BorderLayout.CENTER);
    }
}
