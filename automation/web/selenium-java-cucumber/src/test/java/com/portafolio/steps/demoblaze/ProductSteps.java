package com.portafolio.steps.demoblaze;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.portafolio.pages.demoblaze.HomePage;
import com.portafolio.pages.demoblaze.ProductPage;
import com.portafolio.utils.AlertUtils;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Allure;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

/**
 * Step Definitions especificos del flujo de productos en DemoBlaze.
 *
 * @author Erick
 */
public class ProductSteps {

    private static final Logger log = LoggerFactory.getLogger(ProductSteps.class);

    private final HomePage homePage = new HomePage();
    private final ProductPage productPage = new ProductPage();

    // ═══════════════════ WHEN ═══════════════════

    @Cuando("selecciona el producto {string}")
    @Story("Navegacion a producto")
    @Severity(SeverityLevel.NORMAL)
    public void seleccionarProducto(String productName) {
        log.info("Seleccionando producto: '{}'", productName);
        Allure.step("Click en producto: " + productName, () -> {
            homePage.clickOnProduct(productName);
        });
    }

    @Cuando("agrega el producto al carrito")
    @Story("Agregar al carrito")
    @Severity(SeverityLevel.CRITICAL)
    public void agregarProductoAlCarrito() {
        log.info("Agregando producto al carrito");
        Allure.step("Click en Add to cart", () -> {
            productPage.clickAddToCart();
        });
        Allure.step("Aceptar alert de confirmacion", () -> {
            AlertUtils.getAlertText();
            AlertUtils.acceptAlert();
        });
    }

    @Cuando("vuelve a la pagina principal")
    @Story("Navegacion")
    @Severity(SeverityLevel.NORMAL)
    public void volverPaginaPrincipal() {
        log.info("Volviendo a la pagina principal");
        Allure.step("Navegar a Home", () -> {
            homePage.navigateTo();
        });
    }

    // ═══════════════════ THEN ═══════════════════

    @Entonces("deberia ver el producto {string} en el detalle")
    @Story("Validacion de producto")
    @Severity(SeverityLevel.NORMAL)
    public void validarProductoEnDetalle(String expectedName) {
        log.info("Validando que el producto '{}' esta en el detalle", expectedName);
        String actualName = productPage.getProductName();
        Allure.step("Validar nombre del producto", () -> {
            Assert.assertTrue(
                    actualName.contains(expectedName),
                    "Se esperaba: '" + expectedName + "' pero se obtuvo: '" + actualName + "'");
        });
    }
}