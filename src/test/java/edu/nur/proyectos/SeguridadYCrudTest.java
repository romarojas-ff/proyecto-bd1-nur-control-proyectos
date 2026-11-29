package edu.nur.proyectos;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.UsuarioSistema;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EstudianteRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.SeguridadRepository;
import edu.nur.proyectos.repository.TransactionManager;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.SeguridadService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Pruebas unitarias en memoria para {@link SeguridadService} y operaciones CRUD de actualización
 * en {@link ProyectoService}, utilizando repositorios falsos (fakes) que demuestran DIP sin MySQL.
 */
public final class SeguridadYCrudTest {

    private static final String USUARIO_COORDINADOR = "coordinador";
    private static final String CONTRASENA_VALIDA = "Nur2026!";
    private static final String CONTRASENA_INCORRECTA = "ClaveErronea9";
    private static final String CI_COORDINADOR = "4500101-SC";

    public Map<String, Runnable> obtenerCasos() {
        Map<String, Runnable> casos = new LinkedHashMap<>();
        casos.put("SeguridadService valida política de fortaleza de contraseñas",
                this::probarPoliticaFortalezaContrasena);
        casos.put("SeguridadService registra LOGIN_OK al autenticar y LOGIN_FALLIDO al rechazar",
                this::probarInicioSesionYRegistroLogsAcceso);
        casos.put("SeguridadService persiste eventos de consulta y operación CRUD con usuarioActual",
                this::probarRegistroConsultaYOperacionCrudConUsuarioActual);
        casos.put("ProyectoService actualiza proyecto activo y bloquea edición en estados terminales",
                this::probarActualizarProyectoActivoYBloqueoTerminales);
        return casos;
    }

    public void probarPoliticaFortalezaContrasena() {
        SeguridadService seguridadService = new SeguridadService(new FakeSeguridadRepository());

        AssertUtils.assertTrue(
                seguridadService.esContrasenaSegura(CONTRASENA_VALIDA),
                "La contraseña 'Nur2026!' cumple longitud >= 8, mayúscula, minúscula y dígito.");

        AssertUtils.assertFalse(
                seguridadService.esContrasenaSegura("123456"),
                "Debe rechazar '123456' por longitud insuficiente y ausencia de letras.");
        AssertUtils.assertFalse(
                seguridadService.esContrasenaSegura("solominusculas"),
                "Debe rechazar 'solominusculas' por carecer de mayúscula y dígito.");
        AssertUtils.assertFalse(
                seguridadService.esContrasenaSegura("SINNUMEROS"),
                "Debe rechazar 'SINNUMEROS' por carecer de minúscula y dígito.");
        AssertUtils.assertFalse(
                seguridadService.esContrasenaSegura(null),
                "Debe rechazar contraseñas nulas.");
    }

    public void probarInicioSesionYRegistroLogsAcceso() {
        FakeSeguridadRepository seguridadRepo = new FakeSeguridadRepository();
        UsuarioSistema coordinador = crearUsuarioCoordinador();
        seguridadRepo.registrarCredencial(coordinador, CONTRASENA_VALIDA);

        SeguridadService seguridadService = new SeguridadService(seguridadRepo);

        UsuarioSistema autenticado = seguridadService.iniciarSesion(USUARIO_COORDINADOR, CONTRASENA_VALIDA);
        AssertUtils.assertEquals(coordinador.getId(), autenticado.getId(),
                "Debe retornar el usuario autenticado.");
        AssertUtils.assertEquals(CI_COORDINADOR, autenticado.getCiDescifrado(),
                "El usuario autenticado debe exponer el CI descifrado.");
        AssertUtils.assertEquals(autenticado, seguridadService.getUsuarioActual(),
                "La sesión activa debe conservar al usuario autenticado.");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> seguridadService.iniciarSesion(USUARIO_COORDINADOR, CONTRASENA_INCORRECTA),
                "Debe lanzar ReglaNegocioException cuando la contraseña no coincide.");

