# Cross-Browser Test Automation Framework on BrowserStack

[![Cross-browser tests](https://github.com/shakap12/crossbrowser-automation-browserstack/actions/workflows/tests.yml/badge.svg)](https://github.com/shakap12/crossbrowser-automation-browserstack/actions/workflows/tests.yml)

A proof of concept of **BrowserStack Automate**: a Java + Selenium WebDriver + TestNG + Maven framework built with the
Page Object Model. It has **27 tests** for login, search, cart and checkout. The same tests run:

- on your own machine (headless Chrome, Firefox or Edge),
- in parallel on **11 real browser/OS/device combinations** on BrowserStack (Windows, macOS, iPhone, Android),
- in **GitHub Actions** and **Jenkins** on every pull request.

The app under test, **DemoShop**, ships inside the repo and runs on `http://localhost:8085`. BrowserStack's cloud
browsers reach it through the **BrowserStack Local** tunnel, the same way you would test an app that only exists
on a laptop or a private network.

**Tech stack:** Java 17, Selenium 4, TestNG 7, Maven, BrowserStack Automate, BrowserStack Local, GitHub Actions, Jenkins

---

## Quick start (under 10 minutes)

You need JDK 17+, Maven 3.8+ and Chrome. The script below took about 15 seconds on a warm machine; the first run
also downloads dependencies.

```bash
git clone https://github.com/shakap12/crossbrowser-automation-browserstack.git
cd crossbrowser-automation-browserstack
./scripts/setup.sh                # Windows: .\scripts\setup.ps1
```

The script checks Java and Maven, builds the project and runs the smoke tests. Then you can:

| What | Command |
|---|---|
| Open the demo app in your browser | `mvn compile exec:java` and go to http://localhost:8085 (login `demo_user` / `Passw0rd!`) |
| Run all 27 tests, headless Chrome | `mvn test` |
| Same, on Firefox or Edge | `mvn test -Dbrowser=firefox` · `mvn test -Dbrowser=edge` |
| Watch the browser (not headless) | `mvn test -Dheadless=false` |
| Only the 5 smoke tests | `mvn test -Dsuite=smoke` |
| Smoke tests on all 11 BrowserStack combinations | `mvn test -Dsuite=browserstack-smoke` (needs credentials, below) |
| All tests on all 11 BrowserStack combinations | `mvn test -Dsuite=browserstack` |
| Use another port for the app | `mvn test -Dbase.url=http://localhost:9000` |

The tests start DemoShop by themselves, so you do not have to start it before `mvn test`.

## Running on BrowserStack

1. Create an account (a free trial is enough) and copy your **username** and **access key** from
   https://www.browserstack.com/accounts/settings.
2. Set them as environment variables. Never put them in a file in the repo.

   ```bash
   export BROWSERSTACK_USERNAME=your_user          # PowerShell: $env:BROWSERSTACK_USERNAME="your_user"
   export BROWSERSTACK_ACCESS_KEY=your_key         #             $env:BROWSERSTACK_ACCESS_KEY="your_key"
   ```
3. Run:

   ```bash
   mvn test -Dsuite=smoke -Drun.on=browserstack   # 5 tests on one browser: a quick check that the setup works
   mvn test -Dsuite=browserstack                  # all tests on all 11 combinations, in parallel
   ```
4. Open https://automate.browserstack.com/dashboard. Every test is its own session, with its name, a pass/fail
   status, a video, and Selenium, console and network logs.

The suite starts the BrowserStack Local tunnel itself (`browserstack-local-java`) with a unique `localIdentifier`,
so two CI jobs running at the same time never share a tunnel. Set `thread-count` in
[testng-browserstack.xml](src/test/resources/testng-browserstack.xml) to the number of parallel sessions your plan
allows. The default is 5.

### Browser / OS / device matrix

| # | Platform | Browser |
|---|---|---|
| 1 | Windows 11 | Chrome latest |
| 2 | Windows 11 | Edge latest |
| 3 | Windows 11 | Firefox latest |
| 4 | Windows 10 | Chrome latest-1 |
| 5 | Windows 10 | Firefox latest-1 |
| 6 | macOS Sonoma | Safari |
| 7 | macOS Ventura | Safari |
| 8 | macOS Sonoma | Chrome latest |
| 9 | macOS Sonoma | Firefox latest |
| 10 | iPhone 15 (iOS 17), real device | Safari |
| 11 | Samsung Galaxy S23 (Android 13), real device | Chrome |

To add a combination, add a `<test>` block to `testng-browserstack.xml`. No Java changes are needed.

## Project structure

```
src/main/java/com/shakap/demoshop/DemoShopServer.java   app under test (JDK HTTP server, port 8085)
src/main/resources/demoshop/                            its pages: login, products, cart, checkout, overview, complete
src/test/java/com/shakap/qa/
  config/Config.java            settings: -D property  >  environment variable  >  config.properties
  driver/BrowserTarget.java     one browser/OS/device combination
  driver/DriverFactory.java     local Chrome/Firefox/Edge/Safari, or a BrowserStack RemoteWebDriver (bstack:options)
  driver/DriverManager.java     one WebDriver per thread (ThreadLocal), so tests can run in parallel
  driver/BrowserStackLocalManager.java   starts and stops the Local tunnel
  pages/                        Page Objects: Login, Inventory, Cart, Checkout, Overview, Complete, Header
  tests/BaseTest.java           lifecycle: start app and tunnel, open/close a browser per test, mark BrowserStack status
  tests/*Tests.java             27 tests: Login (7), Search (7), Cart (6), Checkout (7)
  listeners/                    result logging; retry once on remote grids only
  utils/                        screenshots on failure, BrowserStack session status, test data
src/test/resources/
  config.properties             defaults
  testng-local.xml              all tests, methods in parallel, local browser
  testng-smoke.xml              5 key journeys
  testng-browserstack.xml       11 combinations, in parallel
.github/workflows/tests.yml     CI: 3 local browsers on every PR, then BrowserStack when secrets exist
Jenkinsfile                     the same pipeline for Jenkins
scripts/setup.sh, setup.ps1     one-command setup
docs/                           FAQ, cross-browser debugging guide, test case catalogue, demo script
```

## How the framework keeps tests stable across browsers

- **Explicit waits only.** There is no `Thread.sleep` and no implicit wait. Every action waits for its element to be
  visible or clickable, and actions that re-render the page wait for the new state (for example, the cart badge
  count after "Add to cart").
- **Stable locators.** The app exposes `data-test` attributes, so tests never depend on CSS classes or page layout,
  which differ between desktop and mobile.
- **Cross-browser input handling.** `BasePage.type()` uses select-all + backspace instead of `clear()`, because
  `clear()` does not fire `input` events, and it uses Cmd on macOS/iOS and Ctrl elsewhere. Quantity changes end with
  TAB so Safari fires `change`.
- **Click fallback.** When a click is intercepted (a sticky header on small screens, or a Safari animation), the
  element is scrolled into view and clicked with JavaScript.
- **`bs-local.com` for Safari and iOS.** BrowserStack's Safari does not send `localhost` through the tunnel, so
  `BaseTest.url()` swaps the host for those targets automatically.
- **Retry only remotely.** On BrowserStack a test is retried once (for a dropped device or a session that failed to
  start). Locally a failure is always reported as a failure.

The full write-up is in [docs/CROSS_BROWSER_DEBUGGING.md](docs/CROSS_BROWSER_DEBUGGING.md).

## CI

**GitHub Actions** ([tests.yml](.github/workflows/tests.yml)) runs on every pull request and every push to `main`:

1. `local`: all 27 tests on headless Chrome, Firefox and Edge on the Ubuntu runner (no secrets needed).
2. `browserstack`: the smoke tests on all 11 combinations through BrowserStack Local (55 sessions, kind to free-plan
   minutes). The full suite (297 sessions) runs from **Actions → Run workflow** with suite `browserstack`. Add the repository secrets
   `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` (Settings → Secrets and variables → Actions) to turn it on.
   Until then this job only prints a notice and passes.

**Jenkins** ([Jenkinsfile](Jenkinsfile)): create a *Multibranch Pipeline* job pointing at this repo. Add a
"Username with password" credential with the id `browserstack`, and JDK/Maven tools named `jdk17` and `maven3`.
Pull requests into `main` run the BrowserStack stage. JUnit results and failure screenshots are archived.

## Reports

- `target/surefire-reports/`: TestNG HTML (`index.html`) and JUnit XML
- `target/screenshots/`: a PNG for every failed test
- the BrowserStack dashboard: video, logs and status for every session

## Docs

- [FAQ: common evaluation questions](docs/FAQ.md)
- [Cross-browser debugging guide](docs/CROSS_BROWSER_DEBUGGING.md)
- [Test case catalogue (AI-drafted, human-reviewed)](docs/TEST_CASES.md)
- [10-minute demo script](docs/DEMO_SCRIPT.md)
