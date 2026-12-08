package com.shakap.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class InventoryPage extends BasePage {

    private static final By GRID = testId("product-grid");
    private static final By SEARCH = testId("search");
    private static final By SORT = testId("sort");
    private static final By CARD = testId("product-card");
    private static final By NAME = testId("product-name");
    private static final By PRICE = testId("product-price");
    private static final By NO_RESULTS = testId("no-results");
    private static final By WELCOME = testId("welcome");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage waitUntilLoaded() {
        waitForUrlContains("inventory");
        visible(GRID);
        wait.until(d -> !d.findElements(CARD).isEmpty() || !d.findElements(NO_RESULTS).isEmpty());
        return this;
    }

    public Header header() {
        return new Header(driver);
    }

    public String welcomeText() {
        return text(WELCOME);
    }

    public InventoryPage search(String query) {
        type(SEARCH, query);
        // results re-render on every keystroke; wait until the grid reflects the final query
        wait.until(d -> {
            String q = query.trim().toLowerCase();
            List<WebElement> cards = d.findElements(CARD);
            if (cards.isEmpty()) {
                return !d.findElements(NO_RESULTS).isEmpty();
            }
            return cards.stream().allMatch(c -> c.getText().toLowerCase().contains(q));
        });
        return this;
    }

    public InventoryPage sortBy(String visibleText) {
        new Select(visible(SORT)).selectByVisibleText(visibleText);
        return this;
    }

    public List<String> productNames() {
        return all(NAME).stream().map(e -> e.getText().trim()).toList();
    }

    public List<Double> productPrices() {
        return all(PRICE).stream().map(e -> Double.parseDouble(e.getText().trim().replace("$", ""))).toList();
    }

    public boolean noResultsShown() {
        return isDisplayed(NO_RESULTS);
    }

    public String resultCount() {
        return text(testId("result-count"));
    }

    public InventoryPage addToCart(int productId) {
        int before = header().cartCount();
        click(testId("add-" + productId));
        header().waitForCartCount(before + 1);
        return this;
    }

    public InventoryPage removeFromCart(int productId) {
        int before = header().cartCount();
        click(testId("remove-" + productId));
        header().waitForCartCount(before - 1);
        return this;
    }

    public boolean hasRemoveButton(int productId) {
        return isDisplayed(testId("remove-" + productId));
    }
}
