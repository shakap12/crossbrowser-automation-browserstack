# FAQ: common questions when evaluating BrowserStack Automate

### Do we have to rewrite our Selenium tests?
No. BrowserStack runs standard Selenium WebDriver. The only change is in
[DriverFactory](../src/test/java/com/shakap/qa/driver/DriverFactory.java): instead of `new ChromeDriver()`, create a
`RemoteWebDriver` pointed at `https://hub.browserstack.com/wd/hub` with a `bstack:options` capability (OS, browser,
credentials, build name). Tests and page objects stay the same. Here one flag switches between them:
`-Drun.on=browserstack`.

### Our app is only on localhost / staging behind a VPN. Can BrowserStack reach it?
Yes, through **BrowserStack Local**. It opens an outgoing, encrypted tunnel from your machine or CI agent, so you do
not need to open any inbound firewall ports. This repo starts the tunnel in `@BeforeSuite` and stops it in
`@AfterSuite` ([BrowserStackLocalManager](../src/test/java/com/shakap/qa/driver/BrowserStackLocalManager.java)). Each
run gets its own `localIdentifier`, so parallel pipelines don't clash.

### Why does Safari / iOS fail to open `http://localhost:8085` even with the tunnel up?
Safari on macOS and iOS does not send `localhost` through the tunnel. Use `bs-local.com` instead; BrowserStack
resolves it to your tunnel. `BaseTest.url()` does this automatically for Safari and real mobile targets.

### How many tests can run at once?
As many as your plan's parallel session limit. Set `thread-count` in `testng-browserstack.xml` to match. Sessions
over the limit wait in BrowserStack's queue instead of failing.

### How long does a run take?
Locally, all 27 tests take about 35 seconds with 4 threads. On BrowserStack, each session also has a few seconds of
start-up time (more for real mobile devices). The total depends mostly on how many parallel sessions you have:
roughly (tests × combinations ÷ parallel sessions) × average test time.

### How do we debug a test that fails only on one browser?
Open the session in the Automate dashboard. It has a video, the Selenium command log with a screenshot per step, the
browser console log (`consoleLogs: verbose`) and the network log (HAR, `networkLogs: true`). Every session is named
`Class.method`, and its pass/fail status is set from the TestNG result, so failures are easy to filter. See
[CROSS_BROWSER_DEBUGGING.md](CROSS_BROWSER_DEBUGGING.md).

### Are our credentials safe?
They are read only from environment variables, CI secrets or Jenkins credentials, never from files in the repo.
`config.properties` contains no secrets. GitHub masks secrets in logs.

### Do flaky tests get retried?
Only on the cloud grid, and only once (`retry.remote=1`). Local failures are never retried, so real bugs aren't
hidden. A test that passes only on retry is still visible in the TestNG report.

### Can it run against a deployed environment instead of DemoShop?
Yes: `mvn test -Dbase.url=https://staging.example.com`. The built-in app only starts for localhost URLs. Turn off the
tunnel if the site is public: `-Dbrowserstack.local=false`.

### How do we add a new browser or device?
Add a `<test>` block with `browser`, `os`/`osVersion` or `deviceName`/`osVersion` parameters to
`testng-browserstack.xml`. BrowserStack's capability generator
(https://www.browserstack.com/automate/capabilities) lists valid values.

### How do we start a new project from this?
Click **Use this template** on GitHub (or clone the repo), then run `scripts/setup.sh`. Change `base.url`, replace the
page objects and tests with your own, and keep `config`, `driver`, `listeners` and `utils` as they are.

### Does it work with Jenkins as well as GitHub Actions?
Yes, both are included and run the same Maven commands. See the CI section of the README.

### What about Playwright / Cypress?
BrowserStack supports those too, but this POC covers Selenium + TestNG because that is the existing Java skill set.
The same pattern (remote grid + Local tunnel + CI) carries over.
