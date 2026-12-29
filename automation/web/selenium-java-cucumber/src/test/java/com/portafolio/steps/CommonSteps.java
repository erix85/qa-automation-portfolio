package com.portafolio.steps;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.portafolio.pages.demoblaze.HomePage;
import com.portafolio.utils.AlertUtils;
import com.portafolio.models.User;
import com.portafolio.pages.demoblaze.SignupPage;
import com.portafolio.utils.GeneratedUserStore;
import com.portafolio.utils.ScenarioContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Allure;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import com.portafolio.utils.DriverManager;
import com.portafolio.utils.ConfigReader;
import com.portafolio.utils.WaitUtils;

/**
 * Step Definitions compartidos entre múltiples features.
 *
 * <p><b>Responsabilidad:</b> albergar steps genéricos que se reutilizan en
 * varios features (login, signup, carrito, checkout, etc.). Evita duplicar
 * definiciones de steps en clases distintas, lo cual causa
 * {@code DuplicateStepDefinitionException} en Cucumber.</p>
 *
 * @author Erick
 */
public class CommonSteps {

    private static final Logger log = LoggerFactory.getLogger(CommonSteps.class);

    private final HomePage homePage = new HomePage();
    private final SignupPage signupPage = new SignupPage();

    // ═══════════════════ GIVEN ═══════════════════

    @Dado("que el usuario está en la página principal de DemoBlaze")
    @Story("Acceso a la tienda")
    @Severity(SeverityLevel.BLOCKER)
    public void usuarioEnPaginaPrincipal() {
        log.info("📋 Given: usuario en la página principal de DemoBlaze");
        navegarALaHome();
        Allure.step("Verificar que la página principal está cargada", () -> {
            Assert.assertTrue(homePage.isPageLoaded(), "La página principal no cargó");
        });
    }

    // ═══════════════════ GIVEN — USUARIO NUEVO ═══════════════════

