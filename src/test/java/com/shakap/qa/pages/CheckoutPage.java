package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutPage extends BasePage {

    private static final By FIRST = testId("first-name");
    private static final By LAST = testId("last-name");
    private static final By ZIP = testId("postal-code");
    private static final By CONTINUE = testId("continue");
    private static final By CANCEL = testId("cancel");
    private static final By ERROR = testId("checkout-error");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage waitUntilLoaded() {
        waitForUrlContains("checkout");
        visible(FIRST);
        return this;
    }

    public CheckoutPage fill(String first, String last, String zip) {
        type(FIRST, first);
        type(LAST, last);
        type(ZIP, zip);
        return this;
    }

    public OverviewPage continueToOverview() {
        clickAndWaitForUrl(CONTINUE, "overview");
        return new OverviewPage(driver).waitUntilLoaded();
    }

    public CheckoutPage continueExpectingError() {
        click(CONTINUE);
        visible(ERROR);
        return this;
    }

    public String error() {
        return text(ERROR);
    }

    public CartPage cancel() {
        clickAndWaitForUrl(CANCEL, "cart");
        return new CartPage(driver).waitUntilLoaded();
    }
}
