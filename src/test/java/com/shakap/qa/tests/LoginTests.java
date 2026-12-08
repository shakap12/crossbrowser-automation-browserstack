package com.shakap.qa.tests;

import com.shakap.qa.pages.InventoryPage;
import com.shakap.qa.pages.LoginPage;
import org.testng.annotations.Test;

import static com.shakap.qa.utils.TestData.LOCKED_USER;
import static com.shakap.qa.utils.TestData.PASSWORD;
import static com.shakap.qa.utils.TestData.USER;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginTests extends BaseTest {

    private LoginPage loginPage() {
        return new LoginPage(driver()).open(url("/"));
    }

    @Test(groups = {"smoke", "login"}, description = "Valid user lands on the products page")
    public void validUserCanLogIn() {
        InventoryPage inventory = loginPage().loginAs(USER, PASSWORD);
        assertEquals(inventory.welcomeText(), "Welcome, demo_user");
        assertEquals(inventory.productNames().size(), 8);
    }

    @Test(groups = "login", description = "Locked account is refused with a clear message")
    public void lockedUserIsRejected() {
        LoginPage page = loginPage().enterCredentials(LOCKED_USER, PASSWORD);
        page.submit();
        assertTrue(page.error().contains("locked"), page.error());
    }

    @Test(groups = "login", description = "Wrong password shows an error and stays on the login page")
    public void wrongPasswordShowsError() {
        LoginPage page = loginPage().enterCredentials(USER, "wrong-password");
        page.submit();
        assertEquals(page.error(), "Username and password do not match any user.");
        assertTrue(page.isLoaded());
    }

    @Test(groups = "login", description = "Username is required")
    public void emptyUsernameShowsError() {
        LoginPage page = loginPage().enterCredentials("", PASSWORD);
        page.submit();
        assertEquals(page.error(), "Username is required.");
    }

    @Test(groups = "login", description = "Password is required")
    public void emptyPasswordShowsError() {
        LoginPage page = loginPage().enterCredentials(USER, "");
        page.submit();
        assertEquals(page.error(), "Password is required.");
    }

    @Test(groups = "login", description = "Opening a protected page without logging in redirects to login")
    public void protectedPageRequiresLogin() {
        driver().get(url("/cart.html"));
        LoginPage page = new LoginPage(driver());
        assertEquals(page.error(), "You must log in to view that page.");
    }

    @Test(groups = {"smoke", "login"}, description = "Logout returns to login and protects pages again")
    public void logoutEndsSession() {
        LoginPage page = loginPage().loginAs(USER, PASSWORD).header().logout();
        assertTrue(page.isLoaded());
        driver().get(url("/inventory.html"));
        assertEquals(new LoginPage(driver()).error(), "You must log in to view that page.");
    }
}
