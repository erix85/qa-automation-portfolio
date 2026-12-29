package com.portafolio.utils;

import java.util.HashMap;
import java.util.Map;

import com.portafolio.models.User;

/**
 * Contexto por hilo para compartir estado entre steps del mismo escenario.
 *
 * <p><b>Problema que resuelve:</b> en ejecución paralela, varios escenarios
 * corren simultáneamente. Si un escenario crea un usuario y otro lo lee desde
 * un almacén compartido (como {@link GeneratedUserStore}), se mezclan datos
 * entre escenarios.</p>
 *
 * <p><b>Solución:</b> un {@link ThreadLocal} con un {@link Map} de atributos
 * por hilo. Cada escenario (hilo) tiene su propio mapa aislado. Los datos se
 * limpian en {@code Hooks.@Before} y {@code Hooks.@After}.</p>
 *
 * <p><b>Uso:</b></p>
 * <pre>
 * // Guardar el usuario del escenario
 * ScenarioContext.setUser(newUser);
 *
 * // Leer el usuario del escenario
 * User user = ScenarioContext.getUser();
 * </pre>
 *
 * <p><b>Principio de diseño:</b> agnóstico al framework de testing. No conoce
 * Cucumber ni TestNG. Solo depende de {@link ThreadLocal}.</p>
 *
 * @author Erick
 */

public final class ScenarioContext {

    private static final ThreadLocal<Map<String, Object>> CONTEXT =
            ThreadLocal.withInitial(HashMap::new);

    private static final String KEY_USER = "user";

    private ScenarioContext() {
        // Clase de utilidad, no instanciable
    }

    // ═══════════════════ API PÚBLICA ═══════════════════

    /**
     * Guarda el usuario del escenario actual (en el hilo actual).
     *
     * @param user el usuario recién registrado en el escenario
     */
    public static void setUser(User user) {
        CONTEXT.get().put(KEY_USER, user);
    }

    /**
     * Devuelve el usuario del escenario actual (en el hilo actual).
     *
     * @return el usuario, o {@code null} si no se ha guardado ninguno
     */
    public static User getUser() {
        return (User) CONTEXT.get().get(KEY_USER);
    }

    /**
     * Guarda un handle de pestaña/ventana en el contexto del escenario actual.
     *
     * @param key clave del handle (por ejemplo, "tabA", "tabB")
     * @param handle el handle de la pestaña/ventana
     */
    public static void setWindowHandle(String key, String handle) {
        CONTEXT.get().put("handle_" + key, handle);
    }

    /**
     * Devuelve un handle de pestaña/ventana del contexto del escenario actual.
     *
     * @param key clave del handle (por ejemplo, "tabA", "tabB")
     * @return el handle, o {@code null} si no se ha guardado
     */
    public static String getWindowHandle(String key) {
        return (String) CONTEXT.get().get("handle_" + key);
    }

    /**
     * Verifica si el escenario actual tiene un usuario guardado.
     */
    public static boolean hasUser() {
        return CONTEXT.get().containsKey(KEY_USER);
    }

    

    /**
     * Limpia todo el contexto del hilo actual.
     * Se llama en {@code Hooks.@Before} y {@code Hooks.@After}.
     */
    public static void clear() {
        CONTEXT.remove();
    }
}