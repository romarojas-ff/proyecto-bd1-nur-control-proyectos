package edu.nur.proyectos;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Documento;
import edu.nur.proyectos.model.Entrega;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.Evaluacion;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.CargaTutorDTO;
import edu.nur.proyectos.model.dto.ControlFechaEntregaDTO;
import edu.nur.proyectos.model.dto.ResumenCalificacionDTO;
import edu.nur.proyectos.model.dto.ResumenTrazabilidadDTO;
import edu.nur.proyectos.model.enums.EstadoEntrega;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.model.enums.TipoEntrega;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EntregaRepository;
import edu.nur.proyectos.repository.EstudianteRepository;
import edu.nur.proyectos.repository.EvaluacionRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.ReporteRepository;
import edu.nur.proyectos.repository.TransactionManager;
import edu.nur.proyectos.service.EvaluacionService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.ReporteService;
import edu.nur.proyectos.service.reporte.GeneradorReporte;
import edu.nur.proyectos.service.reporte.ReporteCalificaciones;
import edu.nur.proyectos.service.reporte.ReporteFechasEntregas;
import edu.nur.proyectos.service.reporte.ReporteTrazabilidad;
import edu.nur.proyectos.service.reporte.ReporteTutores;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Pruebas unitarias de servicios de negocio y reportes usando repositorios en memoria (fakes),
 * demostrando DIP (desacoplamiento total de MySQL), OCP y LSP.
 */
public final class ServiciosTransaccionalesTest {

    public Map<String, Runnable> obtenerCasos() {
        Map<String, Runnable> casos = new LinkedHashMap<>();
        casos.put("ProyectoService registra proyecto completo con commit transaccional",
                this::probarRegistrarProyectoCompletoExitoso);
        casos.put("ProyectoService rechaza proyecto sin tutor, con >2 estudiantes o código duplicado",
                this::probarRegistrarProyectoCompletoReglasFallidas);
        casos.put("ProyectoService bloquea cambio de estado en proyectos terminales (APROBADO / ANULADO)",
                this::probarCambiarEstadoBloqueaTerminales);
        casos.put("EvaluacionService persiste evaluación y recalcula notaFinal atómicamente",
                this::probarRegistrarEvaluacionYRecalcularNota);
        casos.put("ReporteService ejecuta los 4 GeneradorReporte polimórficos (OCP / LSP)",
                this::probarReportesPolimorficosOcpLsp);
        return casos;
    }

    public void probarRegistrarProyectoCompletoExitoso() {
        FakeTransactionManager txManager = new FakeTransactionManager();
        FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        FakeEstudianteRepository estudianteRepo = new FakeEstudianteRepository();
        FakeDocenteRepository docenteRepo = new FakeDocenteRepository();

        Estudiante est1 = estudianteRepo.guardar(crearEstudiante("1001", "EST-001", "Laura", "Gomez"));
        Estudiante est2 = estudianteRepo.guardar(crearEstudiante("1002", "EST-002", "Diego", "Salas"));
        Docente tutor = docenteRepo.guardar(crearDocente("2001", "Roberto", "Mendez"));
        Docente jurado = docenteRepo.guardar(crearDocente("2002", "Patricia", "Soliz"));

        ProyectoService service = new ProyectoService(proyectoRepo, estudianteRepo, docenteRepo, txManager);
        Proyecto nuevo = crearProyecto("PRY-2026-UNIT-01", "Plataforma Analítica Universitaria");

        Map<Integer, RolAcademico> docentesPorRol = new LinkedHashMap<>();
        docentesPorRol.put(tutor.getId(), RolAcademico.TUTOR);
        docentesPorRol.put(jurado.getId(), RolAcademico.PRESIDENTE_JURADO);

        Proyecto registrado = service.registrarProyectoCompleto(
                nuevo, List.of(est1.getId(), est2.getId()), docentesPorRol);

        AssertUtils.assertTrue(registrado.getId() > 0, "El proyecto registrado debe tener ID generado.");
        AssertUtils.assertEquals(1, txManager.getCommits(), "Debe ejecutarse exactamente un commit.");
        AssertUtils.assertEquals(0, txManager.getRollbacks(), "No debe ejecutarse ningún rollback.");
        AssertUtils.assertEquals(List.of(est1.getId(), est2.getId()),
                proyectoRepo.obtenerEstudiantesAsignados(registrado.getId()),
                "Deben quedar asignados ambos estudiantes al proyecto.");
        AssertUtils.assertEquals(RolAcademico.TUTOR,
                proyectoRepo.obtenerRolesDocentes(registrado.getId()).get(tutor.getId()),
                "El docente tutor debe quedar asignado con rol TUTOR.");
        AssertUtils.assertEquals(RolAcademico.PRESIDENTE_JURADO,
                proyectoRepo.obtenerRolesDocentes(registrado.getId()).get(jurado.getId()),
                "El docente jurado debe quedar asignado con rol PRESIDENTE_JURADO.");
    }

