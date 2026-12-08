package com.shakap.qa.tests;

import com.shakap.qa.pages.CheckoutPage;
import com.shakap.qa.pages.CompletePage;
import com.shakap.qa.pages.LoginPage;
import com.shakap.qa.pages.OverviewPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.shakap.qa.utils.TestData.BOTTLE;
import static com.shakap.qa.utils.TestData.JACKET;
import static com.shakap.qa.utils.TestData.PASSWORD;
import static com.shakap.qa.utils.TestData.SHOES;
import static com.shakap.qa.utils.TestData.TAX_RATE;
import static com.shakap.qa.utils.TestData.USER;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CheckoutTests extends BaseTest {

    private CheckoutPage checkoutWith(int... products) {
        var page = new LoginPage(driver()).open(url("/")).loginAs(USER, PASSWORD);
        for (int p : products) {
            page.addToCart(p);
        }
        return page.header().openCart().checkout();
    }

    @Test(groups = {"smoke", "checkout"}, description = "Full purchase: login, add, checkout, totals, confirmation")
    public void completePurchaseEndToEnd() {
        OverviewPage overview = checkoutWith(SHOES, JACKET).fill("Asha", "Verma", "226010").continueToOverview();
        assertEquals(overview.shipTo(), "Asha Verma, 226010");
        assertEquals(overview.itemCount(), 2);
        assertEquals(overview.subtotal(), 219.49, 0.001);
        assertEquals(overview.tax(), Math.round(219.49 * TAX_RATE * 100) / 100.0, 0.001);
        assertEquals(overview.total(), overview.subtotal() + overview.tax(), 0.001);

        CompletePage done = overview.placeOrder();
        assertEquals(done.heading(), "Thank you for your order!");
        assertTrue(done.orderId().startsWith("DS-"), done.orderId());
        assertEquals(done.header().cartCount(), 0, "Cart must be empty after the order");
    }

    @DataProvider(name = "missingFields")
    public Object[][] missingFields() {
        return new Object[][]{
                {"", "Verma", "226010", "First name is required."},
                {"Asha", "", "226010", "Last name is required."},
                {"Asha", "Verma", "", "Postal code is required."},
                {"Asha", "Verma", "!!", "Postal code is invalid."},
        };
    }

    @Test(groups = "checkout", dataProvider = "missingFields",
            description = "Each required field is validated with its own message")
    public void checkoutFormValidation(String first, String last, String zip, String expectedError) {
        CheckoutPage page = checkoutWith(BOTTLE).fill(first, last, zip).continueExpectingError();
        assertEquals(page.error(), expectedError);
    }

    @Test(groups = "checkout", description = "Cancel on the information step returns to the cart, items intact")
    public void cancelReturnsToCart() {
        var cart = checkoutWith(BOTTLE).cancel();
        assertEquals(cart.itemCount(), 1);
    }

    @Test(groups = "checkout", description = "Checkout page with an empty cart sends the user back to the cart")
    public void emptyCartCannotCheckout() {
        new LoginPage(driver()).open(url("/")).loginAs(USER, PASSWORD);
        driver().get(url("/checkout.html"));
        var cart = new com.shakap.qa.pages.CartPage(driver()).waitUntilLoaded();
        assertTrue(cart.isEmpty());
    }
}
