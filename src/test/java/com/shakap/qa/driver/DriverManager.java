package com.shakap.qa.driver;

import org.openqa.selenium.WebDriver;

/** Holds one WebDriver per test thread so tests can run in parallel safely. */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserTarget> TARGET = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver driver() {
        WebDriver d = DRIVER.get();
        if (d == null) {
            throw new IllegalStateException("No WebDriver for this thread - was BaseTest.setUp run?");
        }
        return d;
    }

    public static BrowserTarget target() {
        return TARGET.get();
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    static void set(WebDriver driver, BrowserTarget target) {
        DRIVER.set(driver);
        TARGET.set(target);
    }

    public static void quit() {
        WebDriver d = DRIVER.get();
        DRIVER.remove();
        TARGET.remove();
        if (d != null) {
            try {
                d.quit();
            } catch (Exception ignored) {
                // session may already be gone (timeout on the grid); nothing else to clean up
            }
        }
    }

    public static void start(BrowserTarget target, String sessionName) {
        set(DriverFactory.create(target, sessionName), target);
    }
}