    public void probarRegistrarProyectoCompletoReglasFallidas() {
        FakeTransactionManager txManager = new FakeTransactionManager();
        FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        FakeEstudianteRepository estudianteRepo = new FakeEstudianteRepository();
        FakeDocenteRepository docenteRepo = new FakeDocenteRepository();

        Estudiante est1 = estudianteRepo.guardar(crearEstudiante("1011", "EST-011", "Mateo", "Rios"));
        Estudiante est2 = estudianteRepo.guardar(crearEstudiante("1012", "EST-012", "Valeria", "Pena"));
        Estudiante est3 = estudianteRepo.guardar(crearEstudiante("1013", "EST-013", "Camila", "Vega"));
        Docente doc1 = docenteRepo.guardar(crearDocente("2011", "Hugo", "Torrez"));

        ProyectoService service = new ProyectoService(proyectoRepo, estudianteRepo, docenteRepo, txManager);

        // 1. Sin docente con rol TUTOR
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> service.registrarProyectoCompleto(
                        crearProyecto("PRY-NO-TUTOR", "Proyecto sin tutor"),
                        List.of(est1.getId()),
                        Map.of(doc1.getId(), RolAcademico.VOCAL_1)),
                "Debe rechazar un proyecto sin docente con rol TUTOR.");

