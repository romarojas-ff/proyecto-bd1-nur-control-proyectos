package edu.nur.proyectos;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.ConceptoContable;
import edu.nur.proyectos.model.Docente;
import edu.nur.proyectos.model.Estudiante;
import edu.nur.proyectos.model.MovimientoContable;
import edu.nur.proyectos.model.ObligacionPago;
import edu.nur.proyectos.model.PagoProyecto;
import edu.nur.proyectos.model.Proyecto;
import edu.nur.proyectos.model.dto.EstadoCuentaProyectoDTO;
import edu.nur.proyectos.model.dto.PaginaResultadoDTO;
import edu.nur.proyectos.model.dto.ResumenContableModalidadDTO;
import edu.nur.proyectos.model.dto.ResumenFinancieroGlobalDTO;
import edu.nur.proyectos.model.enums.EstadoPago;
import edu.nur.proyectos.model.enums.EstadoProyecto;
import edu.nur.proyectos.model.enums.MetodoPago;
import edu.nur.proyectos.model.enums.RolAcademico;
import edu.nur.proyectos.model.enums.TipoMovimientoContable;
import edu.nur.proyectos.repository.ContabilidadRepository;
import edu.nur.proyectos.repository.DocenteRepository;
import edu.nur.proyectos.repository.EstudianteRepository;
import edu.nur.proyectos.repository.ProyectoRepository;
import edu.nur.proyectos.repository.TransactionManager;
import edu.nur.proyectos.service.ContabilidadService;
import edu.nur.proyectos.service.ProyectoService;
import edu.nur.proyectos.service.reporte.GeneradorReporte;
import edu.nur.proyectos.service.reporte.ReporteContableModalidad;
import edu.nur.proyectos.service.reporte.ReporteEstadoCuenta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Pruebas unitarias en memoria del módulo de Contabilidad y Aranceles de Titulación.
 * Utiliza repositorios falsos (fakes) para validar reglas financieras, libro diario,
 * bloqueo académico-contable y reportes financieros demostrando DIP y OCP sin depender de MySQL.
 */
public final class ContabilidadTest {

    private static final BigDecimal MONTO_CERO = new BigDecimal("0.00");
    private static final BigDecimal ARANCEL_TESIS = new BigDecimal("2400.00");
    private static final BigDecimal ARANCEL_PROYECTO_GRADO = new BigDecimal("2100.00");
    private static final BigDecimal MONTO_INSC_PERFIL = new BigDecimal("250.00");
    private static final BigDecimal MONTO_DER_TUTORIA = new BigDecimal("600.00");
    private static final BigDecimal MONTO_DER_DEFENSA = new BigDecimal("850.00");
    private static final BigDecimal MONTO_ESTIPENDIO_JURADO = new BigDecimal("450.00");

    public Map<String, Runnable> obtenerCasos() {
        Map<String, Runnable> casos = new LinkedHashMap<>();
        casos.put("Creación de proyecto genera automáticamente obligaciones según arancel de modalidad",
                this::probarGeneracionAutomaticaObligacionesPorModalidad);
        casos.put("Pago parcial y total actualizan saldo, estado (PENDIENTE->PARCIAL->PAGADO) y libro diario",
                this::probarPagoParcialYTotalConAsientosIngreso);
        casos.put("Rechazo fail-fast ante sobrepago o intento de pago sobre obligación ya PAGADO",
                this::probarRechazoSobrepagoYObligacionPagada);
        casos.put("Regla académico-contable bloquea DEFENSA_PROGRAMADA con deuda y habilita al saldar",
                this::probarBloqueoDefensaPorDeudaYHabilitacionAlSaldar);
        casos.put("Egreso a jurado genera asiento EGRESO (haber > 0) y los 2 reportes financieros funcionan",
                this::probarEgresoJuradoYReportesFinancieros);
        return casos;
    }

