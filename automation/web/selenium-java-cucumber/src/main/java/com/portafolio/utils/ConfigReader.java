package com.portafolio.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Lector centralizado de configuracion.
 *
 * <p><b>Responsabilidad unica:</b> cargar el archivo {@code qa.properties}
 * del classpath y exponer sus valores como metodos estaticos tipados.</p>
 *
 * <p><b>Principio de diseno:</b> agnostico al framework de testing.
 * No conoce Cucumber, JUnit ni TestNG.</p>
 *
 * <p><b>Multi-SUT:</b> el framework soporta multiples sitios (SUTs).
 * Cada sitio tiene su propio prefijo en el archivo de configuracion:</p>
 * <ul>
 *   <li>{@code demoblaze.*} - Flujo de negocio E2E</li>
 *   <li>{@code demoqa.*} - Elementos complejos web</li>
 * </ul>
 *
 * <p><b>Prioridad de propiedades:</b> las propiedades del sistema
 * ({@code -Dclave=valor}) tienen prioridad sobre las del archivo
 * {@code qa.properties}. Esto permite sobrescribir valores sin modificar
 * el archivo, ideal para CI/CD.</p>
 *
 * <p><b>Retrocompatibilidad:</b> los metodos {@code getBaseUrl()},
 * {@code getPath()} y {@code getFullUrl()} se mantienen por compatibilidad
 * con codigo existente. Apuntan a DemoBlaze. Para codigo nuevo usar
 * {@link #getSiteUrl(String, String)}.</p>
 *
 * @author Erick
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();
    private static final String CONFIG_FILE = "config/qa.properties";

    /** Nombre del sitio DemoBlaze para {@link #getSiteUrl(String, String)}. */
    public static final String SITE_DEMOBLAZE = "demoblaze";

    /** Nombre del sitio DemoQA para {@link #getSiteUrl(String, String)}. */
    public static final String SITE_DEMOQA = "demoqa";

    static {
        try (InputStream is = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (is == null) {
                throw new IllegalStateException(
                        "No se encontro " + CONFIG_FILE + " en el classpath");
            }
            PROPERTIES.load(is);

        } catch (IOException e) {
            throw new RuntimeException("Error cargando " + CONFIG_FILE, e);
        }
    }

    private ConfigReader() {
        // Clase de utilidad
    }

    // ═══════════════════ API MULTI-SUT (RECOMENDADA) ═══════════════════

    /**
     * Construye la URL completa para un sitio y path especifico.
     *
     * <p><b>Ejemplos:</b></p>
     * <pre>
     * // URL de la home de DemoBlaze
     * ConfigReader.getSiteUrl(ConfigReader.SITE_DEMOBLAZE, "home.path");
     * // Retorna: https://www.demoblaze.com/index.html
     *
     * // URL de alerts de DemoQA
     * ConfigReader.getSiteUrl(ConfigReader.SITE_DEMOQA, "alerts.path");
     * // Retorna: https://demoqa.com/alerts
     * </pre>
     *
     * @param site    nombre del sitio ("demoblaze", "demoqa")
     * @param pathKey clave del path (ej. "home.path", "alerts.path")
     * @return URL completa (base + path)
     */
    public static String getSiteUrl(String site, String pathKey) {
        String baseKey = site + ".base.url";
        String pathFullKey = site + "." + pathKey;
        return get(baseKey) + get(pathFullKey);
    }

    /**
     * Devuelve la URL base de un sitio especifico.
     *
     * @param site nombre del sitio ("demoblaze", "demoqa")
     * @return URL base del sitio
     */
    public static String getSiteBaseUrl(String site) {
        return get(site + ".base.url");
    }

    // ═══════════════════ API RETROCOMPATIBLE (DEPRECADA) ═══════════════════

    /**
     * Devuelve la URL base de la aplicacion por defecto.
     *
     * @deprecated Usar {@link #getSiteBaseUrl(String)} con el nombre del sitio.
     *             Este metodo apunta a DemoBlaze.
     */
    @Deprecated
    public static String getBaseUrl() {
        return get("base.url");
    }

    /**
     * Devuelve una ruta relativa del sitio por defecto.
     *
     * @deprecated Usar {@link #getSiteUrl(String, String)} en su lugar.
     */
    @Deprecated
    public static String getPath(String key) {
        return get(key);
    }

    /**
     * Construye la URL completa: base.url + path.
     *
     * @deprecated Usar {@link #getSiteUrl(String, String)} en su lugar.
     *             Este metodo apunta a DemoBlaze.
     */
    @Deprecated
    public static String getFullUrl(String pathKey) {
        return getBaseUrl() + get(pathKey);
    }

    // ═══════════════════ TIPOS TIPADOS ═══════════════════

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    // ═══════════════════ SELENIUM GRID ═══════════════════

    /**
     * Indica si el framework esta configurado para usar Selenium Grid.
     *
     * <p>Prioriza la propiedad del sistema ({@code -Dgrid.url=...}) sobre el
     * archivo {@code qa.properties}.</p>
     *
     * @return {@code true} si {@code grid.url} esta definida y no vacia
     */
    public static boolean isGridEnabled() {
        return !getGridUrl().isEmpty();
    }

    /**
     * Devuelve la URL del Selenium Grid, priorizando la propiedad del sistema.
     *
     * @return la URL del Grid, o cadena vacia si no esta configurada
     */
    public static String getGridUrl() {
        // 1) Prioridad: propiedad del sistema
        String systemGridUrl = System.getProperty("grid.url", "").trim();
        if (!systemGridUrl.isEmpty()) {
            return systemGridUrl;
        }
        // 2) Fallback: archivo de configuracion
        return PROPERTIES.getProperty("grid.url", "").trim();
    }

    // ═══════════════════ HELPERS PRIVADOS ═══════════════════

    /**
     * Devuelve el valor de una propiedad, priorizando las propiedades del
     * sistema sobre el archivo de configuracion.
     */
    private static String get(String key) {
        // 1) Prioridad: propiedad del sistema
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.trim().isEmpty()) {
            return systemValue.trim();
        }

        // 2) Fallback: archivo de configuracion
        String fileValue = PROPERTIES.getProperty(key);
        if (fileValue == null) {
            throw new IllegalArgumentException(
                    "Propiedad no encontrada ni en el sistema ni en " +
                    CONFIG_FILE + ": " + key);
        }
        return fileValue.trim();
    }
}