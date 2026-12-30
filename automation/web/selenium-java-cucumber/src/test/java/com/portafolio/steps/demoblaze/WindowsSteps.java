package com.portafolio.steps;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.portafolio.utils.WindowUtils;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Allure;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import com.portafolio.utils.ScenarioContext;

/**
 * Step Definitions específicos del manejo de pestañas y ventanas.
 *
 * <p><b>Responsabilidad:</b> traducir los pasos de Gherkin relacionados con
 * pestañas/ventanas a llamadas a {@link WindowUtils}.</p>
 *
 * @author Erick
 */
public class WindowsSteps {

    private static final Logger log = LoggerFactory.getLogger(WindowsSteps.class);

    // ═══════════════════ WHEN ═══════════════════

    @Cuando("abre una nueva pestaña")
    @Story("Manejo de pestañas")
    @Severity(SeverityLevel.CRITICAL)
    public void abrirNuevaPestana() {
        log.info("🎬 When: abriendo nueva pestaña");
        Allure.step("Abrir nueva pestaña", () -> {
            String handleA = WindowUtils.getCurrentHandle();
            ScenarioContext.setWindowHandle("tabA", handleA);
            WindowUtils.openNewTab();
        });
    }

    @Cuando("abre una nueva ventana")
    @Story("Manejo de ventanas")
    @Severity(SeverityLevel.CRITICAL)
    public void abrirNuevaVentana() {
        log.info("🎬 When: abriendo nueva ventana");
        Allure.step("Abrir nueva ventana", () -> {
            WindowUtils.openNewWindow();
        });
    }

    @Cuando("cierra la pestaña actual")
    @Story("Manejo de pestañas")
    @Severity(SeverityLevel.CRITICAL)
    public void cerrarPestanaActual() {
        log.info("🎬 When: cerrando pestaña/ventana actual");
        Allure.step("Cerrar pestaña/ventana actual", () -> {
            WindowUtils.closeCurrent();
        });
    }

    @Cuando("cambia a la pestaña anterior")
    @Story("Manejo de pestañas")
    @Severity(SeverityLevel.CRITICAL)
    public void cambiarAPestanaAnterior() {
        log.info("🎬 When: cambiando a pestaña anterior");
        Allure.step("Cambiar a pestaña anterior", () -> {
            WindowUtils.switchToPreviousTab();
        });
    }

    @Cuando("cierra la ventana actual")
    @Story("Manejo de ventanas")
    @Severity(SeverityLevel.CRITICAL)
    public void cerrarVentanaActual() {
        log.info("🎬 When: cerrando ventana actual");
        Allure.step("Cerrar ventana actual", () -> {
            WindowUtils.closeCurrent();
        });
    }

    @Cuando("cambia a la ventana anterior")
    @Story("Manejo de ventanas")
    @Severity(SeverityLevel.CRITICAL)
    public void cambiarAVentanaAnterior() {
        log.info("🎬 When: cambiando a ventana anterior");
        Allure.step("Cambiar a ventana anterior", () -> {
            WindowUtils.switchToPreviousTab();
        });
    }

    // ═══════════════════ THEN ═══════════════════

    @Entonces("debería ver {int} pestañas abiertas")
    @Story("Manejo de pestañas")
    @Severity(SeverityLevel.NORMAL)
    public void deberiaVerPestanasAbiertas(int expectedCount) {
        log.info("✅ Then: validando {} pestañas abiertas", expectedCount);
        int actualCount = WindowUtils.getTabCount();
        Allure.step("Validar número de pestañas", () -> {
            Assert.assertEquals(actualCount, expectedCount,
                    "Se esperaban " + expectedCount + " pestañas pero se encontraron " + actualCount);
        });
    }

    @Entonces("el título de la pestaña actual es {string}")
    @Story("Manejo de pestañas")
    @Severity(SeverityLevel.NORMAL)
    public void elTituloDeLaPestanaActualEs(String expectedTitle) {
        log.info("✅ Then: validando título de la pestaña actual '{}'", expectedTitle);
        String actualTitle = WindowUtils.getWindowTitle();
        Allure.step("Validar título de la pestaña", () -> {
            Assert.assertEquals(actualTitle, expectedTitle,
                    "Se esperaba: '" + expectedTitle + "' pero se obtuvo: '" + actualTitle + "'");
        });
    }
}