    /**
     * Registra un usuario nuevo único y lo deja disponible en el
     * {@link ScenarioContext} del hilo actual para los steps siguientes.
     *
     * <p><b>Flujo:</b></p>
     * <ol>
     *   <li>Navega a la home de DemoBlaze.</li>
     *   <li>Hace click en "Sign up".</li>
     *   <li>Genera un username único y completa el formulario.</li>
     *   <li>Confirma el registro.</li>
     *   <li>Valida {@code Sign up successful.} y acepta el alert.</li>
     *   <li>Persiste el usuario en {@link GeneratedUserStore} (después de confirmar).</li>
     *   <li>Guarda el usuario en el {@link ScenarioContext} del hilo actual.</li>
     * </ol>
     *
     * <p><b>Por qué el orden importa:</b> si el registro falla, no se persiste
     * ningún usuario fantasma en disco. Solo se persiste cuando DemoBlaze confirma
     * el registro con el alert {@code Sign up successful.}.</p>
     *
     * <p><b>Por qué en el ScenarioContext:</b> en ejecución paralela, varios
     * escenarios crean usuarios simultáneamente. El ScenarioContext aísla el
     * usuario de cada hilo, evitando que un escenario use el usuario de otro.</p>
     */
    @Dado("que existe un usuario nuevo registrado")
    @Story("Registro de usuario")
    @Severity(SeverityLevel.CRITICAL)
    public void existeUsuarioNuevoRegistrado() {
        log.info("📋 Given: registrando usuario nuevo único");

        // 1) Navegar a la home
        navegarALaHome();

        // 2) Abrir modal de Sign up
        Allure.step("Click en el enlace Sign up", () -> {
            homePage.clickOnLink("Sign up");
        });

        // 3) Generar username único y construir el User
        String uniqueUsername = generateUniqueUsername();
        User newUser = new User();
        newUser.setUsername(uniqueUsername);
        newUser.setPassword("SecurePass123!");
        newUser.setRole("CUSTOMER");
        newUser.setCreatedAt(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        newUser.setSource("CommonSteps.existeUsuarioNuevoRegistrado");

        log.info("   Usuario generado: {}", uniqueUsername);

        // 4) Completar formulario
        Allure.step("Completar formulario de registro", () -> {
            signupPage.enterUsername(uniqueUsername);
            signupPage.enterPassword(newUser.getPassword());
        });

        // 5) Confirmar registro
        Allure.step("Confirmar registro", () -> {
            signupPage.clickSignupButton();
        });

        // 6) Validar alert de éxito
        String alertText = Allure.step("Capturar texto del alert", () -> {
            return AlertUtils.getAlertText();
        });

        Allure.step("Validar alert 'Sign up successful.'", () -> {
            Assert.assertEquals(alertText, "Sign up successful.",
                    "El registro no se completó: " + alertText);
        });

        Allure.step("Aceptar alert", () -> {
            AlertUtils.acceptAlert();
        });

        // 7) Persistir SOLO después de confirmar
        GeneratedUserStore.save(newUser);

        // 8) Guardar en el contexto del hilo actual
        ScenarioContext.setUser(newUser);

        log.info("✅ Usuario nuevo registrado y disponible en el contexto: {}", uniqueUsername);
    }

    // ═══════════════════ HELPERS ═══════════════════

    /**
     * Genera un username único basado en timestamp + número aleatorio.
     */
    private String generateUniqueUsername() {
        long timestamp = System.currentTimeMillis();
        int random = (int) (Math.random() * 10000);
        return "qa_user_" + timestamp + "_" + random;
    }

    /**
     * Navega a la página principal de DemoBlaze.
     *
     * <p>Método privado para evitar duplicar la lógica entre el Given
     * {@code que el usuario está en la página principal} y el When
     * {@code navega a la página principal}.</p>
     */
    private void navegarALaHome() {
        Allure.step("Navegar a la página principal de DemoBlaze", () -> {
            homePage.navigateTo();
        });
    }

    // ═══════════════════ WHEN ═══════════════════

    @Cuando("hace click en el enlace {string}")
    @Story("Navegación")
    @Severity(SeverityLevel.NORMAL)
    public void hacerClickEnEnlace(String linkText) {
        log.info("🎬 When: click en enlace '{}'", linkText);

        Allure.step("Hacer click en el enlace: " + linkText, () -> {
            homePage.clickOnLink(linkText);
        });
    }

    // ═══════════════════ WHEN — NAVEGACIÓN Y CATEGORÍAS ═══════════════════

    @Cuando("navega a la página principal de DemoBlaze")
    @Story("Navegación")
    @Severity(SeverityLevel.NORMAL)
    public void navegarAPaginaPrincipal() {
        log.info("🎬 When: navegando a la página principal de DemoBlaze");
        navegarALaHome();
    }

        @Cuando("recarga la página actual")
        @Story("Navegación")
        @Severity(SeverityLevel.NORMAL)
        public void recargarPaginaActual() {
            log.info("🎬 When: recargando página actual");
            Allure.step("Recargar página actual", () -> {
                DriverManager.getDriver().navigate().refresh();
            });
        }


     @Cuando("navega al carrito")
    @Story("Navegación")
    @Severity(SeverityLevel.NORMAL)
    public void navegarAlCarrito() {
        log.info("🎬 When: navegando al carrito");
        Allure.step("Navegar al carrito", () -> {
            DriverManager.getDriver().get(ConfigReader.getSiteUrl(
                    ConfigReader.SITE_DEMOBLAZE, "cart.path"));
        });
    }   

    @Cuando("selecciona la categoría {string}")
    @Story("Navegación por categorías")
    @Severity(SeverityLevel.NORMAL)
    public void seleccionarCategoria(String category) {
        log.info("🎬 When: seleccionando categoría '{}'", category);
        Allure.step("Seleccionar categoría: " + category, () -> {
            homePage.selectCategory(category);
        });
    }

  @Entonces("debería estar en la página principal de DemoBlaze")
    @Story("Navegación")
    @Severity(SeverityLevel.NORMAL)
    public void deberiaEstarEnPaginaPrincipal() {
        log.info("✅ Then: validando que está en la página principal de DemoBlaze");
        Allure.step("Validar que está en la página principal de DemoBlaze", () -> {
            // Esperar a que la URL contenga "index.html" (redirección al home)
            // Timeout 30s (por si la redirección es lenta)
            WaitUtils.waitForUrlContains("index.html", 30);
            String url = DriverManager.getDriver().getCurrentUrl();
            Assert.assertTrue(url.contains("index.html"),
                    "Se esperaba index.html pero se obtuvo: " + url);
        });
    }


    // ═══════════════════ THEN ═══════════════════

    @Entonces("debería ver un alert con el mensaje {string}")
    @Story("Validación de alert")
    @Severity(SeverityLevel.BLOCKER)
    public void deberiaVerAlertConMensaje(String expectedMessage) {
        log.info("✅ Then: validando alert con mensaje '{}'", expectedMessage);

        String actualMessage = Allure.step("Capturar texto del alert", () -> {
            return AlertUtils.getAlertText();
        });

        Allure.step("Validar mensaje del alert", () -> {
            Assert.assertEquals(actualMessage, expectedMessage,
                    "El mensaje del alert no coincide");
        });
    }

    @Entonces("acepta el alert")
    @Story("Validación de alert")
    @Severity(SeverityLevel.NORMAL)
    public void aceptaElAlert() {
        log.info("✅ Then: aceptando alert");
        Allure.step("Aceptar el alert", () -> AlertUtils.acceptAlert());
    }
}