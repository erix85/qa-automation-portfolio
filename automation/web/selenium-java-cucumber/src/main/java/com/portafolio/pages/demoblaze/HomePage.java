package com.portafolio.pages.demoblaze;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.portafolio.locators.demoblaze.HomeLocators;
import com.portafolio.pages.BasePage;
import com.portafolio.utils.ConfigReader;
import com.portafolio.utils.WaitUtils;
import java.util.List;

/**
 * Page Object para la pagina principal de DemoBlaze.
 *
 * <p><b>SUT:</b> DemoBlaze - Flujo de negocio E2E (e-commerce).</p>
 *
 * <p>Modela la navbar, el catalogo y las categorias. Es la base de
 * practicamente todos los flujos de la tienda.</p>
 *
 * <p><b>Nota sobre login:</b> el metodo {@link #getWelcomeMessage()}
 * espera a que el mensaje de bienvenida sea visible antes de leerlo,
 * evitando race conditions despues del login.</p>
 *
 * @author Erick
 */
public class HomePage extends BasePage {

    public HomePage() {
        super();
        log.debug("HomePage (DemoBlaze) instanciada");
    }

    // ═══════════════════ NAVEGACION ═══════════════════

    /**
     * Navega a la pagina principal de DemoBlaze.
     *
     * <p>Usa la URL construida desde {@code demoblaze.base.url} +
     * {@code demoblaze.home.path} en {@code qa.properties}.</p>
     */
    public void navigateTo() {
        String url = ConfigReader.getSiteUrl(
                ConfigReader.SITE_DEMOBLAZE, "home.path");
        navigateTo(url);
        waitForLoad();
    }

    /**
     * Hace click en un enlace de la barra de navegacion.
     *
     * @param linkText "Sign up", "Log in", "Cart" o "Log out"
     */
    public void clickOnLink(String linkText) {
        log.info("Click en enlace: '{}'", linkText);
        By locator = switch (linkText.toLowerCase()) {
            case "sign up" -> HomeLocators.SIGNUP_LINK;
            case "log in"  -> HomeLocators.LOGIN_LINK;
            case "cart"    -> HomeLocators.CART_LINK;
            case "log out" -> HomeLocators.LOGOUT_LINK;
            default -> throw new IllegalArgumentException(
                    "Enlace no soportado: " + linkText);
        };

        // ─── DEBUG: estado del elemento antes del click ───
        try {
            List<WebElement> elements = driver.findElements(locator);
            log.debug("🔍 DEBUG clickOnLink '{}': {} elementos encontrados para {}",
                    linkText, elements.size(), locator);
            if (!elements.isEmpty()) {
                WebElement el = elements.get(0);
                log.debug("🔍 DEBUG: displayed={}, enabled={}, text='{}', tag='{}'",
                        el.isDisplayed(), el.isEnabled(), el.getText(), el.getTagName());
            }
            log.debug("🔍 DEBUG: URL actual = {}", driver.getCurrentUrl());
            log.debug("🔍 DEBUG: título actual = {}", driver.getTitle());
            log.debug("🔍 DEBUG: window handle actual = {}", driver.getWindowHandle());
            log.debug("🔍 DEBUG: window handles abiertos = {}", driver.getWindowHandles());
        } catch (Exception e) {
            log.warn("⚠️ DEBUG: error inspeccionando elemento: {}", e.getMessage());
        }
    // ─── FIN DEBUG ───

    click(locator);
}

    /**
     * Selecciona una categoria del menu lateral.
     *
     * @param category "Phones", "Laptops" o "Monitors"
     */
    public void selectCategory(String category) {
        log.info("Seleccionando categoria: '{}'", category);
        By locator = switch (category.toLowerCase()) {
            case "phones"   -> HomeLocators.CATEGORY_PHONES;
            case "laptops"  -> HomeLocators.CATEGORY_LAPTOPS;
            case "monitors" -> HomeLocators.CATEGORY_MONITORS;
            default -> throw new IllegalArgumentException(
                    "Categoria no soportada: " + category);
        };
        click(locator);
    }

    // ═══════════════════ CONSULTAS ═══════════════════

    /**
     * Devuelve el nombre del usuario logueado que muestra la navbar,
     * o cadena vacia si no hay sesion activa.
     *
     * <p>Espera a que el mensaje sea visible tras el login.</p>
     */
    public String getWelcomeMessage() {
        if (!isDisplayed(HomeLocators.WELCOME_USER)) {
            return "";
        }
        WaitUtils.waitForVisibility(HomeLocators.WELCOME_USER);
        return getText(HomeLocators.WELCOME_USER);
    }

    /**
     * Verifica si hay un usuario logueado consultando el mensaje de bienvenida.
     */
    public boolean isUserLoggedIn() {
        return isDisplayed(HomeLocators.WELCOME_USER)
            && getWelcomeMessage().contains("Welcome");
    }

    /**
     * Espera a que el mensaje de bienvenida aparezca en la navbar.
     *
     * <p>Util despues del login para asegurar que la sesion se establecio.</p>
     */
    public boolean waitForUserToBeLoggedIn() {
        try {
            WaitUtils.waitForVisibility(HomeLocators.WELCOME_USER);
            return true;
        } catch (Exception e) {
            log.warn("No se detecto el mensaje de bienvenida");
            return false;
        }
    }

    public List<String> getProductTitles() {
        List<WebElement> elements = driver.findElements(HomeLocators.PRODUCT_TITLES);
        return elements.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public int getProductCount() {
        return countElements(HomeLocators.PRODUCT_CARDS);
    }

    public boolean isProductListed(String productName) {
        return getProductTitles().contains(productName);
    }

    /**
     * Verifica que la grilla de productos esté visible.
     *
     * <p>Útil después de seleccionar una categoría para confirmar que
     * los productos de esa categoría se cargaron.</p>
     */
    public boolean isProductGridVisible() {
        return isDisplayed(HomeLocators.PRODUCT_TITLES);
    }

    // ═══════════════════ IMPLEMENTACION DE BasePage ═══════════════════

    @Override
    public boolean isPageLoaded() {
        return isDisplayed(HomeLocators.LOGO)
            && isDisplayed(HomeLocators.PRODUCT_TITLES);
    }

    private void waitForLoad() {
        if (!isPageLoaded()) {
            throw new IllegalStateException(
                    "La pagina principal de DemoBlaze no cargo correctamente");
        }
        log.info("Pagina principal de DemoBlaze cargada");
    }

        /**
        *  Hace click en un producto del catalogo por su nombre.
        *
        * @param productName nombre exacto del producto (ej. "Samsung galaxy s6")
        */
public void clickOnProduct(String productName) {
    log.info("Click en producto: '{}'", productName);
    org.openqa.selenium.By locator = org.openqa.selenium.By.linkText(productName);
    click(locator);
}
}