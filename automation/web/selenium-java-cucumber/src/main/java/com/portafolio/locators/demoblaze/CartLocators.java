package com.portafolio.locators.demoblaze;

import org.openqa.selenium.By;

/**
 * Locators de la pagina del carrito de DemoBlaze.
 *
 * @author Erick
 */
public final class CartLocators {

    private CartLocators() {
        // Clase de constantes, no instanciable
    }

    // ═══════════════════ TABLA DEL CARRITO ═══════════════════
    public static final By CART_TABLE = By.id("tbodyid");
    public static final By CART_ROWS       = By.cssSelector("#tbodyid tr");
    public static final By PRODUCT_NAMES   = By.cssSelector("#tbodyid tr td:nth-child(2)");
    public static final By PRODUCT_PRICES  = By.cssSelector("#tbodyid tr td:nth-child(3)");
    public static final By DELETE_LINKS    = By.linkText("Delete");
    public static final By TOTAL_LABEL     = By.id("totalp");

    // ═══════════════════ PLACE ORDER ═══════════════════
    public static final By PLACE_ORDER_BTN = By.cssSelector("button[data-target='#orderModal']");
    public static final By ORDER_MODAL     = By.id("orderModal");
    public static final By CLOSE_ORDER_MODAL_BTN     = By.xpath("//div[@id='orderModal']//button[text()='Close']");

    // ═══════════════════ FORMULARIO DEL ORDER ═══════════════════
    public static final By NAME_FIELD        = By.id("name");
    public static final By COUNTRY_FIELD     = By.id("country");
    public static final By CITY_FIELD        = By.id("city");
    public static final By CREDIT_CARD_FIELD = By.id("card");
    public static final By MONTH_FIELD       = By.id("month");
    public static final By YEAR_FIELD        = By.id("year");
    public static final By PURCHASE_BTN      = By.xpath("//button[text()='Purchase']");

    // ═══════════════════ CONFIRMACION ═══════════════════
    public static final By CONFIRMATION_TITLE = By.cssSelector(".sweet-alert h2");
    public static final By CONFIRMATION_TEXT  = By.cssSelector(".sweet-alert p");
    public static final By OK_BUTTON          = By.cssSelector(".confirm");
}