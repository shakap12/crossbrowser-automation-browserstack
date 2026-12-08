# 10-minute demo script

A running order for recording the demo (OBS, Loom, or the Windows Game Bar with Win+Alt+R).
Before you record: set `BROWSERSTACK_USERNAME` / `BROWSERSTACK_ACCESS_KEY`, run the BrowserStack suite once so the
dashboard already has a finished build, and open the GitHub repo, a terminal and your IDE.

| Time | Show | Say |
|---|---|---|
| 0:00–0:45 | README on GitHub | The goal: run our existing Selenium/Java tests on real browsers and devices without keeping a grid ourselves. This repo is the proof of concept. |
| 0:45–1:45 | `mvn compile exec:java`, then http://localhost:8085 | The app under test runs only on localhost. Log in, search, add to cart, check out. |
| 1:45–3:15 | IDE: `pages/`, `CheckoutTests`, `BasePage` | Page Object Model. Tests read like user journeys, locators use `data-test`, explicit waits only. |
| 3:15–4:00 | Terminal: `mvn test` | 27 tests in parallel on headless Chrome, green in about 35 s. |
| 4:00–5:00 | `DriverFactory.remote()` and `testng-browserstack.xml` | Switching to the cloud is one flag. The matrix is XML: 11 combinations, and adding one needs no code. |
| 5:00–6:30 | `mvn test -Dsuite=browserstack` and the Automate dashboard filling up | BrowserStack Local starts automatically, sessions run in parallel, and each is named after its test. |
| 6:30–8:00 | A Safari session: video, text logs, console, network | How a Safari-only failure is debugged (the `bs-local.com` and `clear()` cases from CROSS_BROWSER_DEBUGGING.md). |
| 8:00–9:00 | GitHub Actions run on a PR, then the Jenkinsfile | Every PR runs Chrome, Firefox and Edge on the runner, then the BrowserStack matrix. Jenkins does the same. |
| 9:00–10:00 | `scripts/setup.sh`, FAQ.md | A new project is running in under 10 minutes. The FAQ answers the usual evaluation questions. Next steps. |

Tip: start the BrowserStack run at about 4:30 so that sessions are still running when you switch to the dashboard.
