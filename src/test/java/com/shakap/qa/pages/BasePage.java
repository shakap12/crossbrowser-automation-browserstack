package com.shakap.qa.pages;

import com.shakap.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Shared helpers for page objects. Every interaction waits explicitly (no Thread.sleep, no implicit waits) - the main
 * thing that keeps the same test stable on Chrome, Firefox and Safari, whose rendering speeds differ.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("timeout.explicit", 10)));
        this.wait.ignoring(StaleElementReferenceException.class);
    }

    /** Locator for the data-test attribute the app exposes for automation. */
    protected static By testId(String id) {
        return By.cssSelector("[data-test='" + id + "']");
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected List<WebElement> all(By by) {
        return driver.findElements(by);
    }

    protected boolean isDisplayed(By by) {
        List<WebElement> els = driver.findElements(by);
        return !els.isEmpty() && els.get(0).isDisplayed();
    }

    /**
     * Click that survives cross-browser quirks: Safari and mobile browsers sometimes report the click as intercepted
     * by a sticky header or an element still animating. We scroll it into view and fall back to a JS click.
     */
    protected void click(By by) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(by));
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            js().executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            js().executeScript("arguments[0].click();", el);
        }
    }

    /**
     * Type into a field. WebElement.clear() does not fire "input" events (so live-search UIs never notice the field
     * was emptied) and Safari sometimes ignores it, so we select-all + backspace with real key presses instead, then
     * check the value really is what we typed.
     */
    protected void type(By by, String text) {
        WebElement el = visible(by);
        el.click();
        if (!el.getAttribute("value").isEmpty()) {
            el.sendKeys(selectAll(), Keys.BACK_SPACE);
        }
        if (!text.isEmpty()) {
            el.sendKeys(text);
        }
        if (!text.equals(el.getAttribute("value"))) {
            js().executeScript("arguments[0].value=arguments[1];"
                    + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));", el, text);
        }
    }

    /** Ctrl+A, or Cmd+A on macOS / iOS. */
    protected CharSequence selectAll() {
        return Keys.chord(isMac() ? Keys.COMMAND : Keys.CONTROL, "a");
    }

    protected String text(By by) {
        return visible(by).getText().trim();
    }

    protected void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    private boolean isMac() {
        Object p = js().executeScript("return navigator.platform || '';");
        String platform = String.valueOf(p).toLowerCase();
        return platform.contains("mac") || platform.contains("iphone") || platform.contains("ipad");
    }
}
