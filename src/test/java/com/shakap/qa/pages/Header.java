package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Top navigation shared by every logged-in page. */
public class Header extends BasePage {

    private static final By BADGE = testId("cart-badge");
    private static final By CART = testId("nav-cart");
    private static final By LOGOUT = testId("logout");

    public Header(WebDriver driver) {
        super(driver);
    }

    /** Number on the cart badge; 0 when the badge is hidden. */
    public int cartCount() {
        if (!isDisplayed(BADGE)) {
            return 0;
        }
        return Integer.parseInt(driver.findElement(BADGE).getText().trim());
    }

    public void waitForCartCount(int expected) {
        wait.until(d -> cartCount() == expected);
    }

    public CartPage openCart() {
        clickAndWaitForUrl(CART, "cart");
        return new CartPage(driver).waitUntilLoaded();
    }

    public LoginPage logout() {
        click(LOGOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("login-button")));
        return new LoginPage(driver);
    }
}
