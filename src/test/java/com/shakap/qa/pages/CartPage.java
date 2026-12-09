package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import java.util.List;

public class CartPage extends BasePage {

    private static final By BODY = testId("cart-body");
    private static final By ITEM_NAME = testId("cart-item-name");
    private static final By ITEM = testId("cart-item");
    private static final By EMPTY = testId("cart-empty");
    private static final By SUBTOTAL = testId("cart-subtotal");
    private static final By CHECKOUT = testId("checkout");
    private static final By CONTINUE = testId("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        waitForUrlContains("cart");
        visible(BODY);
        return this;
    }

    public List<String> itemNames() {
        return all(ITEM_NAME).stream().map(e -> e.getText().trim()).toList();
    }

    public int itemCount() {
        return all(ITEM).size();
    }

    public boolean isEmpty() {
        return isDisplayed(EMPTY);
    }

    public String subtotal() {
        return text(SUBTOTAL);
    }

    public CartPage remove(int productId) {
        int before = itemCount();
        click(testId("cart-remove-" + productId));
        wait.until(d -> itemCount() == before - 1);
        return this;
    }

    /**
     * Sets a quantity. The cart table re-renders on "change", so the old element must not be used after the change
     * fires (stale element). Browsers differ here: Safari fires "change" on number inputs only on blur, and Firefox
     * does not always select the number input's text with Ctrl+A, so the typed digit is appended or the value is left
     * unchanged. So: type, check the value, fix it if needed, TAB to blur, and if the page still has not reacted,
     * fire "change" ourselves.
     */
    public CartPage setQuantity(int productId, int qty) {
        By qtyField = testId("qty-" + productId);
        String before = subtotal();
        String value = String.valueOf(qty);

        WebElement field = visible(qtyField);
        field.click();
        field.sendKeys(selectAll(), Keys.BACK_SPACE);
        field.sendKeys(value);
        if (!value.equals(field.getAttribute("value"))) {
            js().executeScript("arguments[0].value = arguments[1];", field, value);
        }
        field.sendKeys(Keys.TAB);

        try {
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> !subtotal().equals(before));
        } catch (TimeoutException notYet) {
            WebElement current = visible(qtyField);
            js().executeScript("arguments[0].value = arguments[1];"
                    + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", current, value);
            wait.until(d -> !subtotal().equals(before));
        }
        return this;
    }

    public boolean checkoutEnabled() {
        return visible(CHECKOUT).isEnabled();
    }

    public CheckoutPage checkout() {
        clickAndWaitForUrl(CHECKOUT, "checkout");
        return new CheckoutPage(driver).waitUntilLoaded();
    }

    public InventoryPage continueShopping() {
        clickAndWaitForUrl(CONTINUE, "inventory");
        return new InventoryPage(driver).waitUntilLoaded();
    }
}
