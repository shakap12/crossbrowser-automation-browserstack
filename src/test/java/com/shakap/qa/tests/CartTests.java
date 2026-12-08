package com.shakap.qa.tests;

import com.shakap.qa.pages.CartPage;
import com.shakap.qa.pages.InventoryPage;
import com.shakap.qa.pages.LoginPage;
import org.testng.annotations.Test;

import java.util.List;

import static com.shakap.qa.utils.TestData.BOTTLE;
import static com.shakap.qa.utils.TestData.BOTTLE_NAME;
import static com.shakap.qa.utils.TestData.JACKET;
import static com.shakap.qa.utils.TestData.JACKET_NAME;
import static com.shakap.qa.utils.TestData.PASSWORD;
import static com.shakap.qa.utils.TestData.SHOES;
import static com.shakap.qa.utils.TestData.SHOES_NAME;
import static com.shakap.qa.utils.TestData.USER;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CartTests extends BaseTest {

    private InventoryPage inventory() {
        return new LoginPage(driver()).open(url("/")).loginAs(USER, PASSWORD);
    }

    @Test(groups = {"smoke", "cart"}, description = "Adding a product updates the badge and the cart")
    public void addSingleItem() {
        InventoryPage page = inventory().addToCart(SHOES);
        assertEquals(page.header().cartCount(), 1);
        assertTrue(page.hasRemoveButton(SHOES));
        assertEquals(page.header().openCart().itemNames(), List.of(SHOES_NAME));
    }

    @Test(groups = "cart", description = "Several products can be added")
    public void addMultipleItems() {
        CartPage cart = inventory().addToCart(SHOES).addToCart(JACKET).addToCart(BOTTLE).header().openCart();
        assertEquals(cart.itemCount(), 3);
        assertTrue(cart.itemNames().containsAll(List.of(SHOES_NAME, JACKET_NAME, BOTTLE_NAME)));
        assertEquals(cart.subtotal(), "$243.49");
    }

    @Test(groups = "cart", description = "Remove from the products page")
    public void removeFromProductsPage() {
        InventoryPage page = inventory().addToCart(SHOES).addToCart(JACKET).removeFromCart(SHOES);
        assertEquals(page.header().cartCount(), 1);
        assertFalse(page.hasRemoveButton(SHOES));
    }

    @Test(groups = "cart", description = "Remove from the cart page until empty")
    public void removeFromCartPage() {
        CartPage cart = inventory().addToCart(JACKET).addToCart(BOTTLE).header().openCart();
        cart.remove(JACKET);
        assertEquals(cart.itemNames(), List.of(BOTTLE_NAME));
        cart.remove(BOTTLE);
        assertTrue(cart.isEmpty());
        assertFalse(cart.checkoutEnabled(), "Checkout must be disabled for an empty cart");
    }

    @Test(groups = "cart", description = "Changing quantity updates the subtotal and badge")
    public void updateQuantity() {
        CartPage cart = inventory().addToCart(BOTTLE).header().openCart();
        cart.setQuantity(BOTTLE, 3);
        assertEquals(cart.subtotal(), "$72.00");
        new com.shakap.qa.pages.Header(driver()).waitForCartCount(3);
    }

    @Test(groups = "cart", description = "Cart survives navigation and a page reload")
    public void cartPersistsAcrossNavigation() {
        CartPage cart = inventory().addToCart(SHOES).header().openCart();
        InventoryPage page = cart.continueShopping();
        driver().navigate().refresh();
        page.waitUntilLoaded();
        assertEquals(page.header().cartCount(), 1);
        assertEquals(page.header().openCart().itemNames(), List.of(SHOES_NAME));
    }
}
