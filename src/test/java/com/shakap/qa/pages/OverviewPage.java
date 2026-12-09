package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OverviewPage extends BasePage {

    private static final By SHIP_TO = testId("ship-to");
    private static final By SUBTOTAL = testId("subtotal");
    private static final By TAX = testId("tax");
    private static final By TOTAL = testId("total");
    private static final By ITEM = testId("summary-item");
    private static final By FINISH = testId("finish");

    public OverviewPage(WebDriver driver) {
        super(driver);
    }

    public OverviewPage waitUntilLoaded() {
        waitForUrlContains("overview");
        visible(TOTAL);
        return this;
    }

    public String shipTo() {
        return text(SHIP_TO);
    }

    public double subtotal() {
        return money(SUBTOTAL);
    }

    public double tax() {
        return money(TAX);
    }

    public double total() {
        return money(TOTAL);
    }

    public int itemCount() {
        return all(ITEM).size();
    }

    public CompletePage placeOrder() {
        clickAndWaitForUrl(FINISH, "complete");
        return new CompletePage(driver).waitUntilLoaded();
    }

    private double money(By by) {
        return Double.parseDouble(text(by).replace("$", ""));
    }
}