        // 2. Más de 2 estudiantes
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> service.registrarProyectoCompleto(
                        crearProyecto("PRY-3-EST", "Proyecto con tres estudiantes"),
                        List.of(est1.getId(), est2.getId(), est3.getId()),
                        Map.of(doc1.getId(), RolAcademico.TUTOR)),
                "Debe rechazar un proyecto con más de 2 estudiantes.");

        // 3. Código duplicado
        service.registrarProyectoCompleto(
                crearProyecto("PRY-DUP-01", "Proyecto original"),
                List.of(est1.getId()),
                Map.of(doc1.getId(), RolAcademico.TUTOR));

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> service.registrarProyectoCompleto(
                        crearProyecto("PRY-DUP-01", "Proyecto repetido"),
                        List.of(est2.getId()),
                        Map.of(doc1.getId(), RolAcademico.TUTOR)),
                "Debe rechazar un código de proyecto ya existente.");
    }

    public void probarCambiarEstadoBloqueaTerminales() {
        FakeTransactionManager txManager = new FakeTransactionManager();
        FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        FakeEstudianteRepository estudianteRepo = new FakeEstudianteRepository();
        FakeDocenteRepository docenteRepo = new FakeDocenteRepository();

        Proyecto activo = proyectoRepo.guardar(crearProyecto("PRY-EST-ACT", "Proyecto activo"));
        Proyecto aprobado = crearProyecto("PRY-EST-APR", "Proyecto aprobado");
        aprobado.setEstado(EstadoProyecto.APROBADO);
        proyectoRepo.guardar(aprobado);

        Proyecto anulado = crearProyecto("PRY-EST-ANU", "Proyecto anulado");
        anulado.setEstado(EstadoProyecto.ANULADO);
        proyectoRepo.guardar(anulado);

        ProyectoService service = new ProyectoService(proyectoRepo, estudianteRepo, docenteRepo, txManager);

        service.cambiarEstado(activo.getId(), EstadoProyecto.EN_DESARROLLO);
        AssertUtils.assertEquals(EstadoProyecto.EN_DESARROLLO,
                proyectoRepo.buscarPorId(activo.getId()).orElseThrow().getEstado(),
                "Debe permitir transición en proyecto no terminal.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(aprobado.getId(), EstadoProyecto.EN_REVISION),
                "Debe bloquear cambio de estado sobre proyecto APROBADO.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> service.cambiarEstado(anulado.getId(), EstadoProyecto.PROPUESTO),
                "Debe bloquear cambio de estado sobre proyecto ANULADO.");
    }

    public void probarRegistrarEvaluacionYRecalcularNota() {
        FakeTransactionManager txManager = new FakeTransactionManager();
        FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        FakeEntregaRepository entregaRepo = new FakeEntregaRepository();
        FakeDocenteRepository docenteRepo = new FakeDocenteRepository();
        FakeEvaluacionRepository evaluacionRepo = new FakeEvaluacionRepository(entregaRepo);

        Proyecto proyecto = proyectoRepo.guardar(crearProyecto("PRY-EVAL-01", "Proyecto Evaluado"));
        Entrega entrega1 = entregaRepo.guardar(new Entrega(
                proyecto.getId(), 1, TipoEntrega.AVANCE_1, "Primer Avance", LocalDate.of(2026, 4, 15)));
        Entrega entrega2 = entregaRepo.guardar(new Entrega(
                proyecto.getId(), 2, TipoEntrega.DEFENSA, "Defensa Final", LocalDate.of(2026, 7, 20)));
        Docente docente = docenteRepo.guardar(crearDocente("3001", "Elena", "Castro"));

        EvaluacionService service = new EvaluacionService(
                evaluacionRepo, entregaRepo, docenteRepo, proyectoRepo, txManager);

        Evaluacion eval1 = service.registrarEvaluacionYRecalcular(new Evaluacion(
                entrega1.getId(), docente.getId(), new BigDecimal("80.00"),
                new BigDecimal("40.00"), "Buen avance inicial"));
        AssertUtils.assertTrue(eval1.getId() > 0, "La primera evaluación debe persistirse con ID.");
        AssertUtils.assertEquals(new BigDecimal("80.00"),
                proyectoRepo.buscarPorId(proyecto.getId()).orElseThrow().getNotaFinal(),
                "Con una evaluación de 80.00, la nota final recalculada debe ser 80.00.");

        Evaluacion eval2 = service.registrarEvaluacionYRecalcular(new Evaluacion(
                entrega2.getId(), docente.getId(), new BigDecimal("95.00"),
                new BigDecimal("60.00"), "Defensa sobresaliente"));
        AssertUtils.assertTrue(eval2.getId() > eval1.getId(), "La segunda evaluación debe persistirse.");
        AssertUtils.assertEquals(new BigDecimal("89.00"),
                proyectoRepo.buscarPorId(proyecto.getId()).orElseThrow().getNotaFinal(),
                "Promedio ponderado de 80 (40%) y 95 (60%) debe actualizar notaFinal a 89.00.");
        AssertUtils.assertEquals(2, txManager.getCommits(),
                "Cada registro con recálculo debe confirmar su propia transacción.");
    }

    public void probarReportesPolimorficosOcpLsp() {
        ReporteRepository fakeReporteRepo = new FakeReporteRepository();
        List<GeneradorReporte> generadores = List.of(
                new ReporteCalificaciones(fakeReporteRepo),
                new ReporteTutores(fakeReporteRepo),
                new ReporteFechasEntregas(fakeReporteRepo),
                new ReporteTrazabilidad(fakeReporteRepo));

        ReporteService reporteService = new ReporteService(generadores, fakeReporteRepo);

        AssertUtils.assertEquals(4, reporteService.listarGeneradores().size(),
                "ReporteService debe exponer los 4 generadores polimórficos.");
        AssertUtils.assertTrue(reporteService.obtenerDiagnosticoSistemaBd().contains("MySQL 8.4"),
                "El diagnóstico del sistema debe delegarse al ReporteRepository.");

        for (GeneradorReporte generador : reporteService.listarGeneradores()) {
            AssertUtils.assertNotNull(generador.getTitulo(), "Título no nulo.");
            AssertUtils.assertFalse(generador.getTitulo().isBlank(), "Título no vacío.");
            AssertUtils.assertNotNull(generador.getDescripcion(), "Descripción no nula.");
            String[] columnas = generador.getColumnas();
            AssertUtils.assertTrue(columnas.length > 0,
                    "El reporte " + generador.getTitulo() + " debe declarar columnas.");

            List<Object[]> filas = generador.generarFilas();
            AssertUtils.assertEquals(1, filas.size(),
                    "El reporte " + generador.getTitulo() + " debe devolver la fila simulada.");
            AssertUtils.assertEquals(columnas.length, filas.get(0).length,
                    "Cantidad de celdas de cada fila debe coincidir con el número de columnas.");

            String texto = generador.generarTexto();
            AssertUtils.assertTrue(texto.contains(generador.getTitulo()),
                    "La salida textual debe incluir el título del reporte.");
            AssertUtils.assertTrue(texto.contains("Total de registros: 1"),
                    "La salida textual debe incluir el total de registros.");
        }
    }

    private static Estudiante crearEstudiante(String ci, String registro, String nombres, String apellidos) {
        return new Estudiante(ci, nombres, apellidos, nombres.toLowerCase() + "@nur.edu",
                "70000000", registro, 1, 8);
    }

    private static Docente crearDocente(String ci, String nombres, String apellidos) {
        return new Docente(ci, nombres, apellidos, nombres.toLowerCase() + "@nur.edu",
                "71000000", "M.Sc.", "Ingeniería de Software", false);
    }

    private static Proyecto crearProyecto(String codigo, String titulo) {
        return new Proyecto(codigo, titulo, "Descripción de prueba",
                1, 1, 1, "2026-I", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 9, 30));
    }

    private static final class FakeTransactionManager implements TransactionManager {
        private int commits;
        private int rollbacks;

        @Override
        public <T> T ejecutarEnTransaccion(Supplier<T> accion) {
            try {
                T resultado = accion.get();
                commits++;
                return resultado;
            } catch (RuntimeException | Error ex) {
                rollbacks++;
                throw ex;
            }
        }

        @Override
        public void ejecutarEnTransaccion(Runnable accion) {
            ejecutarEnTransaccion(() -> {
                accion.run();
                return null;
            });
        }

        int getCommits() {
            return commits;
        }

        int getRollbacks() {
            return rollbacks;
        }
    }

    private static final class FakeProyectoRepository implements ProyectoRepository {
        private int secuencia = 1;
        private final Map<Integer, Proyecto> proyectos = new LinkedHashMap<>();
        private final Map<Integer, List<Integer>> estudiantesPorProyecto = new LinkedHashMap<>();
        private final Map<Integer, Map<Integer, RolAcademico>> docentesPorProyecto = new LinkedHashMap<>();

        @Override
        public Proyecto guardar(Proyecto proyecto) {
            int id = secuencia++;
            proyecto.setId(id);
            proyectos.put(id, proyecto);
            estudiantesPorProyecto.putIfAbsent(id, new ArrayList<>());
            docentesPorProyecto.putIfAbsent(id, new LinkedHashMap<>());
            return proyecto;
        }

        @Override
        public Optional<Proyecto> buscarPorId(int id) {
            return Optional.ofNullable(proyectos.get(id));
        }

        @Override
        public Optional<Proyecto> buscarPorCodigo(String codigo) {
            return proyectos.values().stream()
                    .filter(p -> p.getCodigoProyecto().equals(codigo))
                    .findFirst();
        }

        @Override
        public List<Proyecto> listarTodos() {
            return new ArrayList<>(proyectos.values());
        }

        @Override
        public void asignarEstudiante(int idProyecto, int idEstudiante) {
            estudiantesPorProyecto.computeIfAbsent(idProyecto, k -> new ArrayList<>()).add(idEstudiante);
        }

        @Override
        public void asignarDocenteConRol(int idProyecto, int idDocente, RolAcademico rol) {
            docentesPorProyecto.computeIfAbsent(idProyecto, k -> new LinkedHashMap<>()).put(idDocente, rol);
        }

        @Override
        public void actualizarEstado(int idProyecto, EstadoProyecto nuevoEstado) {
            Proyecto proyecto = proyectos.get(idProyecto);
            if (proyecto != null) {
                proyecto.setEstado(nuevoEstado);
            }
        }

        @Override
        public void actualizarNotaFinal(int idProyecto, BigDecimal notaFinal) {
            Proyecto proyecto = proyectos.get(idProyecto);
            if (proyecto != null) {
                proyecto.setNotaFinal(notaFinal);
            }
        }

        List<Integer> obtenerEstudiantesAsignados(int idProyecto) {
            return List.copyOf(estudiantesPorProyecto.getOrDefault(idProyecto, List.of()));
        }

        Map<Integer, RolAcademico> obtenerRolesDocentes(int idProyecto) {
            return Map.copyOf(docentesPorProyecto.getOrDefault(idProyecto, Map.of()));
        }
    }

    private static final class FakeEstudianteRepository implements EstudianteRepository {
        private int secuencia = 1;
        private final Map<Integer, Estudiante> estudiantes = new LinkedHashMap<>();

        @Override
        public Estudiante guardar(Estudiante estudiante) {
            int id = secuencia++;
            estudiante.setId(id);
            estudiantes.put(id, estudiante);
            return estudiante;
        }

        @Override
        public Optional<Estudiante> buscarPorId(int id) {
            return Optional.ofNullable(estudiantes.get(id));
        }

        @Override
        public List<Estudiante> listarTodos() {
            return new ArrayList<>(estudiantes.values());
        }

        @Override
        public List<Estudiante> listarPorProyecto(int idProyecto) {
            return List.of();
        }
    }

    private static final class FakeDocenteRepository implements DocenteRepository {
        private int secuencia = 1;
        private final Map<Integer, Docente> docentes = new LinkedHashMap<>();

        @Override
        public Docente guardar(Docente docente) {
            int id = secuencia++;
            docente.setId(id);
            docentes.put(id, docente);
            return docente;
        }

        @Override
        public Optional<Docente> buscarPorId(int id) {
            return Optional.ofNullable(docentes.get(id));
        }

        @Override
        public List<Docente> listarTodos() {
            return new ArrayList<>(docentes.values());
        }

        @Override
        public List<Docente> listarPorProyecto(int idProyecto) {
            return List.of();
        }
    }

    private static final class FakeEntregaRepository implements EntregaRepository {
        private int secuenciaEntrega = 1;
        private int secuenciaDoc = 1;
        private final Map<Integer, Entrega> entregas = new LinkedHashMap<>();
        private final Map<Integer, List<Documento>> documentos = new LinkedHashMap<>();

        @Override
        public Entrega guardar(Entrega entrega) {
            int id = secuenciaEntrega++;
            entrega.setId(id);
            entregas.put(id, entrega);
            return entrega;
        }

        @Override
        public Optional<Entrega> buscarPorId(int id) {
            return Optional.ofNullable(entregas.get(id));
        }

        @Override
        public List<Entrega> listarPorProyecto(int idProyecto) {
            return entregas.values().stream()
                    .filter(e -> e.getIdProyecto() == idProyecto)
                    .toList();
        }

        @Override
        public void registrarEntregaReal(int idEntrega, LocalDate fechaReal, EstadoEntrega estado, String observaciones) {
            Entrega entrega = entregas.get(idEntrega);
            if (entrega != null) {
                entrega.setFechaEntregaReal(fechaReal);
                entrega.setEstado(estado);
                entrega.setObservaciones(observaciones);
            }
        }

        @Override
        public Documento guardarDocumento(Documento documento) {
            documento.setId(secuenciaDoc++);
            documentos.computeIfAbsent(documento.getIdEntrega(), k -> new ArrayList<>()).add(documento);
            return documento;
        }

        @Override
        public List<Documento> listarDocumentosPorEntrega(int idEntrega) {
            return List.copyOf(documentos.getOrDefault(idEntrega, List.of()));
        }
    }

    private static final class FakeEvaluacionRepository implements EvaluacionRepository {
        private int secuencia = 1;
        private final List<Evaluacion> evaluaciones = new ArrayList<>();
        private final EntregaRepository entregaRepository;

        FakeEvaluacionRepository(EntregaRepository entregaRepository) {
            this.entregaRepository = entregaRepository;
        }

        @Override
        public Evaluacion guardar(Evaluacion evaluacion) {
            evaluacion.setId(secuencia++);
            evaluaciones.add(evaluacion);
            return evaluacion;
        }

        @Override
        public List<Evaluacion> listarPorEntrega(int idEntrega) {
            return evaluaciones.stream()
                    .filter(e -> e.getIdEntrega() == idEntrega)
                    .toList();
        }

        @Override
        public List<Evaluacion> listarPorProyecto(int idProyecto) {
            List<Integer> idsEntregas = entregaRepository.listarPorProyecto(idProyecto).stream()
                    .map(Entrega::getId)
                    .toList();
            return evaluaciones.stream()
                    .filter(e -> idsEntregas.contains(e.getIdEntrega()))
                    .toList();
        }

        @Override
        public BigDecimal calcularPromedioProyecto(int idProyecto) {
            List<Evaluacion> delProyecto = listarPorProyecto(idProyecto);
            if (delProyecto.isEmpty()) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal sumaPonderada = BigDecimal.ZERO;
            BigDecimal sumaPesos = BigDecimal.ZERO;
            for (Evaluacion ev : delProyecto) {
                sumaPonderada = sumaPonderada.add(ev.getNotaObtenida().multiply(ev.getPorcentajePonderacion()));
                sumaPesos = sumaPesos.add(ev.getPorcentajePonderacion());
            }
            return sumaPonderada.divide(sumaPesos, 2, RoundingMode.HALF_UP);
        }
    }

    private static final class FakeReporteRepository implements ReporteRepository {
        @Override
        public List<ResumenCalificacionDTO> obtenerReporteCalificaciones() {
            return List.of(new ResumenCalificacionDTO(
                    1, "PRY-2026-001", "Sistema Control Académico", "Ingeniería de Sistemas",
                    "Proyecto de Grado", "Ingeniería de Software", "Laura Gomez", 2,
                    new BigDecimal("89.00"), new BigDecimal("80.00"), new BigDecimal("95.00"),
                    new BigDecimal("89.00"), "APROBADO", "APROBADO CON DISTINCIÓN"));
        }

        @Override
        public List<CargaTutorDTO> obtenerReporteTutores() {
            return List.of(new CargaTutorDTO(
                    1, "Roberto Mendez", "M.Sc.", "Ingeniería de Software",
                    2, 1, 3, new BigDecimal("87.50"), "MEDIA"));
        }

        @Override
        public List<ControlFechaEntregaDTO> obtenerReporteFechasEntregas() {
            return List.of(new ControlFechaEntregaDTO(
                    1, "PRY-2026-001", "Sistema Control Académico", 1, "PERFIL",
                    LocalDate.of(2026, 4, 15), LocalDate.of(2026, 4, 14), -1,
                    "APROBADA", "A TIEMPO", 2));
        }

        @Override
        public List<ResumenTrazabilidadDTO> obtenerReporteTrazabilidad(int limite) {
            return List.of(new ResumenTrazabilidadDTO(
                    1L, "PRY-2026-001", "Sistema Control Académico", "EN_DESARROLLO",
                    "CREACION_PROYECTO", "Registro inicial", "root@localhost",
                    LocalDateTime.of(2026, 3, 1, 10, 0)));
        }

        @Override
        public String obtenerInfoSistemaBd() {
            return "MySQL 8.4.0 | BD: control_proyectos_academicos | Usuario: root@localhost";
        }
    }
}
