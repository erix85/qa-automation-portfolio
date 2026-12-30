package com.portafolio.steps.demoblaze;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import com.portafolio.models.User;
import com.portafolio.pages.demoblaze.CartPage;
import com.portafolio.pages.demoblaze.HomePage;
import com.portafolio.utils.DriverManager;
import com.portafolio.utils.TestDataReader;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Allure;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import com.portafolio.utils.WaitUtils;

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
        Allure.step("Ir al carrito", () -> {
            WebDriver driver = DriverManager.getDriver();
            if (driver.getCurrentUrl().contains("cart.html")) {
                // En cart.html el enlace "Cart" no tiene id="cartur" (usa onClick="showcart()").
                // Se recarga para obtener datos frescos (p. ej. tras cambiar de ventana).
                log.info("Ya en cart.html: recargando en vez de clickear");
                driver.navigate().refresh();
            } else {
                homePage.clickOnLink("Cart");
            }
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
            WaitUtils.pause(1000);
    }

    @Cuando("hace click en OK del SweetAlert")
    @Story("Confirmar compra")
    @Severity(SeverityLevel.NORMAL)
    public void clickOkSweetAlert() {
        log.info("Click en OK del SweetAlert");
        Allure.step("Click en OK del SweetAlert", () -> {
            cartPage.clickOkConfirmation();
        });
        WaitUtils.pause(1000);
    }

    @Cuando("cierra el modal de Place Order")
    @Story("Confirmar compra")
    @Severity(SeverityLevel.NORMAL)
    public void cerrarModalPlaceOrder() {
        log.info("Cerrando modal de Place Order");
        Allure.step("Cerrar modal de Place Order", () -> {
            cartPage.closeOrderModal();
        });
    }

    @Cuando("cierra el modal de Place Order si está visible")
    @Story("Confirmar compra")
    @Severity(SeverityLevel.NORMAL)
    public void cerrarModalPlaceOrderSiEstaVisible() {
        log.info("Cerrando modal de Place Order si está visible");
        Allure.step("Cerrar modal de Place Order si está visible", () -> {
            if (cartPage.isOrderModalVisible()) {
                cartPage.closeOrderModal();
            }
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

    @Entonces("el carrito debería contener los productos {string}, {string}, {string}")
    @Story("Validacion de multiples productos en carrito")
    @Severity(SeverityLevel.BLOCKER)
    public void validarMultiplesProductosEnCarrito(String product1, String product2, String product3) {
        log.info("Validando que los productos '{}', '{}' y '{}' estan en el carrito",
                product1, product2, product3);
        Allure.step("Validar que los 3 productos estan en el carrito", () -> {
            Assert.assertTrue(cartPage.containsProduct(product1),
                    "El producto '" + product1 + "' no esta en el carrito");
            Assert.assertTrue(cartPage.containsProduct(product2),
                    "El producto '" + product2 + "' no esta en el carrito");
            Assert.assertTrue(cartPage.containsProduct(product3),
                    "El producto '" + product3 + "' no esta en el carrito");
        });
    }

    @Entonces("el carrito debería estar vacío")
    @Story("Validacion de carrito vacio")
    @Severity(SeverityLevel.BLOCKER)
    public void validarCarritoVacio() {
        log.info("Validando que el carrito esta vacio");
        Allure.step("Validar que el carrito esta vacio", () -> {
            Assert.assertTrue(cartPage.isEmpty(),
                    "El carrito no esta vacio: contiene " + cartPage.getProductCount() + " productos");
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