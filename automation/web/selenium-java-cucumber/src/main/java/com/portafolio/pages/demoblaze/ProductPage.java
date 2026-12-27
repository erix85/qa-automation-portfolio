package com.portafolio.pages.demoblaze;

import com.portafolio.locators.demoblaze.ProductLocators;
import com.portafolio.pages.BasePage;

/**
 * Page Object para la pagina de detalle de producto de DemoBlaze.
 *
 * <p><b>SUT:</b> DemoBlaze - Flujo de negocio E2E (e-commerce).</p>
 *
 * @author Erick
 */
public class ProductPage extends BasePage {

    public ProductPage() {
        super();
        log.debug("ProductPage (DemoBlaze) instanciada");
    }

    // ═══════════════════ ACCIONES ═══════════════════

    /**
     * Hace click en "Add to cart".
     * Despues de este click, DemoBlaze lanza un alert.
     */
    public void clickAddToCart() {
        log.info("Agregando producto al carrito");
        click(ProductLocators.ADD_TO_CART);
    }

    // ═══════════════════ CONSULTAS ═══════════════════

    public String getProductName() {
        return getText(ProductLocators.PRODUCT_NAME);
    }

    public String getProductPrice() {
        return getText(ProductLocators.PRODUCT_PRICE);
    }

    @Override
    public boolean isPageLoaded() {
        return isDisplayed(ProductLocators.PRODUCT_NAME)
            && isDisplayed(ProductLocators.ADD_TO_CART);
    }
}