    public void probarGeneracionAutomaticaObligacionesPorModalidad() {
        EntornoContable entorno = new EntornoContable();
        Estudiante estudiante = entorno.estudianteRepo.guardar(crearEstudiante("5001", "EST-5001", "Ana", "Vargas"));
        Docente tutor = entorno.docenteRepo.guardar(crearDocente("6001", "Carlos", "Paredes", false));

        Proyecto proyectoTesis = crearProyecto("PRY-CONT-001", "Modelo de Predicción Académica", 1);
        Proyecto guardado = entorno.proyectoService.registrarProyectoCompleto(
                proyectoTesis,
                List.of(estudiante.getId()),
                Map.of(tutor.getId(), RolAcademico.TUTOR));

        List<ObligacionPago> obligaciones = entorno.contabilidadService
                .listarObligacionesPaginado("", null, 1, 20)
                .items();

        AssertUtils.assertEquals(4, obligaciones.size(),
                "Deben generarse exactamente 4 obligaciones activas de ingreso para la titulación.");

        BigDecimal sumaTotal = MONTO_CERO;
        boolean encontroTramiteConArancel = false;
        for (ObligacionPago obligacion : obligaciones) {
            AssertUtils.assertEquals(guardado.getId(), obligacion.getIdProyecto(),
                    "Cada obligación debe quedar vinculada al proyecto registrado.");
            AssertUtils.assertEquals(estudiante.getId(), obligacion.getIdEstudiante(),
                    "Cada obligación debe asociarse al estudiante titular del proyecto.");
            AssertUtils.assertEquals(EstadoPago.PENDIENTE, obligacion.getEstadoPago(),
                    "Toda obligación nueva debe iniciar en estado PENDIENTE.");
            AssertUtils.assertEquals(0, obligacion.getMontoPagado().compareTo(MONTO_CERO),
                    "El monto pagado inicial debe ser 0.00.");
            AssertUtils.assertEquals(0, obligacion.getSaldoPendiente().compareTo(obligacion.getMontoTotal()),
                    "El saldo pendiente inicial debe igualar al monto total.");

            sumaTotal = sumaTotal.add(obligacion.getMontoTotal());
            if ("Trámite de Titulación".equals(obligacion.getNombreConcepto())) {
                AssertUtils.assertEquals(0, obligacion.getMontoTotal().compareTo(ARANCEL_TESIS),
                        "El concepto TRAM_TITULACION debe adoptar el arancel base de la modalidad 1.");
                encontroTramiteConArancel = true;
            }
        }

        BigDecimal totalEsperado = MONTO_INSC_PERFIL
                .add(MONTO_DER_TUTORIA)
                .add(MONTO_DER_DEFENSA)
                .add(ARANCEL_TESIS);
        AssertUtils.assertTrue(encontroTramiteConArancel,
                "Debe haberse generado la obligación correspondiente al arancel de titulación.");
        AssertUtils.assertEquals(0, sumaTotal.compareTo(totalEsperado),
                "La suma de obligaciones debe coincidir con conceptos estándar más arancel de la modalidad.");

        // Verificar que otra modalidad aplica su propio arancel base (modalidad 2 = Bs. 2100.00)
        Proyecto proyectoGrado = crearProyecto("PRY-CONT-002", "Plataforma Logística", 2);
        Proyecto guardadoMod2 = entorno.proyectoService.registrarProyectoCompleto(
                proyectoGrado,
                List.of(estudiante.getId()),
                Map.of(tutor.getId(), RolAcademico.TUTOR));

        ObligacionPago tramiteMod2 = entorno.contabilidadRepo.listarPorProyecto(guardadoMod2.getId()).stream()
                .filter(o -> "Trámite de Titulación".equals(o.getNombreConcepto()))
                .findFirst()
                .orElseThrow();
        AssertUtils.assertEquals(0, tramiteMod2.getMontoTotal().compareTo(ARANCEL_PROYECTO_GRADO),
                "La modalidad 2 debe aplicar su arancel base diferenciado de Bs. 2100.00.");
    }

