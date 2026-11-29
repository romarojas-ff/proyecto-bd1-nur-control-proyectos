package edu.nur.proyectos;

import java.util.Map;

/**
 * Ejecutor principal de la suite de pruebas unitarias POO y pruebas de integración MySQL.
 * Soporta el parámetro opcional {@code --solo-unitarias} para omitir las pruebas JDBC contra BD.
 */
public final class TestRunner {

    private static final String FLAG_SOLO_UNITARIAS = "--solo-unitarias";

    private TestRunner() {
    }

    public static void main(String[] args) {
        boolean soloUnitarias = contieneFlagSoloUnitarias(args);

        System.out.println("=================================================================");
        System.out.println("  SUITE DE PRUEBAS - CONTROL DE PROYECTOS ACADÉMICOS (NUR)");
        System.out.println("  Modo: " + (soloUnitarias ? "SOLO UNITARIAS" : "UNITARIAS + INTEGRACIÓN MYSQL"));
        System.out.println("=================================================================");

        ResumenEjecucion resumen = new ResumenEjecucion();

        ejecutarSuite("DominioPooTest", new DominioPooTest().obtenerCasos(), resumen);
        ejecutarSuite("ServiciosTransaccionalesTest", new ServiciosTransaccionalesTest().obtenerCasos(), resumen);
        ejecutarSuite("ContabilidadTest", new ContabilidadTest().obtenerCasos(), resumen);
        ejecutarSuite("SeguridadYCrudTest", new SeguridadYCrudTest().obtenerCasos(), resumen);

        if (!soloUnitarias) {
            ejecutarIntegracionMysql(resumen);
        } else {
            System.out.println();
            System.out.println("[SKIP] IntegracionMysqlTest omitida por argumento " + FLAG_SOLO_UNITARIAS);
        }

        System.out.println();
        System.out.println("=================================================================");
        System.out.printf("  RESUMEN FINAL: %d/%d pruebas aprobadas (%d fallidas)%n",
                resumen.aprobadas, resumen.total, resumen.fallidas);
        System.out.println("=================================================================");

        if (resumen.fallidas > 0) {
            System.exit(1);
        }
    }

    private static boolean contieneFlagSoloUnitarias(String[] args) {
        if (args == null) {
            return false;
        }
        for (String arg : args) {
            if (FLAG_SOLO_UNITARIAS.equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private static void ejecutarIntegracionMysql(ResumenEjecucion resumen) {
        try (IntegracionMysqlTest suiteIntegracion = new IntegracionMysqlTest()) {
            ejecutarSuite("IntegracionMysqlTest", suiteIntegracion.obtenerCasos(), resumen);
        } catch (Throwable ex) {
            resumen.total++;
            resumen.fallidas++;
            System.out.printf("[FAIL] IntegracionMysqlTest :: Inicialización -> %s: %s%n",
                    ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private static void ejecutarSuite(String nombreSuite, Map<String, Runnable> casos, ResumenEjecucion resumen) {
        System.out.println();
        System.out.println("--- " + nombreSuite + " ---");
        for (Map.Entry<String, Runnable> entrada : casos.entrySet()) {
            String nombreCaso = entrada.getKey();
            resumen.total++;
            try {
                entrada.getValue().run();
                resumen.aprobadas++;
                System.out.printf("[PASS] %s :: %s%n", nombreSuite, nombreCaso);
            } catch (Throwable ex) {
                resumen.fallidas++;
                System.out.printf("[FAIL] %s :: %s -> %s: %s%n",
                        nombreSuite, nombreCaso, ex.getClass().getSimpleName(), ex.getMessage());
            }
        }
    }

    private static final class ResumenEjecucion {
        private int total;
        private int aprobadas;
        private int fallidas;
    }
}
