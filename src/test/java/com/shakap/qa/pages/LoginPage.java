package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = testId("username");
    private static final By PASSWORD = testId("password");
    private static final By LOGIN = testId("login-button");
    private static final By ERROR = testId("login-error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String url) {
        driver.get(url);
        visible(USERNAME);
        return this;
    }

    public LoginPage enterCredentials(String user, String password) {
        type(USERNAME, user);
        type(PASSWORD, password);
        return this;
    }

    public void submit() {
        click(LOGIN);
    }

    public InventoryPage loginAs(String user, String password) {
        enterCredentials(user, password);
        clickAndWaitForUrl(LOGIN, "inventory");
        return new InventoryPage(driver).waitUntilLoaded();
    }

    public String error() {
        return text(ERROR);
    }

    public boolean isLoaded() {
        return isDisplayed(LOGIN);
    }
}
