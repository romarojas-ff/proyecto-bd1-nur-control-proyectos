package edu.nur.proyectos.service;

import edu.nur.proyectos.exception.ReglaNegocioException;
import edu.nur.proyectos.model.LogAccesoConsulta;
import edu.nur.proyectos.model.UsuarioSistema;
import edu.nur.proyectos.repository.SeguridadRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de negocio responsable de la autenticación de usuarios, validación de fortaleza
 * de contraseñas, gestión de sesión activa y registro de logs de acceso y consultas.
 */
public class SeguridadService {

    public static final int LONGITUD_MINIMA_CONTRASENA = 8;
    public static final String EVENTO_LOGIN_OK = "LOGIN_OK";
    public static final String EVENTO_LOGIN_FALLIDO = "LOGIN_FALLIDO";
    public static final String EVENTO_CONSULTA_REPORTE = "CONSULTA_REPORTE";
    public static final String EVENTO_OPERACION_CRUD = "OPERACION_CRUD";

    private static final String MODULO_AUTENTICACION = "AUTENTICACION";
    private static final String USUARIO_SISTEMA_POR_DEFECTO = "sistema";
    private static final long NANOSEGUNDOS_POR_MILISEGUNDO = 1_000_000L;

    private final SeguridadRepository seguridadRepository;
    private UsuarioSistema usuarioActual;

    public SeguridadService(SeguridadRepository seguridadRepository) {
        this.seguridadRepository = Objects.requireNonNull(
                seguridadRepository, "El repositorio de seguridad es obligatorio.");
    }

    public UsuarioSistema getUsuarioActual() {
        return usuarioActual;
    }

    public String getNombreUsuarioActivo() {
        return usuarioActual != null ? usuarioActual.getUsername() : USUARIO_SISTEMA_POR_DEFECTO;
    }

    /**
     * Verifica que una contraseña cumpla la política mínima de seguridad:
     * al menos 8 caracteres, una mayúscula, una minúscula y un dígito.
     */
    public boolean esContrasenaSegura(String password) {
        if (password == null || password.length() < LONGITUD_MINIMA_CONTRASENA) {
            return false;
        }
        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneDigito = false;
        for (int i = 0; i < password.length(); i++) {
            char caracter = password.charAt(i);
            if (Character.isUpperCase(caracter)) {
                tieneMayuscula = true;
            } else if (Character.isLowerCase(caracter)) {
                tieneMinuscula = true;
            } else if (Character.isDigit(caracter)) {
                tieneDigito = true;
            }
            if (tieneMayuscula && tieneMinuscula && tieneDigito) {
                return true;
            }
        }
        return false;
    }

    public UsuarioSistema iniciarSesion(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new ReglaNegocioException("El nombre de usuario es obligatorio.");
        }
        if (password == null || password.isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria.");
        }

        String usuarioLimpio = username.trim();
        long inicioNs = System.nanoTime();
        Optional<UsuarioSistema> resultado = seguridadRepository.autenticar(usuarioLimpio, password);
        int duracionMs = calcularDuracionMs(inicioNs);

        if (resultado.isEmpty()) {
            registrarLogSeguro(new LogAccesoConsulta(
                    null,
                    usuarioLimpio,
                    EVENTO_LOGIN_FALLIDO,
                    MODULO_AUTENTICACION,
                    "Intento de acceso fallido para el usuario: " + usuarioLimpio,
                    duracionMs));
            throw new ReglaNegocioException("Usuario o contraseña incorrectos.");
        }

        this.usuarioActual = resultado.get();
        registrarLogSeguro(new LogAccesoConsulta(
                usuarioActual.getId(),
                usuarioActual.getUsername(),
                EVENTO_LOGIN_OK,
                MODULO_AUTENTICACION,
                "Inicio de sesión exitoso con rol " + usuarioActual.getRolSistema(),
                duracionMs));
        return usuarioActual;
    }

    public void registrarConsulta(String modulo, String detalle, int duracionMs) {
        String moduloSeguro = normalizarValor(modulo, "REPORTES");
        String detalleSeguro = normalizarValor(detalle, "Consulta ejecutada");
        int duracionSegura = Math.max(0, duracionMs);
        Integer idUsuario = usuarioActual != null ? usuarioActual.getId() : null;

        registrarLogSeguro(new LogAccesoConsulta(
                idUsuario,
                getNombreUsuarioActivo(),
                EVENTO_CONSULTA_REPORTE,
                moduloSeguro,
                detalleSeguro,
                duracionSegura));
    }

    public void registrarOperacionCrud(String modulo, String detalle) {
        String moduloSeguro = normalizarValor(modulo, "GESTION");
        String detalleSeguro = normalizarValor(detalle, "Operación CRUD ejecutada");
        Integer idUsuario = usuarioActual != null ? usuarioActual.getId() : null;

        registrarLogSeguro(new LogAccesoConsulta(
                idUsuario,
                getNombreUsuarioActivo(),
                EVENTO_OPERACION_CRUD,
                moduloSeguro,
                detalleSeguro,
                0));
    }

    public List<LogAccesoConsulta> listarLogsRecientes(int limite) {
        if (limite <= 0) {
            throw new ReglaNegocioException("El límite de registros de log debe ser mayor que cero.");
        }
        return seguridadRepository.listarLogsRecientes(limite);
    }

    private void registrarLogSeguro(LogAccesoConsulta log) {
        try {
            seguridadRepository.registrarLog(log);
        } catch (RuntimeException ex) {
            System.err.println("[ADVERTENCIA][SeguridadService] No se pudo registrar el log ("
                    + log.getTipoEvento() + "): " + ex.getMessage());
        }
    }

    private static int calcularDuracionMs(long inicioNs) {
        long transcurridoMs = (System.nanoTime() - inicioNs) / NANOSEGUNDOS_POR_MILISEGUNDO;
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, transcurridoMs));
    }

    private static String normalizarValor(String valor, String porDefecto) {
        return (valor == null || valor.isBlank()) ? porDefecto : valor.trim();
    }
}
