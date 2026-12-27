package com.portafolio.locators.demoblaze;

import org.openqa.selenium.By;

/**
 * Locators de la pagina de detalle de producto de DemoBlaze.
 *
 * @author Erick
 */
public final class ProductLocators {

    private ProductLocators() {
        // Clase de constantes, no instanciable
    }

    // ═══════════════════ DETALLE DEL PRODUCTO ═══════════════════
    public static final By PRODUCT_NAME  = By.className("name");
    public static final By PRODUCT_PRICE = By.className("price-container");
    public static final By ADD_TO_CART   = By.linkText("Add to cart");
}