package edu.nur.proyectos;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.AreaTematica;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.Evaluacion;
import edu.nur.proyectos.model.Persona;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.TipoEntrega;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pruebas unitarias del modelo de dominio orientadas a verificar los pilares de la POO:
 * herencia, polimorfismo, encapsulamiento y validaciones fail-fast.
 */
public final class DominioPooTest {

    public Map<String, Runnable> obtenerCasos() {
        Map<String, Runnable> casos = new LinkedHashMap<>();
        casos.put("Herencia y polimorfismo en List<Persona>", this::probarHerenciaYPolimorfismoPersona);
        casos.put("Encapsulamiento de Persona rechaza email inválido y campos vacíos",
                this::probarValidacionesPersona);
        casos.put("Encapsulamiento de Estudiante valida rango de semestre 1..14",
                this::probarValidacionesEstudiante);
        casos.put("Encapsulamiento de Proyecto valida fechas, nota y vencimiento",
                this::probarValidacionesYVencimientoProyecto);
        casos.put("Encapsulamiento de Entrega valida fase 1..6 y días de diferencia",
                this::probarValidacionesYDiasDiferenciaEntrega);
        casos.put("Encapsulamiento de Evaluacion valida nota, ponderación y aporte ponderado",
                this::probarValidacionesYAporteEvaluacion);
        casos.put("AreaTematica distingue áreas raíz de subáreas jerárquicas",
                this::probarJerarquiaAreaTematica);
        return casos;
    }

    public void probarHerenciaYPolimorfismoPersona() {
        Estudiante estudiante = new Estudiante(
                10, "7890123", "Romina", "Mendoza", "romina.mendoza@nur.edu",
                "70011223", true, "EST-2026-010", 1, 9);
        Docente docentePlanta = new Docente(
                20, "4567890", "Carlos", "Vargas", "carlos.vargas@nur.edu",
                "71122334", true, "M.Sc.", "Ingeniería de Software", false);
        Docente docenteExterno = new Docente(
                21, "5567891", "Elena", "Rojas", "elena.rojas@externo.bo",
                null, true, "Ph.D.", "Inteligencia Artificial", true);

        List<Persona> participantes = List.of(estudiante, docentePlanta, docenteExterno);

        AssertUtils.assertEquals("ESTUDIANTE", participantes.get(0).getTipoParticipante(),
                "El estudiante debe resolverse polimórficamente como ESTUDIANTE.");
        AssertUtils.assertEquals("Romina Mendoza", participantes.get(0).getNombreCompleto(),
                "Nombre completo del estudiante.");
        AssertUtils.assertTrue(participantes.get(0).getResumenPerfil().contains("EST-2026-010"),
                "El resumen del estudiante debe incluir su código de registro.");
        AssertUtils.assertTrue(participantes.get(0).getResumenPerfil().contains("Semestre 9"),
                "El resumen del estudiante debe incluir su semestre actual.");

        AssertUtils.assertEquals("DOCENTE", participantes.get(1).getTipoParticipante(),
                "El docente de planta debe resolverse polimórficamente como DOCENTE.");
        AssertUtils.assertEquals("Carlos Vargas", participantes.get(1).getNombreCompleto(),
                "Nombre completo del docente de planta.");
        AssertUtils.assertTrue(participantes.get(1).getResumenPerfil().contains("M.Sc."),
                "El resumen del docente debe incluir su grado académico.");
        AssertUtils.assertTrue(participantes.get(1).getResumenPerfil().contains("Planta"),
                "El resumen del docente interno debe indicar condición Planta.");

        AssertUtils.assertEquals("DOCENTE", participantes.get(2).getTipoParticipante(),
                "El docente externo debe resolverse polimórficamente como DOCENTE.");
        AssertUtils.assertTrue(participantes.get(2).getResumenPerfil().contains("Externo"),
                "El resumen del docente externo debe indicar condición Externo.");
    }