        List<LogAccesoConsulta> logs = seguridadService.listarLogsRecientes(10);
        AssertUtils.assertEquals(2, logs.size(),
                "Deben haberse registrado exactamente 2 eventos de autenticación (éxito y fallo).");

        LogAccesoConsulta eventoFallido = logs.get(0);
        AssertUtils.assertEquals(SeguridadService.EVENTO_LOGIN_FALLIDO, eventoFallido.getTipoEvento(),
                "El evento más reciente debe ser LOGIN_FALLIDO.");
        AssertUtils.assertEquals(USUARIO_COORDINADOR, eventoFallido.getUsuarioApp(),
                "El evento LOGIN_FALLIDO debe registrar el nombre de usuario intentado.");

        LogAccesoConsulta eventoExitoso = logs.get(1);
        AssertUtils.assertEquals(SeguridadService.EVENTO_LOGIN_OK, eventoExitoso.getTipoEvento(),
                "El evento previo debe ser LOGIN_OK.");
        AssertUtils.assertEquals(coordinador.getId(), eventoExitoso.getIdUsuario(),
                "El evento LOGIN_OK debe asociarse al ID del usuario autenticado.");
        AssertUtils.assertEquals(USUARIO_COORDINADOR, eventoExitoso.getUsuarioApp(),
                "El evento LOGIN_OK debe registrar el username autenticado.");
    }

    public void probarRegistroConsultaYOperacionCrudConUsuarioActual() {
        FakeSeguridadRepository seguridadRepo = new FakeSeguridadRepository();
        UsuarioSistema coordinador = crearUsuarioCoordinador();
        seguridadRepo.registrarCredencial(coordinador, CONTRASENA_VALIDA);

        SeguridadService seguridadService = new SeguridadService(seguridadRepo);
        seguridadService.iniciarSesion(USUARIO_COORDINADOR, CONTRASENA_VALIDA);

        seguridadService.registrarConsulta("REPORTES", "Consulta de histograma de calificaciones", 18);
        seguridadService.registrarOperacionCrud("PROYECTOS", "UPDATE proyecto PRY-2026-005");

        List<LogAccesoConsulta> logs = seguridadService.listarLogsRecientes(10);
        AssertUtils.assertEquals(3, logs.size(),
                "Deben existir 3 eventos: LOGIN_OK, CONSULTA_REPORTE y OPERACION_CRUD.");

        LogAccesoConsulta logCrud = logs.get(0);
        AssertUtils.assertEquals(SeguridadService.EVENTO_OPERACION_CRUD, logCrud.getTipoEvento(),
                "El evento más reciente debe corresponder a OPERACION_CRUD.");
        AssertUtils.assertEquals(coordinador.getId(), logCrud.getIdUsuario(),
                "El evento CRUD debe vincularse al usuarioActual.");
        AssertUtils.assertEquals(USUARIO_COORDINADOR, logCrud.getUsuarioApp(),
                "El evento CRUD debe registrar el username de usuarioActual.");
        AssertUtils.assertEquals("PROYECTOS", logCrud.getModulo(),
                "El módulo del evento CRUD debe preservarse.");
        AssertUtils.assertEquals("UPDATE proyecto PRY-2026-005", logCrud.getDetalleConsulta(),
                "El detalle de la operación CRUD debe preservarse.");

        LogAccesoConsulta logConsulta = logs.get(1);
        AssertUtils.assertEquals(SeguridadService.EVENTO_CONSULTA_REPORTE, logConsulta.getTipoEvento(),
                "El evento de consulta debe clasificarse como CONSULTA_REPORTE.");
        AssertUtils.assertEquals(coordinador.getId(), logConsulta.getIdUsuario(),
                "El evento de consulta debe vincularse al usuarioActual.");
        AssertUtils.assertEquals(USUARIO_COORDINADOR, logConsulta.getUsuarioApp(),
                "El evento de consulta debe registrar el username de usuarioActual.");
        AssertUtils.assertEquals("REPORTES", logConsulta.getModulo(),
                "El módulo de consulta debe preservarse.");
        AssertUtils.assertEquals(18, logConsulta.getDuracionMs(),
                "La duración registrada de la consulta debe ser 18 ms.");
    }

    public void probarActualizarProyectoActivoYBloqueoTerminales() {
        FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        FakeEstudianteRepository estudianteRepo = new FakeEstudianteRepository();
        FakeDocenteRepository docenteRepo = new FakeDocenteRepository();
        FakeTransactionManager txManager = new FakeTransactionManager();

        Proyecto activo = proyectoRepo.guardar(crearProyecto("PRY-CRUD-ACT", "Título original activo"));
        Proyecto aprobado = crearProyecto("PRY-CRUD-APR", "Título proyecto aprobado");
        aprobado.setEstado(EstadoProyecto.APROBADO);
        proyectoRepo.guardar(aprobado);

        Proyecto anulado = crearProyecto("PRY-CRUD-ANU", "Título proyecto anulado");
        anulado.setEstado(EstadoProyecto.ANULADO);
        proyectoRepo.guardar(anulado);

        ProyectoService proyectoService = new ProyectoService(
                proyectoRepo, estudianteRepo, docenteRepo, txManager);

        Proyecto edicionActiva = clonarConCambios(
                activo,
                "Título actualizado con CRUD",
                "Descripción actualizada del proyecto activo",
                "2-2026",
                LocalDate.of(2026, 12, 10));
        proyectoService.actualizarProyecto(edicionActiva);

        Proyecto actualizado = proyectoRepo.buscarPorId(activo.getId()).orElseThrow();
        AssertUtils.assertEquals("Título actualizado con CRUD", actualizado.getTitulo(),
                "El proyecto activo debe persistir el nuevo título.");
        AssertUtils.assertEquals("Descripción actualizada del proyecto activo", actualizado.getDescripcion(),
                "El proyecto activo debe persistir la nueva descripción.");
        AssertUtils.assertEquals("2-2026", actualizado.getGestion(),
                "El proyecto activo debe persistir la nueva gestión.");
        AssertUtils.assertEquals(LocalDate.of(2026, 12, 10), actualizado.getFechaLimite(),
                "El proyecto activo debe persistir la nueva fecha límite.");

        Proyecto intentoAprobado = clonarConCambios(
                aprobado, "Intento sobre aprobado", aprobado.getDescripcion(),
                aprobado.getGestion(), aprobado.getFechaLimite());
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> proyectoService.actualizarProyecto(intentoAprobado),
                "Debe bloquear la edición de un proyecto en estado terminal APROBADO.");
        AssertUtils.assertEquals("Título proyecto aprobado",
                proyectoRepo.buscarPorId(aprobado.getId()).orElseThrow().getTitulo(),
                "El título del proyecto APROBADO debe permanecer intacto.");

        Proyecto intentoAnulado = clonarConCambios(
                anulado, "Intento sobre anulado", anulado.getDescripcion(),
                anulado.getGestion(), anulado.getFechaLimite());
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> proyectoService.actualizarProyecto(intentoAnulado),
                "Debe bloquear la edición de un proyecto en estado terminal ANULADO.");
        AssertUtils.assertEquals("Título proyecto anulado",
                proyectoRepo.buscarPorId(anulado.getId()).orElseThrow().getTitulo(),
                "El título del proyecto ANULADO debe permanecer intacto.");
    }

    private static UsuarioSistema crearUsuarioCoordinador() {
        return new UsuarioSistema(
                1,
                USUARIO_COORDINADOR,
                "M.Sc. Carlos Alberto Rojas",
                "COORDINADOR",
                CI_COORDINADOR,
                true,
                LocalDateTime.of(2026, 11, 29, 8, 30));
    }

    private static Proyecto crearProyecto(String codigo, String titulo) {
        return new Proyecto(
                codigo,
                titulo,
                "Descripción inicial de prueba",
                1,
                1,
                1,
                "1-2026",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 10, 30));
    }

    private static Proyecto clonarConCambios(Proyecto base,
                                             String nuevoTitulo,
                                             String nuevaDescripcion,
                                             String nuevaGestion,
                                             LocalDate nuevaFechaLimite) {
        return new Proyecto(
                base.getId(),
                base.getCodigoProyecto(),
                nuevoTitulo,
                nuevaDescripcion,
                base.getIdCarrera(),
                base.getIdModalidad(),
                base.getIdArea(),
                nuevaGestion,
                base.getFechaInicio(),
                nuevaFechaLimite,
                base.getFechaDefensa(),
                base.getEstado(),
                base.getNotaFinal());
    }

    private static final class FakeSeguridadRepository implements SeguridadRepository {

        private final Map<String, UsuarioSistema> usuariosPorUsername = new LinkedHashMap<>();
        private final Map<String, String> contrasenasPorUsername = new LinkedHashMap<>();
        private final List<LogAccesoConsulta> logs = new ArrayList<>();
        private long secuenciaLog = 1L;

        void registrarCredencial(UsuarioSistema usuario, String passwordPlano) {
            usuariosPorUsername.put(usuario.getUsername(), usuario);
            contrasenasPorUsername.put(usuario.getUsername(), passwordPlano);
        }

        @Override
        public Optional<UsuarioSistema> autenticar(String username, String passwordPlano) {
            if (username == null || passwordPlano == null) {
                return Optional.empty();
            }
            UsuarioSistema usuario = usuariosPorUsername.get(username.trim());
            String passwordEsperada = contrasenasPorUsername.get(username.trim());
            if (usuario == null || !usuario.isActivo() || !Objects.equals(passwordEsperada, passwordPlano)) {
                return Optional.empty();
            }
            return Optional.of(usuario);
        }

        @Override
        public void registrarLog(LogAccesoConsulta log) {
            LogAccesoConsulta persistido = new LogAccesoConsulta(
                    secuenciaLog++,
                    log.getIdUsuario(),
                    log.getUsuarioApp(),
                    log.getTipoEvento(),
                    log.getModulo(),
                    log.getDetalleConsulta(),
                    log.getDuracionMs(),
                    log.getFechaHora());
            logs.add(persistido);
        }

        @Override
        public List<LogAccesoConsulta> listarLogsRecientes(int limite) {
            List<LogAccesoConsulta> recientes = new ArrayList<>(logs);
            Collections.reverse(recientes);
            int hasta = Math.min(limite, recientes.size());
            return List.copyOf(recientes.subList(0, hasta));
        }
    }

    private static final class FakeTransactionManager implements TransactionManager {

        @Override
        public <T> T ejecutarEnTransaccion(Supplier<T> accion) {
            return accion.get();
        }

        @Override
        public void ejecutarEnTransaccion(Runnable accion) {
            accion.run();
        }
    }

    private static final class FakeProyectoRepository implements ProyectoRepository {

        private int secuencia = 1;
        private final Map<Integer, Proyecto> proyectos = new LinkedHashMap<>();

        @Override
        public Proyecto guardar(Proyecto proyecto) {
            int id = secuencia++;
            proyecto.setId(id);
            proyectos.put(id, proyecto);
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
            // Sin persistencia adicional requerida para las pruebas de actualización.
        }

        @Override
        public void asignarDocenteConRol(int idProyecto, int idDocente, RolAcademico rol) {
            // Sin persistencia adicional requerida para las pruebas de actualización.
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
    }

    private static final class FakeEstudianteRepository implements EstudianteRepository {

        @Override
        public Estudiante guardar(Estudiante estudiante) {
            return estudiante;
        }

        @Override
        public Optional<Estudiante> buscarPorId(int id) {
            return Optional.empty();
        }

        @Override
        public List<Estudiante> listarTodos() {
            return List.of();
        }

        @Override
        public List<Estudiante> listarPorProyecto(int idProyecto) {
            return List.of();
        }
    }

    private static final class FakeDocenteRepository implements DocenteRepository {

        @Override
        public Docente guardar(Docente docente) {
            return docente;
        }

        @Override
        public Optional<Docente> buscarPorId(int id) {
            return Optional.empty();
        }

        @Override
        public List<Docente> listarTodos() {
            return List.of();
        }

        @Override
        public List<Docente> listarPorProyecto(int idProyecto) {
            return List.of();
        }
    }
}
