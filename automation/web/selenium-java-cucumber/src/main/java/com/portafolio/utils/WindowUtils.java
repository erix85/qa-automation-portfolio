package com.portafolio.utils;

import java.util.Set;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utilidad centralizada para manejar pestañas y ventanas del navegador.
 *
 * <p><b>Responsabilidad única:</b> abrir, cerrar, cambiar y consultar
 * pestañas/ventanas. Los handles se obtienen en runtime (no se hardcodean)
 * y se guardan en un {@link ThreadLocal} para aislar el estado entre hilos
 * paralelos.</p>
 *
 * <p><b>Diferencia entre pestaña y ventana:</b></p>
 * <ul>
 *   <li><b>Pestaña ({@code WindowType.TAB}):</b> comparte la sesión del
 *       navegador (cookies, localStorage, caché).</li>
 *   <li><b>Ventana ({@code WindowType.WINDOW}):</b> es un contexto separado
 *       del navegador.</li>
 * </ul>
 *
 * <p><b>Sobre el cierre:</b> {@code driver.close()} cierra la pestaña/ventana
 * actual (la que tiene el foco), independientemente de si es pestaña o ventana.
 * Si es la última, el navegador se cierra. Para cerrar una pestaña/ventana
 * específica, primero cambia el foco con {@link #switchToWindow(String)} y
 * luego llama a {@link #closeCurrent()}.</p>
 *
 * <p><b>Por qué ThreadLocal:</b> en ejecución paralela, cada hilo tiene su
 * propio navegador (DriverManager). El handle de la pestaña anterior es
 * específico del hilo; un ThreadLocal garantiza que un hilo no vea el handle
 * de otro.</p>
 *
 * <p><b>Principio de diseño:</b> agnóstico al framework de testing. No conoce
 * a Cucumber ni a TestNG. Solo depende de Selenium.</p>
 *
 * @author Erick
 */
public final class WindowUtils {

    private static final Logger log = LoggerFactory.getLogger(WindowUtils.class);

    /**
     * Guarda el handle de la pestaña/ventana anterior para poder volver a ella
     * después de cerrar la actual. Es ThreadLocal para aislar entre hilos.
     */
    private static final ThreadLocal<String> PREVIOUS_HANDLE = new ThreadLocal<>();

    private WindowUtils() {
        // Clase de utilidad, no instanciable
    }

    // ═══════════════════ APERTURA ═══════════════════

    /**
     * Abre una nueva pestaña en el navegador actual.
     *
     * <p>Guarda el handle de la pestaña actual en {@link #PREVIOUS_HANDLE}
     * antes de abrir la nueva, para poder volver después con
     * {@link #switchToPreviousTab()}.</p>
     *
     * @return el handle de la nueva pestaña
     */
    public static String openNewTab() {
        WebDriver driver = DriverManager.getDriver();
        String previous = driver.getWindowHandle();
        PREVIOUS_HANDLE.set(previous);
        log.debug("📑 Abriendo nueva pestaña. Handle anterior guardado: {}", previous);

        driver.switchTo().newWindow(WindowType.TAB);
        String newHandle = driver.getWindowHandle();

        // Establecer el tamaño exacto de la pestaña (1920x1080)
        try {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } catch (Exception e) {
            log.debug("No se pudo establecer el tamaño de la pestaña (probablemente headless): {}", e.getMessage());
        }

        log.info("✅ Nueva pestaña abierta. Handle: {}", newHandle);
        return newHandle;
    }

    /**
     * Abre una nueva ventana en el navegador actual.
     *
     * <p>Guarda el handle de la ventana actual en {@link #PREVIOUS_HANDLE}
     * antes de abrir la nueva, para poder volver después con
     * {@link #switchToPreviousTab()}.</p>
     *
     * @return el handle de la nueva ventana
     */
    public static String openNewWindow() {
        WebDriver driver = DriverManager.getDriver();
        String previous = driver.getWindowHandle();
        PREVIOUS_HANDLE.set(previous);
        log.debug("🪟 Abriendo nueva ventana. Handle anterior guardado: {}", previous);

        driver.switchTo().newWindow(WindowType.WINDOW);
        String newHandle = driver.getWindowHandle();

        // Establecer el tamaño exacto de la ventana (1920x1080)
        try {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } catch (Exception e) {
            log.debug("No se pudo establecer el tamaño de la ventana (probablemente headless): {}", e.getMessage());
        }

        log.info("✅ Nueva ventana abierta. Handle: {}", newHandle);
        return newHandle;
    }

    // ═══════════════════ CIERRE ═══════════════════

    /**
     * Cierra la pestaña/ventana actual.
     *
     * <p><b>Comportamiento:</b> {@code driver.close()} cierra la pestaña/ventana
     * actual (la que tiene el foco). Si es la última pestaña/ventana abierta,
     * el navegador se cierra completamente. Si hay otras pestañas/ventanas
     * abiertas, el navegador sigue abierto.</p>
     *
     * <p><b>Importante:</b> después de cerrar, el driver queda sin foco.
     * Debes llamar a {@link #switchToPreviousTab()} o
     * {@link #switchToWindow(String)} para volver a una pestaña/ventana activa.</p>
     */
    public static void closeCurrent() {
        WebDriver driver = DriverManager.getDriver();
        String current = driver.getWindowHandle();
        log.debug("❌ Cerrando pestaña/ventana actual: {}", current);
        driver.close();
        log.info("✅ Pestaña/ventana cerrada: {}", current);
    }

    // ═══════════════════ CAMBIO DE CONTEXTO ═══════════════════

    /**
     * Cambia a la pestaña/ventana anterior (la que estaba activa antes de
     * llamar a {@link #openNewTab()} o {@link #openNewWindow()}).
     *
     * <p>Lee el handle guardado en {@link #PREVIOUS_HANDLE} y cambia a él.
     * Después limpia el ThreadLocal para evitar que un handle obsoleto
     * persista entre escenarios.</p>
     */
    public static void switchToPreviousTab() {
        WebDriver driver = DriverManager.getDriver();
        String previous = PREVIOUS_HANDLE.get();
        if (previous == null) {
            throw new IllegalStateException(
                    "No hay pestaña/ventana anterior guardada. " +
                    "¿Olvidaste llamar a openNewTab() u openNewWindow()?");
        }
        log.debug("🔄 Cambiando a pestaña/ventana anterior: {}", previous);
        driver.switchTo().window(previous);
        PREVIOUS_HANDLE.remove();
        log.info("✅ Cambiado a pestaña/ventana anterior: {}", previous);
    }

    /**
     * Cambia a una pestaña/ventana específica por su handle.
     *
     * @param handle el handle de la pestaña/ventana destino
     */
    public static void switchToWindow(String handle) {
        WebDriver driver = DriverManager.getDriver();
        log.debug("🔄 Cambiando a pestaña/ventana: {}", handle);
        driver.switchTo().window(handle);
        log.info("✅ Cambiado a pestaña/ventana: {}", handle);
    }

    // ═══════════════════ CONSULTAS ═══════════════════

    /**
     * Devuelve el handle de la pestaña/ventana actual.
     */
    public static String getCurrentHandle() {
        return DriverManager.getDriver().getWindowHandle();
    }

    /**
     * Devuelve todos los handles de pestañas/ventanas abiertas.
     */
    public static Set<String> getAllHandles() {
        return DriverManager.getDriver().getWindowHandles();
    }

    /**
     * Devuelve el número de pestañas/ventanas abiertas.
     */
    public static int getTabCount() {
        return getAllHandles().size();
    }

    /**
     * Devuelve el título de la pestaña/ventana actual.
     */
    public static String getWindowTitle() {
        return DriverManager.getDriver().getTitle();
    }

    /**
     * Devuelve la URL de la pestaña/ventana actual.
     */
    public static String getWindowUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    /**
     * Limpia el handle anterior guardado en el ThreadLocal.
     *
     * <p>Se llama en {@code Hooks.@After} para garantizar que no quede
     * estado residual entre escenarios.</p>
     */
    public static void clear() {
        PREVIOUS_HANDLE.remove();
    }
}