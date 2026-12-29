package com.portafolio.pages.demoblaze;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.WebElement;

import com.portafolio.locators.demoblaze.CartLocators;
import com.portafolio.models.User;
import com.portafolio.pages.BasePage;
import com.portafolio.utils.ConfigReader;
import com.portafolio.utils.WaitUtils;

/**
 * Page Object para la pagina del carrito de DemoBlaze.
 *
 * <p><b>SUT:</b> DemoBlaze - Flujo de negocio E2E (e-commerce).</p>
 *
 * @author Erick
 */
public class CartPage extends BasePage {

    public CartPage() {
        super();
        log.debug("CartPage (DemoBlaze) instanciada");
    }

    // ═══════════════════ NAVEGACION ═══════════════════

    public void navigateTo() {
        String url = ConfigReader.getSiteUrl(
                ConfigReader.SITE_DEMOBLAZE, "cart.path");
        navigateTo(url);
        WaitUtils.waitForVisibility(CartLocators.PLACE_ORDER_BTN);
    }

    // ═══════════════════ CONSULTAS DEL CARRITO ═══════════════════

    public int getProductCount() {
        // 1. Esperar a que la tabla del carrito sea visible (la página cargó)
        WaitUtils.waitForVisibility(CartLocators.CART_TABLE);

        // 2. Esperar a que las filas se estabilicen (AJAX del carrito)
        // Toleramos el caso de carrito vacío: si tras 3s no hay filas, devolvemos 0.
        int countAnterior = -1;
        int countActual = -1;
        long deadline = System.currentTimeMillis() + 3000;

        while (System.currentTimeMillis() < deadline) {
            countActual = countElements(CartLocators.CART_ROWS);
            if (countActual == countAnterior && countActual > 0) {
                log.debug("🛒 Carrito con {} productos (estabilizado)", countActual);
                return countActual;
            }
            countAnterior = countActual;
            WaitUtils.pause(200);
        }

        log.debug("🛒 Carrito con {} productos (timeout de estabilización, se devuelve el último conteo)", countActual);
        return countActual;
    }

    public List<String> getProductNames() {
        List<WebElement> elements = driver.findElements(CartLocators.PRODUCT_NAMES);
        return elements.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public boolean containsProduct(String productName) {
        return getProductNames().contains(productName);
    }

    /**
     * Verifica que el carrito esté vacío (0 productos).
     *
     * <p>Usa {@link #getProductCount()} que ya espera a que la tabla se
     * estabilice. Si el conteo es 0, el carrito está vacío.</p>
     */
    public boolean isEmpty() {
        return getProductCount() == 0;
    }

    public String getTotal() {
        return getText(CartLocators.TOTAL_LABEL);
    }

    public boolean isOrderModalVisible() {
        return isDisplayed(CartLocators.ORDER_MODAL);
    }

    // ═══════════════════ ACCIONES DEL CARRITO ═══════════════════

    /**
     * Elimina el primer producto del carrito.
     *
     * <p>DemoBlaze recarga la tabla al eliminar, por eso se espera
     * un tiempo antes de retornar.</p>
     */
    public void deleteFirstProduct() {
        log.info("Eliminando primer producto del carrito");
        List<WebElement> deleteLinks = driver.findElements(CartLocators.DELETE_LINKS);
        if (deleteLinks.isEmpty()) {
            throw new IllegalStateException("No hay productos en el carrito para eliminar");
        }
        deleteLinks.get(0).click();
        // DemoBlaze recarga la tabla tras eliminar; esperar brevemente
        WaitUtils.pause(1500);
    }

    public void clickPlaceOrder() {
        log.info("Abriendo modal de Place Order");
        click(CartLocators.PLACE_ORDER_BTN);
        WaitUtils.waitForVisibility(CartLocators.ORDER_MODAL);
    }

    /**
     * Cierra el modal de Place Order (click en "Close").
     *
     * <p>Útil después de cerrar el SweetAlert de confirmación, porque
     * DemoBlaze no cierra el modal automáticamente.</p>
     */
    public void closeOrderModal() {
    log.info("Cerrando modal de Place Order (si está visible)");
    // Esperar a que el modal se cierre automáticamente (timeout 5s)
    try {
        WaitUtils.waitForInvisibility(CartLocators.ORDER_MODAL);
        log.info("Modal de Place Order se cerró automáticamente");
    } catch (Exception e) {
        // Si no se cerró automáticamente, cerrarlo manualmente
        log.warn("Modal de Place Order no se cerró automáticamente; cerrando manualmente");
        click(CartLocators.CLOSE_ORDER_MODAL_BTN);
    }
}

    // ═══════════════════ FORMULARIO DEL ORDER ═══════════════════

    /**
     * Llena el formulario de compra con los datos de un User.
     *
     * <p>Los campos {@code purchaseName}, {@code purchaseCountry}, etc.
     * deben estar presentes en el {@link User}.</p>
     *
     * @param user usuario con datos de compra
     */
    public void fillOrderForm(User user) {
        log.info("Llenando formulario de compra con datos de: {}", user.getUsername());
        type(CartLocators.NAME_FIELD, user.getPurchaseName());
        type(CartLocators.COUNTRY_FIELD, user.getPurchaseCountry());
        type(CartLocators.CITY_FIELD, user.getPurchaseCity());
        type(CartLocators.CREDIT_CARD_FIELD, user.getPurchaseCard());
        type(CartLocators.MONTH_FIELD, user.getPurchaseMonth());
        type(CartLocators.YEAR_FIELD, user.getPurchaseYear());
    }

    public void clickPurchase() {
        log.info("Confirmando compra");
        click(CartLocators.PURCHASE_BTN);
    }

    // ═══════════════════ CONFIRMACION ═══════════════════

    public String getConfirmationTitle() {
        return getText(CartLocators.CONFIRMATION_TITLE);
    }

    public String getConfirmationText() {
        return getText(CartLocators.CONFIRMATION_TEXT);
    }

    public void clickOkConfirmation() {
        click(CartLocators.OK_BUTTON);
    }

    // ═══════════════════ IMPLEMENTACION DE BasePage ═══════════════════

    @Override
    public boolean isPageLoaded() {
        return isDisplayed(CartLocators.PLACE_ORDER_BTN);
    }
}