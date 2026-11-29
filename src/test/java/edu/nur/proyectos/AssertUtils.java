package edu.nur.proyectos;

import java.util.Objects;

/**
 * Utilidad liviana de aserciones para la suite de pruebas sin dependencias externas.
 * Aplica SRP concentrando únicamente la verificación de expectativas y el reporte claro de fallos.
 */
public final class AssertUtils {

    private AssertUtils() {
    }

    public static void assertTrue(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError("Se esperaba true: " + mensaje);
        }
    }

    public static void assertFalse(boolean condicion, String mensaje) {
        if (condicion) {
            throw new AssertionError("Se esperaba false: " + mensaje);
        }
    }

    public static void assertEquals(Object esperado, Object actual, String mensaje) {
        if (!Objects.equals(esperado, actual)) {
            throw new AssertionError(String.format(
                    "%s | Esperado: <%s> pero fue: <%s>", mensaje, esperado, actual));
        }
    }

    public static void assertNotNull(Object objeto, String mensaje) {
        if (objeto == null) {
            throw new AssertionError("Se esperaba un valor no nulo: " + mensaje);
        }
    }

    public static <T extends Throwable> T assertThrows(Class<T> tipoEsperado, Runnable accion, String mensaje) {
        Objects.requireNonNull(tipoEsperado, "El tipo de excepción esperado es obligatorio.");
        Objects.requireNonNull(accion, "La acción a evaluar es obligatoria.");
        try {
            accion.run();
        } catch (Throwable lanzada) {
            if (tipoEsperado.isInstance(lanzada)) {
                return tipoEsperado.cast(lanzada);
            }
            throw new AssertionError(String.format(
                    "%s | Se esperaba excepción <%s> pero se lanzó <%s>: %s",
                    mensaje, tipoEsperado.getName(), lanzada.getClass().getName(), lanzada.getMessage()),
                    lanzada);
        }
        throw new AssertionError(String.format(
                "%s | Se esperaba excepción <%s> pero no se lanzó ninguna.",
                mensaje, tipoEsperado.getName()));
    }
}