    public void probarValidacionesPersona() {
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Estudiante("123456", "Ana", "Lopez", "correo-sin-arroba",
                        "70000001", "REG-001", 1, 5),
                "Debe rechazar correo sin arroba.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Estudiante("123456", "Ana", "Lopez", "@sinusuario.edu",
                        "70000001", "REG-001", 1, 5),
                "Debe rechazar correo que empieza con arroba.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Estudiante("123456", "   ", "Lopez", "ana@nur.edu",
                        "70000001", "REG-001", 1, 5),
                "Debe rechazar nombres vacíos o en blanco.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Docente("123456", "Luis", "", "luis@nur.edu",
                        "70000002", "Ing.", "Redes", false),
                "Debe rechazar apellidos vacíos.");

        Estudiante valido = new Estudiante("123456", "Ana", "Lopez", "ana@nur.edu",
                "70000001", "REG-001", 1, 5);
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> valido.setEmail("correo-invalido"),
                "El setter de email también debe validar fail-fast.");
    }

    public void probarValidacionesEstudiante() {
        Estudiante limiteInferior = new Estudiante("111", "Mario", "Paz", "mario@nur.edu",
                null, "REG-101", 1, 1);
        Estudiante limiteSuperior = new Estudiante("222", "Lucia", "Suarez", "lucia@nur.edu",
                null, "REG-102", 1, 14);
        AssertUtils.assertEquals(1, limiteInferior.getSemestreActual(), "Semestre 1 es válido.");
        AssertUtils.assertEquals(14, limiteSuperior.getSemestreActual(), "Semestre 14 es válido.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Estudiante("333", "Pedro", "Diaz", "pedro@nur.edu",
                        null, "REG-103", 1, 0),
                "Debe rechazar semestre 0.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Estudiante("444", "Sofia", "Cruz", "sofia@nur.edu",
                        null, "REG-104", 1, 15),
                "Debe rechazar semestre 15.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> limiteInferior.setSemestreActual(-2),
                "El setter de semestre debe rechazar valores negativos.");
    }

    public void probarValidacionesYVencimientoProyecto() {
        LocalDate inicio = LocalDate.of(2026, 3, 1);
        LocalDate limite = LocalDate.of(2026, 8, 31);

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Proyecto("PRY-BAD-DATE", "Proyecto inválido", "Desc",
                        1, 1, 1, "2026-I", limite, inicio),
                "Debe rechazar fechaLimite anterior a fechaInicio.");

        Proyecto proyecto = new Proyecto("PRY-2026-VAL", "Sistema Académico", "Desc",
                1, 1, 1, "2026-I", inicio, limite);

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> proyecto.setNotaFinal(new BigDecimal("-0.01")),
                "Debe rechazar nota final negativa.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> proyecto.setNotaFinal(new BigDecimal("100.01")),
                "Debe rechazar nota final mayor a 100.");

        proyecto.setNotaFinal(BigDecimal.ZERO);
        AssertUtils.assertEquals(BigDecimal.ZERO, proyecto.getNotaFinal(), "Nota 0 es válida.");
        proyecto.setNotaFinal(new BigDecimal("100"));
        AssertUtils.assertEquals(new BigDecimal("100"), proyecto.getNotaFinal(), "Nota 100 es válida.");

        proyecto.setEstado(EstadoProyecto.EN_DESARROLLO);
        AssertUtils.assertFalse(proyecto.estaVencido(LocalDate.of(2026, 8, 31)),
                "El proyecto no está vencido exactamente en la fecha límite.");
        AssertUtils.assertTrue(proyecto.estaVencido(LocalDate.of(2026, 9, 1)),
                "El proyecto activo está vencido al día siguiente de la fecha límite.");

        proyecto.setEstado(EstadoProyecto.APROBADO);
        AssertUtils.assertFalse(proyecto.estaVencido(LocalDate.of(2026, 12, 1)),
                "Un proyecto en estado terminal (APROBADO) no debe reportarse vencido.");
    }

    public void probarValidacionesYDiasDiferenciaEntrega() {
        LocalDate fechaProgramada = LocalDate.of(2026, 5, 15);

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Entrega(1, 0, TipoEntrega.PERFIL, "Fase 0 inválida", fechaProgramada),
                "Debe rechazar fase 0.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Entrega(1, 7, TipoEntrega.DEFENSA, "Fase 7 inválida", fechaProgramada),
                "Debe rechazar fase 7.");

        Entrega anticipada = new Entrega(
                1, 1, 1, TipoEntrega.PERFIL, "Perfil inicial",
                fechaProgramada, LocalDate.of(2026, 5, 12), EstadoEntrega.ENTREGADA, null);
        AssertUtils.assertEquals(-3L, anticipada.calcularDiasDiferencia(LocalDate.of(2026, 6, 1)),
                "Una entrega 3 días antes debe retornar -3.");

        Entrega retrasada = new Entrega(
                2, 1, 6, TipoEntrega.DEFENSA, "Defensa final",
                fechaProgramada, LocalDate.of(2026, 5, 20), EstadoEntrega.ENTREGADA, "Con retraso");
        AssertUtils.assertEquals(5L, retrasada.calcularDiasDiferencia(LocalDate.of(2026, 5, 1)),
                "Una entrega 5 días tarde debe retornar +5.");

        Entrega pendiente = new Entrega(1, 2, TipoEntrega.AVANCE_1, "Primer avance", fechaProgramada);
        AssertUtils.assertEquals(0L, pendiente.calcularDiasDiferencia(fechaProgramada),
                "Entrega pendiente evaluada en la fecha programada debe retornar 0.");
        AssertUtils.assertEquals(4L, pendiente.calcularDiasDiferencia(LocalDate.of(2026, 5, 19)),
                "Entrega pendiente evaluada 4 días después debe retornar +4.");
    }

    public void probarValidacionesYAporteEvaluacion() {
        LocalDateTime ahora = LocalDateTime.of(2026, 6, 10, 14, 30);

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Evaluacion(0, 1, 1, new BigDecimal("-1"), new BigDecimal("25"), "Mal", ahora),
                "Debe rechazar nota negativa.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Evaluacion(0, 1, 1, new BigDecimal("101"), new BigDecimal("25"), "Mal", ahora),
                "Debe rechazar nota mayor a 100.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Evaluacion(0, 1, 1, new BigDecimal("85"), BigDecimal.ZERO, "Mal", ahora),
                "Debe rechazar ponderación igual a 0.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Evaluacion(0, 1, 1, new BigDecimal("85"), new BigDecimal("-10"), "Mal", ahora),
                "Debe rechazar ponderación negativa.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> new Evaluacion(0, 1, 1, new BigDecimal("85"), new BigDecimal("100.5"), "Mal", ahora),
                "Debe rechazar ponderación mayor a 100.");

        Evaluacion evaluacion = new Evaluacion(
                1, 10, 5, new BigDecimal("85.00"), new BigDecimal("30.00"), "Buen avance", ahora);
        AssertUtils.assertEquals(new BigDecimal("25.50"), evaluacion.calcularAportePonderado(),
                "85.00 con 30% de ponderación debe aportar 25.50.");
    }

    public void probarJerarquiaAreaTematica() {
        AreaTematica raiz = new AreaTematica(1, null, "TEC", "Tecnología", "Área raíz", 1);
        AreaTematica subarea = new AreaTematica(2, 1, "TEC-IS", "Ingeniería de Software", "Subárea", 2);

        AssertUtils.assertTrue(raiz.esAreaRaiz(),
                "Un área con idAreaPadre == null debe ser identificada como área raíz.");
        AssertUtils.assertFalse(subarea.esAreaRaiz(),
                "Un área con idAreaPadre != null no debe ser identificada como área raíz.");
    }
}
