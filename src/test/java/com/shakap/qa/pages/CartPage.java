package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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
     * Sets quantity in one key sequence: select-all, type, TAB. The table re-renders on "change", so the element must
     * not be touched again after the TAB (that would be a stale element). TAB also matters for Safari, which fires
     * "change" on number inputs only on blur.
     */
    public CartPage setQuantity(int productId, int qty) {
        String before = subtotal();
        WebElement field = visible(testId("qty-" + productId));
        field.click();
        field.sendKeys(selectAll(), String.valueOf(qty), Keys.TAB);
        wait.until(d -> !subtotal().equals(before));
        return this;
    }

    public boolean checkoutEnabled() {
        return visible(CHECKOUT).isEnabled();
    }

    public CheckoutPage checkout() {
        click(CHECKOUT);
        return new CheckoutPage(driver).waitUntilLoaded();
    }

    public InventoryPage continueShopping() {
        click(CONTINUE);
        return new InventoryPage(driver).waitUntilLoaded();
    }
}
