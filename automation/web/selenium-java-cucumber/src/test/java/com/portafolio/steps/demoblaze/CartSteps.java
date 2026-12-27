package com.portafolio.steps.demoblaze;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.portafolio.models.User;
import com.portafolio.pages.demoblaze.CartPage;
import com.portafolio.pages.demoblaze.HomePage;
import com.portafolio.utils.TestDataReader;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Allure;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

/**
 * Step Definitions especificos del carrito de compras en DemoBlaze.
 *
 * @author Erick
 */
public class CartSteps {

    private static final Logger log = LoggerFactory.getLogger(CartSteps.class);

    private final HomePage homePage = new HomePage();
    private final CartPage cartPage = new CartPage();

    // ═══════════════════ WHEN ═══════════════════

    @Cuando("va al carrito")
    @Story("Navegacion al carrito")
    @Severity(SeverityLevel.NORMAL)
    public void irAlCarrito() {
        log.info("Navegando al carrito");
        Allure.step("Click en Cart", () -> {
            homePage.clickOnLink("Cart");
        });
    }

    @Cuando("elimina el primer producto del carrito")
    @Story("Eliminar producto")
    @Severity(SeverityLevel.CRITICAL)
    public void eliminarPrimerProducto() {
        log.info("Eliminando primer producto del carrito");
        Allure.step("Click en Delete del primer producto", () -> {
            cartPage.deleteFirstProduct();
        });
    }

    @Cuando("hace click en Place Order")
    @Story("Iniciar checkout")
    @Severity(SeverityLevel.CRITICAL)
    public void clickPlaceOrder() {
        log.info("Abriendo modal de Place Order");
        Allure.step("Click en Place Order", () -> {
            cartPage.clickPlaceOrder();
        });
    }

    @Cuando("completa el formulario de compra con datos de {string}")
    @Story("Llenar formulario de compra")
    @Severity(SeverityLevel.CRITICAL)
    public void completarFormularioCompra(String userKey) {
        log.info("Completando formulario con datos de usuario: '{}'", userKey);

        User user = TestDataReader.getUser(userKey);

        Allure.addAttachment(
                "Datos de compra",
                "application/json",
                "name: " + user.getPurchaseName() + ", city: " + user.getPurchaseCity(),
                ".txt");

        Allure.step("Llenar formulario con datos validos", () -> {
            cartPage.fillOrderForm(user);
        });
    }

    @Cuando("confirma la compra")
    @Story("Confirmar compra")
    @Severity(SeverityLevel.CRITICAL)
    public void confirmarCompra() {
        log.info("Confirmando compra");
        Allure.step("Click en Purchase", () -> {
            cartPage.clickPurchase();
        });
    }

    // ═══════════════════ THEN ═══════════════════

    @Entonces("el carrito deberia mostrar {int} productos")
    @Story("Validacion de contador")
    @Severity(SeverityLevel.BLOCKER)
    public void validarContadorCarrito(int expectedCount) {
        log.info("Validando que el carrito tiene {} productos", expectedCount);
        int actualCount = cartPage.getProductCount();
        Allure.step("Validar contador del carrito", () -> {
            Assert.assertEquals(actualCount, expectedCount,
                    "Se esperaban " + expectedCount + " productos pero se encontraron " + actualCount);
        });
    }

    @Entonces("el carrito deberia contener el producto {string}")
    @Story("Validacion de producto en carrito")
    @Severity(SeverityLevel.BLOCKER)
    public void validarProductoEnCarrito(String productName) {
        log.info("Validando que el producto '{}' esta en el carrito", productName);
        boolean contains = cartPage.containsProduct(productName);
        Allure.step("Validar producto en carrito", () -> {
            Assert.assertTrue(contains,
                    "El producto '" + productName + "' no esta en el carrito");
        });
    }

    @Entonces("deberia ver el mensaje de confirmacion {string}")
    @Story("Validacion de confirmacion")
    @Severity(SeverityLevel.BLOCKER)
    public void validarMensajeConfirmacion(String expectedTitle) {
        log.info("Validando mensaje de confirmacion '{}'", expectedTitle);
        String actualTitle = cartPage.getConfirmationTitle();
        Allure.step("Validar titulo de confirmacion", () -> {
            Assert.assertEquals(actualTitle, expectedTitle,
                    "Se esperaba: '" + expectedTitle + "' pero se obtuvo: '" + actualTitle + "'");
        });
    }
}