    public void probarPagoParcialYTotalConAsientosIngreso() {
        EntornoContable entorno = new EntornoContable();
        ObligacionPago obligacion = entorno.contabilidadRepo.guardarObligacion(
                crearObligacionBase(10, 20, 1, new BigDecimal("1000.00"), "Derecho de Defensa"));

        AssertUtils.assertEquals(EstadoPago.PENDIENTE, obligacion.getEstadoPago(),
                "La obligación debe iniciar en estado PENDIENTE.");

        PagoProyecto pagoParcial = entorno.contabilidadService.registrarPago(
                obligacion.getId(),
                new BigDecimal("400.00"),
                MetodoPago.QR,
                "Primer abono vía QR");

        AssertUtils.assertTrue(pagoParcial.getId() > 0, "El pago parcial debe recibir ID persistido.");
        AssertUtils.assertTrue(pagoParcial.getNumeroRecibo().startsWith("REC-"),
                "El pago parcial debe generar un número de recibo con prefijo REC-.");

        ObligacionPago trasParcial = entorno.contabilidadRepo.buscarObligacionPorId(obligacion.getId()).orElseThrow();
        AssertUtils.assertEquals(EstadoPago.PARCIAL, trasParcial.getEstadoPago(),
                "Tras abono parcial el estado debe cambiar de PENDIENTE a PARCIAL.");
        AssertUtils.assertEquals(0, trasParcial.getMontoPagado().compareTo(new BigDecimal("400.00")),
                "El monto pagado acumulado debe ser Bs. 400.00.");
        AssertUtils.assertEquals(0, trasParcial.getSaldoPendiente().compareTo(new BigDecimal("600.00")),
                "El saldo pendiente debe actualizarse a Bs. 600.00.");

        PagoProyecto pagoTotal = entorno.contabilidadService.registrarPago(
                obligacion.getId(),
                new BigDecimal("600.00"),
                MetodoPago.TRANSFERENCIA,
                "Cancelación del saldo final");

        AssertUtils.assertFalse(pagoParcial.getNumeroRecibo().equals(pagoTotal.getNumeroRecibo()),
                "Cada pago debe emitirse con un número de recibo único.");

        ObligacionPago trasTotal = entorno.contabilidadRepo.buscarObligacionPorId(obligacion.getId()).orElseThrow();
        AssertUtils.assertEquals(EstadoPago.PAGADO, trasTotal.getEstadoPago(),
                "Al saldar el total, el estado debe cambiar de PARCIAL a PAGADO.");
        AssertUtils.assertEquals(0, trasTotal.getMontoPagado().compareTo(new BigDecimal("1000.00")),
                "El monto pagado total debe alcanzar Bs. 1000.00.");
        AssertUtils.assertEquals(0, trasTotal.getSaldoPendiente().compareTo(MONTO_CERO),
                "El saldo pendiente final debe quedar en 0.00.");

        List<MovimientoContable> asientos = entorno.contabilidadService.listarLibroDiario(10);
        AssertUtils.assertEquals(2, asientos.size(),
                "Los dos pagos deben generar exactamente 2 asientos en el libro diario.");
        for (MovimientoContable asiento : asientos) {
            AssertUtils.assertEquals(TipoMovimientoContable.INGRESO, asiento.getTipoMovimiento(),
                    "Cada pago de arancel debe registrarse como asiento INGRESO.");
            AssertUtils.assertTrue(asiento.getDebe().compareTo(BigDecimal.ZERO) > 0,
                    "Cada asiento INGRESO debe registrar un importe mayor a cero en el debe.");
            AssertUtils.assertEquals(0, asiento.getHaber().compareTo(MONTO_CERO),
                    "Un asiento INGRESO debe registrar 0.00 en el haber.");
            AssertUtils.assertNotNull(asiento.getIdPago(),
                    "El asiento INGRESO debe referenciar el ID del pago origen.");
        }
    }

    public void probarRechazoSobrepagoYObligacionPagada() {
        EntornoContable entorno = new EntornoContable();
        ObligacionPago obligacion = entorno.contabilidadRepo.guardarObligacion(
                crearObligacionBase(15, 25, 1, new BigDecimal("500.00"), "Inscripción de Perfil"));

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> entorno.contabilidadService.registrarPago(
                        obligacion.getId(),
                        new BigDecimal("500.01"),
                        MetodoPago.EFECTIVO,
                        "Intento de sobrepago"),
                "Debe rechazar fail-fast cualquier pago que exceda el saldo pendiente.");

