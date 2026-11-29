package edu.nur.proyectos.config;

import edu.nur.proyectos.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Encapsula la configuración de conexión a MySQL cargada desde {@code db.properties}
 * (archivo en {@code resources/db.properties} o classpath {@code /db.properties}),
 * permitiendo sobrescribir credenciales vía variables de entorno.
 */
public final class DatabaseConfig {

    public static final String PROP_URL = "db.url";
    public static final String PROP_USER = "db.user";
    public static final String PROP_PASSWORD = "db.password";

    public static final String ENV_URL = "NUR_DB_URL";
    public static final String ENV_USER = "NUR_DB_USER";
    public static final String ENV_PASSWORD = "NUR_DB_PASSWORD";

    private static final String CLASSPATH_CONFIG = "/db.properties";
    private static final Path RUTA_LOCAL_POR_DEFECTO = Path.of("resources", "db.properties");

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig(String url, String user, String password) {
        this.url = validarObligatorio(url, PROP_URL, ENV_URL);
        this.user = validarObligatorio(user, PROP_USER, ENV_USER);
        this.password = validarObligatorio(password, PROP_PASSWORD, ENV_PASSWORD);
    }

    /**
     * Carga la configuración buscando primero en {@code resources/db.properties}
     * y luego en el classpath {@code /db.properties}, aplicando sobrescrituras
     * desde variables de entorno {@code NUR_DB_*}.
     */
    public static DatabaseConfig cargarPorDefecto() {
        Properties propiedades = new Properties();
        cargarArchivoLocalOClasspath(propiedades);
        return construirConOverridesDeEntorno(propiedades);
    }

    /**
     * Carga la configuración desde una ruta explícita de archivo {@code .properties},
     * aplicando sobrescrituras desde variables de entorno {@code NUR_DB_*}.
     */
    public static DatabaseConfig desdeArchivo(Path rutaArchivo) {
        if (rutaArchivo == null) {
            throw new PersistenciaException("La ruta del archivo de configuración de base de datos no puede ser nula.");
        }
        if (!Files.exists(rutaArchivo)) {
            throw new PersistenciaException("No se encontró el archivo de configuración de base de datos: " + rutaArchivo);
        }
        Properties propiedades = new Properties();
        try (InputStream entrada = Files.newInputStream(rutaArchivo)) {
            propiedades.load(entrada);
        } catch (IOException ex) {
            throw new PersistenciaException(
                    "No se pudo leer el archivo de configuración de base de datos: " + rutaArchivo, ex);
        }
        return construirConOverridesDeEntorno(propiedades);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + ", password=***]";
    }

    private static void cargarArchivoLocalOClasspath(Properties propiedades) {
        if (Files.isRegularFile(RUTA_LOCAL_POR_DEFECTO)) {
            try (InputStream entrada = Files.newInputStream(RUTA_LOCAL_POR_DEFECTO)) {
                propiedades.load(entrada);
                return;
            } catch (IOException ex) {
                throw new PersistenciaException(
                        "Error al leer el archivo local de configuración: " + RUTA_LOCAL_POR_DEFECTO, ex);
            }
        }

        try (InputStream entrada = DatabaseConfig.class.getResourceAsStream(CLASSPATH_CONFIG)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException ex) {
            throw new PersistenciaException(
                    "Error al leer la configuración de base de datos desde classpath: " + CLASSPATH_CONFIG, ex);
        }
    }

    private static DatabaseConfig construirConOverridesDeEntorno(Properties propiedades) {
        String urlResuelta = resolverValor(propiedades.getProperty(PROP_URL), System.getenv(ENV_URL));
        String userResuelto = resolverValor(propiedades.getProperty(PROP_USER), System.getenv(ENV_USER));
        String passwordResuelto = resolverValor(propiedades.getProperty(PROP_PASSWORD), System.getenv(ENV_PASSWORD));
        return new DatabaseConfig(urlResuelta, userResuelto, passwordResuelto);
    }

    private static String resolverValor(String valorPropiedad, String valorEntorno) {
        if (valorEntorno != null && !valorEntorno.isBlank()) {
            return valorEntorno.trim();
        }
        return valorPropiedad != null ? valorPropiedad.trim() : null;
    }

    private static String validarObligatorio(String valor, String clavePropiedad, String variableEntorno) {
        if (valor == null || valor.isBlank()) {
            throw new PersistenciaException(String.format(
                    "Configuración de base de datos incompleta: defina '%s' en resources/db.properties (o classpath %s) "
                            + "o la variable de entorno '%s'.",
                    clavePropiedad, CLASSPATH_CONFIG, variableEntorno));
        }
        return valor.trim();
    }
}
