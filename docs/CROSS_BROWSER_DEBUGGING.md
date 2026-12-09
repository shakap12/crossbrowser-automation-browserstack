# Cross-browser debugging guide

How to find out why a test passes on Chrome but fails on Safari or Firefox, and the fixes already in this framework.

## 1. Use the BrowserStack session artefacts

Every remote session is created with:

```java
bs.put("video", true);            // screen recording of the whole session
bs.put("debug", true);            // a screenshot after every Selenium command
bs.put("consoleLogs", "verbose"); // browser console: JS errors, warnings
bs.put("networkLogs", true);      // full HAR: every request, status code and timing
```

and `sessionName = Class.method`, with the pass/fail status set at the end of each test (`BrowserStackStatus`).

To debug a failure:

1. In the Automate dashboard, filter the build by **Failed** and open the session.
2. **Text logs**: find the last Selenium command before the failure and look at its screenshot. Did the page look
   right at that moment?
3. **Video**: watch the few seconds before the failure. Was the element hidden, still animating, or covered?
4. **Console logs**: look for a JS error that only this browser raises (unsupported API, syntax).
5. **Network logs**: check for a failed or slow request (4xx/5xx, CORS, a resource blocked on this OS). If every
   request to your host fails, the tunnel is not being used (see §2.4).
6. Reproduce it with that one combination only: comment out the other `<test>` blocks in `testng-browserstack.xml`,
   or run `mvn test -Dsuite=local -Drun.on=browserstack -Dbrowser=safari -Dtarget.os="OS X" -Dtarget.os.version=Sonoma`.

## 2. Problems that only happen on some browsers, and how this framework handles them

### 2.1 `clear()` doesn't trigger live search (all browsers, worst in Safari)
**Symptom:** after clearing the search box, the product list still shows the old results.
**Cause:** `WebElement.clear()` changes the value without firing `input` events. Safari sometimes also ignores it.
**Fix:** `BasePage.type()` selects all text with real key presses (Cmd+A on macOS/iOS, Ctrl+A elsewhere), presses
Backspace, then types. If the field still doesn't hold the expected value, it sets the value with JS and dispatches
`input`. This was found in this repo: `SearchTests.clearingSearchRestoresAll` failed until the fix.

### 2.2 Stale element after a re-render (Chrome, Firefox)
**Symptom:** `StaleElementReferenceException` while changing the quantity in the cart.
**Cause:** the cart table is rebuilt on `change`. Calling `clear()` fired `change`, which replaced the element
before typing finished.
**Fix:** `CartPage.setQuantity()` sends select-all, the new number and TAB in **one** `sendKeys` call and never
touches the old element again. It then waits for the subtotal text to change. This was also found in this repo
(`CartTests.updateQuantity`).

### 2.3 Number inputs: `change` only fires on blur (Safari)
**Symptom:** typing a new quantity does not update the total in Safari, but does in Chrome.
**Fix:** end the key sequence with TAB, which blurs the field in every browser.

### 2.3b Firefox: the quantity never changes (found in CI)
**Symptom:** `CartTests.updateQuantity` passed on Chrome and Edge but timed out on Firefox in GitHub Actions: the
subtotal never changed.
**Cause:** in Firefox, select-all + typing in an `<input type="number">` did not reliably replace the value, so no
real change reached the page.
**Fix:** `CartPage.setQuantity()` now checks the field's value after typing and corrects it if needed, blurs with
TAB, and if the page still has not reacted within 2 s, dispatches `change` itself. The final assertion (subtotal
$72.00) still checks the real result.

### 2.4 `localhost` not reachable (Safari macOS, iOS)
**Symptom:** Safari shows "can't connect to the server". The network log shows the request going nowhere, while
Windows Chrome passes.
**Cause:** Safari does not send `localhost` / `127.0.0.1` through the BrowserStack Local tunnel.
**Fix:** `BaseTest.url()` swaps in `bs-local.com` for Safari and real mobile targets.

### 2.5 Click intercepted (mobile, Safari)
**Symptom:** `ElementClickInterceptedException: element is not clickable at point (x, y)`.
**Cause:** on small screens, a sticky header or the browser toolbar covers the element. In Safari, the element may
still be moving.
**Fix:** `BasePage.click()` waits for the element to be clickable. If the click is still intercepted, it scrolls
the element to the centre and clicks with JavaScript.

### 2.6 Timing differences
**Symptom:** a test passes locally but fails on a slower real device.
**Fix:** there are no fixed sleeps. Each page object's `waitUntilLoaded()` waits for the URL and a key element, and
each action waits for its result (for example, the cart badge reaching N+1). `timeout.explicit` (default 10 s) can be
raised for a slow environment without code changes.

### 2.7 Firefox: window size and headless
`--window-size` is a Chrome/Edge flag that Firefox ignores. The factory sets the size through
`driver.manage().window().setSize()` for every desktop browser, so the layout breakpoints are the same everywhere.

### 2.8 Every session refused: "OS and OS Version not supported" (found on the first BrowserStack run)
**Symptom:** the tunnel started, but no session was created on any platform. Selenium only said "Could not start a
new session". The cause was in the `Caused by` section of `target/surefire-reports/*.txt`.
**Cause:** the override for the OS version was read from `-Dos.version`, and Java always sets `os.version` itself
(`10.0` on Windows, the kernel version on Linux). Windows also sets an `OS=Windows_NT` environment variable. So
"Windows 10.0" was requested instead of "Windows 11".
**Fix:** the overrides are now `-Dtarget.os`, `-Dtarget.os.version` and `-Dtarget.device`. Lesson: never name your own
settings after a JVM system property or a common environment variable.

### 2.9 Android real device: tapping "Continue" does nothing (Samsung Galaxy S23)
**Symptom:** the checkout test passed on all 10 other combinations but timed out on the Galaxy S23, still on
`checkout.html`. The BrowserStack text log showed every field filled correctly (`226010` read back) and the click
returning success. The final screenshot showed the form filled, no validation error, and the keyboard closed.
**Cause:** after typing the postal code, the soft keyboard was still open. The tap closed the keyboard first, the
page re-flowed, and the tap landed where the button used to be. A first attempt that scrolled the button into view
made it worse, because scrolling makes Android Chrome hide and show its address bar, which moves the layout again.
**Fix:** on mobile targets, `BasePage.click()` blurs the focused field (closing the keyboard) and waits until the
target's position stops changing before tapping. Buttons that navigate use `clickAndWaitForUrl()`, which checks that
the URL really changed. If it did not, it clicks once with JavaScript and logs a warning, so a missed tap is visible
in the logs instead of hidden. After the fix, the Galaxy S23 passed with real taps only, and the fallback never ran.

## 3. Checklist for a new browser-only failure

- [ ] Does it fail on every run, or only some runs? (Retry the session. Only-some-runs points to timing; add a wait
      for the result of the action.)
- [ ] Is it the locator? Use `data-test` attributes, not layout-dependent CSS or XPath.
- [ ] Is it an event that wasn't fired? (`input`/`change`/`blur`: see 2.1–2.3.)
- [ ] Is it the network? Check the HAR for failed requests to your host (see 2.4).
- [ ] Is it a real app bug? If the video shows the same thing a user would see, raise it as a bug instead of
      working around it in the test.
