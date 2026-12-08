# Test case catalogue

The first draft of these cases was written with AI coding assistants from the DemoShop requirements.
Each draft was then reviewed by hand before it was automated:

- **Removed** duplicates and cases that tested the browser, not the app (for example, "password field masks input").
- **Rewrote** vague expected results into exact assertions (an exact error text, an exact total).
- **Added** cases the draft missed: a locked user, a protected page without a session, an empty cart at checkout,
  the cart surviving a reload, and clearing the search.
- **Checked** every expected value against the app's real behaviour (prices, the 8% tax rounding, messages).

| ID | Area | Test | Expected result | Automated in |
|---|---|---|---|---|
| L1 | Login | Valid user logs in | Products page, "Welcome, demo_user", 8 products | `LoginTests.validUserCanLogIn` |
| L2 | Login | Locked user | Error mentions the account is locked | `LoginTests.lockedUserIsRejected` |
| L3 | Login | Wrong password | "Username and password do not match any user." and stays on login | `LoginTests.wrongPasswordShowsError` |
| L4 | Login | Empty username | "Username is required." | `LoginTests.emptyUsernameShowsError` |
| L5 | Login | Empty password | "Password is required." | `LoginTests.emptyPasswordShowsError` |
| L6 | Login | Open /cart.html without a session | Redirected to login with "You must log in to view that page." | `LoginTests.protectedPageRequiresLogin` |
| L7 | Login | Logout | Back on login, and protected pages are blocked again | `LoginTests.logoutEndsSession` |
| S1 | Search | Part of a name ("jacket") | Only "Waterproof Jacket", count "1 product" | `SearchTests.searchByName` |
| S2 | Search | Category ("Apparel") | 3 products | `SearchTests.searchByCategory` |
| S3 | Search | Upper vs lower case | Same results | `SearchTests.searchIsCaseInsensitive` |
| S4 | Search | No match ("snowboard") | Empty-state message, "0 products" | `SearchTests.searchWithNoResults` |
| S5 | Search | Clear the search | All 8 products again | `SearchTests.clearingSearchRestoresAll` |
| S6 | Sort | Price low to high | Prices in ascending order | `SearchTests.sortByPriceLowToHigh` |
| S7 | Sort | Name Z to A | Names in descending order, first is "Waterproof Jacket" | `SearchTests.sortByNameZtoA` |
| C1 | Cart | Add one product | Badge 1, button becomes Remove, product in cart | `CartTests.addSingleItem` |
| C2 | Cart | Add three products | 3 lines, subtotal $243.49 | `CartTests.addMultipleItems` |
| C3 | Cart | Remove on the products page | Badge goes down, button back to "Add to cart" | `CartTests.removeFromProductsPage` |
| C4 | Cart | Remove on the cart page until empty | "Your cart is empty.", Checkout disabled | `CartTests.removeFromCartPage` |
| C5 | Cart | Change quantity to 3 | Subtotal $72.00, badge 3 | `CartTests.updateQuantity` |
| C6 | Cart | Navigate away and reload | Cart contents kept | `CartTests.cartPersistsAcrossNavigation` |
| K1 | Checkout | Full purchase of 2 items | Ship-to text, subtotal $219.49, tax 8%, total = subtotal + tax, order id "DS-…", cart emptied | `CheckoutTests.completePurchaseEndToEnd` |
| K2 | Checkout | Missing first name | "First name is required." | `CheckoutTests.checkoutFormValidation` |
| K3 | Checkout | Missing last name | "Last name is required." | `CheckoutTests.checkoutFormValidation` |
| K4 | Checkout | Missing postal code | "Postal code is required." | `CheckoutTests.checkoutFormValidation` |
| K5 | Checkout | Invalid postal code ("!!") | "Postal code is invalid." | `CheckoutTests.checkoutFormValidation` |
| K6 | Checkout | Cancel on the information step | Back on the cart, items kept | `CheckoutTests.cancelReturnsToCart` |
| K7 | Checkout | Open checkout with an empty cart | Redirected to the empty cart | `CheckoutTests.emptyCartCannotCheckout` |

Smoke group (`-Dsuite=smoke`): L1, L7, S1, C1, K1.
