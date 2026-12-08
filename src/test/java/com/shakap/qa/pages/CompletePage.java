package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CompletePage extends BasePage {

    private static final By HEADER = testId("complete-header");
    private static final By ORDER_ID = testId("order-id");

    public CompletePage(WebDriver driver) {
        super(driver);
    }

    public CompletePage waitUntilLoaded() {
        waitForUrlContains("complete");
        visible(HEADER);
        return this;
    }

    public String heading() {
        return text(HEADER);
    }

    public String orderId() {
        return text(ORDER_ID);
    }

    public Header header() {
        return new Header(driver);
    }
}
