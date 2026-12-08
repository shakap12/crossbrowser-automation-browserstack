package com.shakap.qa.tests;

import com.shakap.qa.pages.InventoryPage;
import com.shakap.qa.pages.LoginPage;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.shakap.qa.utils.TestData.PASSWORD;
import static com.shakap.qa.utils.TestData.USER;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class SearchTests extends BaseTest {

    private InventoryPage inventory() {
        return new LoginPage(driver()).open(url("/")).loginAs(USER, PASSWORD);
    }

    @Test(groups = {"smoke", "search"}, description = "Search by part of a product name")
    public void searchByName() {
        InventoryPage page = inventory().search("jacket");
        assertEquals(page.productNames(), List.of("Waterproof Jacket"));
        assertEquals(page.resultCount(), "1 product");
    }

    @Test(groups = "search", description = "Search matches the category as well as the name")
    public void searchByCategory() {
        InventoryPage page = inventory().search("Apparel");
        assertEquals(page.productNames().size(), 3);
    }

    @Test(groups = "search", description = "Search ignores letter case")
    public void searchIsCaseInsensitive() {
        InventoryPage page = inventory();
        List<String> lower = page.search("bottle").productNames();
        List<String> upper = page.search("BOTTLE").productNames();
        assertEquals(upper, lower);
        assertFalse(upper.isEmpty());
    }

    @Test(groups = "search", description = "No match shows an empty-state message")
    public void searchWithNoResults() {
        InventoryPage page = inventory().search("snowboard");
        assertTrue(page.noResultsShown());
        assertEquals(page.resultCount(), "0 products");
    }

    @Test(groups = "search", description = "Clearing the search shows every product again")
    public void clearingSearchRestoresAll() {
        InventoryPage page = inventory().search("socks");
        assertEquals(page.productNames().size(), 1);
        assertEquals(page.search("").productNames().size(), 8);
    }

    @Test(groups = "search", description = "Sort by price, low to high")
    public void sortByPriceLowToHigh() {
        List<Double> prices = inventory().sortBy("Price (low to high)").productPrices();
        List<Double> sorted = new ArrayList<>(prices);
        sorted.sort(Comparator.naturalOrder());
        assertEquals(prices, sorted);
    }

    @Test(groups = "search", description = "Sort by name, Z to A")
    public void sortByNameZtoA() {
        List<String> names = inventory().sortBy("Name (Z to A)").productNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(Comparator.reverseOrder());
        assertEquals(names, sorted);
        assertEquals(names.get(0), "Waterproof Jacket");
    }
}