        ObligacionPago sinCambios = entorno.contabilidadRepo.buscarObligacionPorId(obligacion.getId()).orElseThrow();
        AssertUtils.assertEquals(EstadoPago.PENDIENTE, sinCambios.getEstadoPago(),
                "Un sobrepago rechazado no debe alterar el estado de la obligación.");
        AssertUtils.assertEquals(0, sinCambios.getSaldoPendiente().compareTo(new BigDecimal("500.00")),
                "Un sobrepago rechazado no debe alterar el saldo pendiente.");
        AssertUtils.assertEquals(0, entorno.contabilidadService.listarLibroDiario(10).size(),
                "Un sobrepago rechazado no debe generar asientos contables.");

        // Saldar la obligación por completo
        entorno.contabilidadService.registrarPago(
                obligacion.getId(),
                new BigDecimal("500.00"),
                MetodoPago.TARJETA,
                "Pago exacto total");

        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> entorno.contabilidadService.registrarPago(
                        obligacion.getId(),
                        new BigDecimal("10.00"),
                        MetodoPago.EFECTIVO,
                        "Pago extra sobre obligación saldada"),
                "Debe rechazar fail-fast cualquier pago sobre una obligación ya en estado PAGADO.");
    }

    public void probarBloqueoDefensaPorDeudaYHabilitacionAlSaldar() {
        EntornoContable entorno = new EntornoContable();
        Estudiante estudiante = entorno.estudianteRepo.guardar(crearEstudiante("5101", "EST-5101", "Lucia", "Mendez"));
        Docente tutor = entorno.docenteRepo.guardar(crearDocente("6101", "Jorge", "Salazar", false));

        Proyecto proyecto = entorno.proyectoService.registrarProyectoCompleto(
                crearProyecto("PRY-SOLV-001", "Sistema de Auditoría Financiera", 1),
                List.of(estudiante.getId()),
                Map.of(tutor.getId(), RolAcademico.TUTOR));

        // Estados académicos intermedios siguen permitidos aunque haya saldo pendiente
        entorno.proyectoService.cambiarEstado(proyecto.getId(), EstadoProyecto.EN_DESARROLLO);
        AssertUtils.assertEquals(EstadoProyecto.EN_DESARROLLO,
                entorno.proyectoRepo.buscarPorId(proyecto.getId()).orElseThrow().getEstado(),
                "El paso a EN_DESARROLLO no debe bloquearse por aranceles aún vigentes.");

        // Programar defensa debe bloquearse mientras exista saldo obligatorio pendiente
        AssertUtils.assertThrows(ReglaNegocioException.class,
                () -> entorno.proyectoService.cambiarEstado(proyecto.getId(), EstadoProyecto.DEFENSA_PROGRAMADA),
                "Debe bloquear el cambio a DEFENSA_PROGRAMADA mientras exista deuda obligatoria pendiente.");
        AssertUtils.assertEquals(EstadoProyecto.EN_DESARROLLO,
                entorno.proyectoRepo.buscarPorId(proyecto.getId()).orElseThrow().getEstado(),
                "El estado del proyecto debe mantenerse intacto tras el bloqueo financiero.");

        // Saldar todas las obligaciones del proyecto
        List<ObligacionPago> obligaciones = entorno.contabilidadRepo.listarPorProyecto(proyecto.getId());
        AssertUtils.assertFalse(obligaciones.isEmpty(),
                "El proyecto debe contar con obligaciones generadas para saldar.");
        for (ObligacionPago obligacion : obligaciones) {
            entorno.contabilidadService.registrarPago(
                    obligacion.getId(),
                    obligacion.getSaldoPendiente(),
                    MetodoPago.TRANSFERENCIA,
                    "Liquidación previa a defensa");
        }

        // Una vez solvente, el cambio a DEFENSA_PROGRAMADA debe completarse correctamente
        entorno.proyectoService.cambiarEstado(proyecto.getId(), EstadoProyecto.DEFENSA_PROGRAMADA);
        AssertUtils.assertEquals(EstadoProyecto.DEFENSA_PROGRAMADA,
                entorno.proyectoRepo.buscarPorId(proyecto.getId()).orElseThrow().getEstado(),
                "Una vez saldadas las obligaciones obligatorias, debe permitirse DEFENSA_PROGRAMADA.");
    }

    public void probarEgresoJuradoYReportesFinancieros() {
        EntornoContable entorno = new EntornoContable();
        Estudiante estudiante = entorno.estudianteRepo.guardar(crearEstudiante("5201", "EST-5201", "Mateo", "Rojas"));
        Docente tutor = entorno.docenteRepo.guardar(crearDocente("6201", "Patricia", "Vega", false));
        Docente juradoExterno = entorno.docenteRepo.guardar(crearDocente("6202", "Dr. Hernan", "Quispe", true));

        Proyecto proyecto = entorno.proyectoService.registrarProyectoCompleto(
                crearProyecto("PRY-EGR-001", "Arquitectura de Microservicios Educativos", 2),
                List.of(estudiante.getId()),
                Map.of(tutor.getId(), RolAcademico.TUTOR, juradoExterno.getId(), RolAcademico.VOCAL_1));

        // Registrar un abono parcial para reflejar ingresos y cartera pendiente en los reportes
        ObligacionPago primeraObligacion = entorno.contabilidadRepo.listarPorProyecto(proyecto.getId()).get(0);
        entorno.contabilidadService.registrarPago(
                primeraObligacion.getId(),
                primeraObligacion.getSaldoPendiente(),
                MetodoPago.QR,
                "Pago inicial de inscripción");

        MovimientoContable asientoEgreso = entorno.contabilidadService.registrarEgresoJurado(
                proyecto.getId(),
                juradoExterno.getId(),
                MONTO_ESTIPENDIO_JURADO,
                "Estipendio jurado externo en tribunal de defensa");

        AssertUtils.assertTrue(asientoEgreso.getId() > 0L,
                "El asiento de egreso por estipendio debe persistirse con ID.");
        AssertUtils.assertEquals(TipoMovimientoContable.EGRESO, asientoEgreso.getTipoMovimiento(),
                "El estipendio a jurado debe registrarse como movimiento EGRESO.");
        AssertUtils.assertTrue(asientoEgreso.getHaber().compareTo(BigDecimal.ZERO) > 0,
                "El asiento EGRESO debe tener haber mayor que cero.");
        AssertUtils.assertEquals(0, asientoEgreso.getHaber().compareTo(MONTO_ESTIPENDIO_JURADO),
                "El haber debe coincidir exactamente con el estipendio registrado.");
        AssertUtils.assertEquals(0, asientoEgreso.getDebe().compareTo(MONTO_CERO),
                "Un asiento EGRESO debe registrar 0.00 en el debe.");
        AssertUtils.assertEquals(juradoExterno.getId(), asientoEgreso.getIdDocente(),
                "El asiento EGRESO debe vincularse al docente jurado beneficiario.");

        boolean egresoEnLibro = entorno.contabilidadService.listarLibroDiario(10).stream()
                .anyMatch(mov -> mov.getTipoMovimiento() == TipoMovimientoContable.EGRESO
                        && mov.getHaber().compareTo(MONTO_ESTIPENDIO_JURADO) == 0);
        AssertUtils.assertTrue(egresoEnLibro,
                "El libro diario debe contener el asiento de EGRESO del jurado externo.");

        List<GeneradorReporte> reportesFinancieros = List.of(
                new ReporteEstadoCuenta(entorno.contabilidadRepo),
                new ReporteContableModalidad(entorno.contabilidadRepo));

        for (GeneradorReporte reporte : reportesFinancieros) {
            String[] columnas = reporte.getColumnas();
            List<Object[]> filas = reporte.generarFilas();
            String texto = reporte.generarTexto();

            AssertUtils.assertFalse(reporte.getTitulo().isBlank(),
                    "Cada reporte financiero debe declarar título.");
            AssertUtils.assertTrue(columnas.length > 0,
                    "Cada reporte financiero debe declarar columnas.");
            AssertUtils.assertTrue(filas.size() > 0,
                    "El reporte " + reporte.getTitulo() + " debe devolver filas generadas.");
            AssertUtils.assertEquals(columnas.length, filas.get(0).length,
                    "Las filas del reporte " + reporte.getTitulo() + " deben coincidir con sus columnas.");
            AssertUtils.assertTrue(texto.contains(reporte.getTitulo()),
                    "El texto formateado debe incluir el título del reporte " + reporte.getTitulo());
            AssertUtils.assertTrue(texto.contains("Total de registros:"),
                    "El texto formateado debe incluir el resumen de registros.");
        }
    }

    private static Estudiante crearEstudiante(String ci, String registro, String nombres, String apellidos) {
        return new Estudiante(ci, nombres, apellidos, nombres.toLowerCase(Locale.ROOT) + "@nur.edu",
                "70000000", registro, 1, 9);
    }

    private static Docente crearDocente(String ci, String nombres, String apellidos, boolean externo) {
        return new Docente(ci, nombres, apellidos, nombres.toLowerCase(Locale.ROOT).replace(" ", "") + "@nur.edu",
                "71000000", "M.Sc.", "Ingeniería de Software", externo);
    }

    private static Proyecto crearProyecto(String codigo, String titulo, int idModalidad) {
        return new Proyecto(codigo, titulo, "Proyecto académico de prueba contable",
                1, idModalidad, 1, "2026-I", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 11, 30));
    }

    private static ObligacionPago crearObligacionBase(int idProyecto, int idEstudiante, int idConcepto,
                                                      BigDecimal montoTotal, String nombreConcepto) {
        ObligacionPago obligacion = new ObligacionPago(
                idProyecto, idEstudiante, idConcepto, montoTotal,
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 30));
        obligacion.setNombreConcepto(nombreConcepto);
        obligacion.setCodigoProyecto("PRY-2026-" + idProyecto);
        return obligacion;
    }

    private static final class EntornoContable {
        private final FakeTransactionManager txManager = new FakeTransactionManager();
        private final FakeProyectoRepository proyectoRepo = new FakeProyectoRepository();
        private final FakeEstudianteRepository estudianteRepo = new FakeEstudianteRepository();
        private final FakeDocenteRepository docenteRepo = new FakeDocenteRepository();
        private final FakeContabilidadRepository contabilidadRepo = new FakeContabilidadRepository(proyectoRepo);
        private final ContabilidadService contabilidadService = new ContabilidadService(
                contabilidadRepo, proyectoRepo, docenteRepo, txManager);
        private final ProyectoService proyectoService = new ProyectoService(
                proyectoRepo, estudianteRepo, docenteRepo, txManager, contabilidadService);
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
            // Sin persistencia adicional requerida para las aserciones contables.
        }

        @Override
        public void asignarDocenteConRol(int idProyecto, int idDocente, RolAcademico rol) {
            // Sin persistencia adicional requerida para las aserciones contables.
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

    private static final class FakeContabilidadRepository implements ContabilidadRepository {

        private final ProyectoRepository proyectoRepository;
        private final Map<Integer, ConceptoContable> conceptos = new LinkedHashMap<>();
        private final Map<Integer, BigDecimal> arancelesPorModalidad = new LinkedHashMap<>();
        private final Map<Integer, ObligacionPago> obligaciones = new LinkedHashMap<>();
        private final Map<Integer, PagoProyecto> pagos = new LinkedHashMap<>();
        private final List<MovimientoContable> libroDiario = new ArrayList<>();
        private int secuenciaObligacion = 1;
        private int secuenciaPago = 1;
        private long secuenciaMovimiento = 1L;

        FakeContabilidadRepository(ProyectoRepository proyectoRepository) {
            this.proyectoRepository = proyectoRepository;
            registrarConcepto(new ConceptoContable(1, "INSC_PERFIL", "Inscripción de Perfil",
                    TipoMovimientoContable.INGRESO, MONTO_INSC_PERFIL, true, true));
            registrarConcepto(new ConceptoContable(2, "DER_TUTORIA", "Derecho de Tutoría",
                    TipoMovimientoContable.INGRESO, MONTO_DER_TUTORIA, true, true));
            registrarConcepto(new ConceptoContable(3, "DER_DEFENSA", "Derecho de Defensa",
                    TipoMovimientoContable.INGRESO, MONTO_DER_DEFENSA, true, true));
            registrarConcepto(new ConceptoContable(4, "TRAM_TITULACION", "Trámite de Titulación",
                    TipoMovimientoContable.INGRESO, ARANCEL_TESIS, true, true));
            registrarConcepto(new ConceptoContable(5, "HON_JURADO", "Honorarios de Jurado Externo",
                    TipoMovimientoContable.EGRESO, MONTO_ESTIPENDIO_JURADO, false, true));

            arancelesPorModalidad.put(1, ARANCEL_TESIS);
            arancelesPorModalidad.put(2, ARANCEL_PROYECTO_GRADO);
            arancelesPorModalidad.put(3, new BigDecimal("1950.00"));
            arancelesPorModalidad.put(4, new BigDecimal("1800.00"));
        }

        private void registrarConcepto(ConceptoContable concepto) {
            conceptos.put(concepto.getId(), concepto);
        }

        List<ObligacionPago> listarPorProyecto(int idProyecto) {
            return obligaciones.values().stream()
                    .filter(o -> o.getIdProyecto() == idProyecto)
                    .toList();
        }

        @Override
        public List<ConceptoContable> listarConceptosActivos() {
            return conceptos.values().stream()
                    .filter(ConceptoContable::isActivo)
                    .toList();
        }

        @Override
        public BigDecimal obtenerArancelPorModalidad(int idModalidad) {
            return arancelesPorModalidad.get(idModalidad);
        }

        @Override
        public ObligacionPago guardarObligacion(ObligacionPago obligacion) {
            int id = secuenciaObligacion++;
            obligacion.setId(id);
            obligaciones.put(id, obligacion);
            return obligacion;
        }

        @Override
        public Optional<ObligacionPago> buscarObligacionPorId(int idObligacion) {
            return Optional.ofNullable(obligaciones.get(idObligacion));
        }

        @Override
        public PaginaResultadoDTO<ObligacionPago> listarObligacionesPaginado(
                String filtro, EstadoPago estado, int pagina, int tamanoPagina) {
            String termino = filtro == null ? "" : filtro.trim().toLowerCase(Locale.ROOT);
            List<ObligacionPago> filtradas = obligaciones.values().stream()
                    .filter(o -> estado == null || o.getEstadoPago() == estado)
                    .filter(o -> termino.isEmpty()
                            || (o.getNombreConcepto() != null
                                && o.getNombreConcepto().toLowerCase(Locale.ROOT).contains(termino))
                            || (o.getCodigoProyecto() != null
                                && o.getCodigoProyecto().toLowerCase(Locale.ROOT).contains(termino)))
                    .toList();

            int desde = Math.min((pagina - 1) * tamanoPagina, filtradas.size());
            int hasta = Math.min(desde + tamanoPagina, filtradas.size());
            return new PaginaResultadoDTO<>(filtradas.subList(desde, hasta), pagina, tamanoPagina, filtradas.size());
        }

        @Override
        public void actualizarSaldosObligacion(
                int idObligacion, BigDecimal nuevoPagado, BigDecimal nuevoSaldo, EstadoPago nuevoEstado) {
            ObligacionPago obligacion = obligaciones.get(idObligacion);
            if (obligacion != null) {
                obligacion.setMontoPagado(nuevoPagado);
                obligacion.setSaldoPendiente(nuevoSaldo);
                obligacion.setEstadoPago(nuevoEstado);
            }
        }

        @Override
        public PagoProyecto guardarPago(PagoProyecto pago) {
            int id = secuenciaPago++;
            pago.setId(id);
            pagos.put(id, pago);
            return pago;
        }

        @Override
        public MovimientoContable guardarMovimiento(MovimientoContable movimiento) {
            movimiento.setId(secuenciaMovimiento++);
            libroDiario.add(movimiento);
            return movimiento;
        }

        @Override
        public List<MovimientoContable> listarLibroDiario(int limite) {
            return libroDiario.stream()
                    .sorted(Comparator.comparingLong(MovimientoContable::getId).reversed())
                    .limit(limite)
                    .toList();
        }

        @Override
        public BigDecimal calcularSaldoObligatorioParaDefensa(int idProyecto) {
            BigDecimal total = MONTO_CERO;
            for (ObligacionPago obligacion : obligaciones.values()) {
                if (obligacion.getIdProyecto() != idProyecto) {
                    continue;
                }
                if (obligacion.getEstadoPago() != EstadoPago.PENDIENTE
                        && obligacion.getEstadoPago() != EstadoPago.PARCIAL) {
                    continue;
                }
                ConceptoContable concepto = conceptos.get(obligacion.getIdConcepto());
                if (concepto != null && concepto.isObligatorioParaDefensa()) {
                    total = total.add(obligacion.getSaldoPendiente());
                }
            }
            return total.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public ResumenFinancieroGlobalDTO obtenerResumenFinancieroGlobal() {
            BigDecimal recaudado = MONTO_CERO;
            BigDecimal porCobrar = MONTO_CERO;
            int pendientes = 0;
            for (ObligacionPago ob : obligaciones.values()) {
                if (ob.getEstadoPago() != EstadoPago.ANULADO) {
                    recaudado = recaudado.add(ob.getMontoPagado());
                }
                if (ob.getEstadoPago() == EstadoPago.PENDIENTE || ob.getEstadoPago() == EstadoPago.PARCIAL) {
                    porCobrar = porCobrar.add(ob.getSaldoPendiente());
                    pendientes++;
                }
            }
            BigDecimal egresos = libroDiario.stream()
                    .filter(m -> m.getTipoMovimiento() == TipoMovimientoContable.EGRESO)
                    .map(MovimientoContable::getHaber)
                    .reduce(MONTO_CERO, BigDecimal::add);
            return new ResumenFinancieroGlobalDTO(
                    recaudado, porCobrar, egresos, recaudado.subtract(egresos), pendientes);
        }

        @Override
        public List<EstadoCuentaProyectoDTO> obtenerEstadoCuentaProyectos(int limite) {
            List<EstadoCuentaProyectoDTO> filas = new ArrayList<>();
            for (Proyecto proyecto : proyectoRepository.listarTodos()) {
                List<ObligacionPago> delProyecto = listarPorProyecto(proyecto.getId());
                BigDecimal totalOb = delProyecto.stream()
                        .map(ObligacionPago::getMontoTotal)
                        .reduce(MONTO_CERO, BigDecimal::add);
                BigDecimal totalPagado = delProyecto.stream()
                        .map(ObligacionPago::getMontoPagado)
                        .reduce(MONTO_CERO, BigDecimal::add);
                BigDecimal saldo = delProyecto.stream()
                        .map(ObligacionPago::getSaldoPendiente)
                        .reduce(MONTO_CERO, BigDecimal::add);
                String solvencia = saldo.compareTo(BigDecimal.ZERO) == 0 ? "SOLVENTE" : "PENDIENTE";
                BigDecimal arancel = arancelesPorModalidad.getOrDefault(proyecto.getIdModalidad(), ARANCEL_TESIS);

                filas.add(new EstadoCuentaProyectoDTO(
                        proyecto.getId(),
                        proyecto.getCodigoProyecto(),
                        proyecto.getTitulo(),
                        "Modalidad #" + proyecto.getIdModalidad(),
                        arancel,
                        "Estudiante Titular",
                        totalOb,
                        totalPagado,
                        saldo,
                        solvencia));
                if (filas.size() >= limite) {
                    break;
                }
            }
            return filas;
        }

        @Override
        public List<ResumenContableModalidadDTO> obtenerResumenContablePorModalidad() {
            ResumenFinancieroGlobalDTO global = obtenerResumenFinancieroGlobal();
            int totalProyectos = proyectoRepository.listarTodos().size();
            BigDecimal totalAranceles = obligaciones.values().stream()
                    .map(ObligacionPago::getMontoTotal)
                    .reduce(MONTO_CERO, BigDecimal::add);
            return List.of(new ResumenContableModalidadDTO(
                    "Proyecto de Grado",
                    "2026-I",
                    totalProyectos,
                    totalAranceles,
                    global.totalRecaudado(),
                    global.saldoPorCobrar(),
                    global.totalEgresos(),
                    global.balanceNeto()));
        }
    }
}
