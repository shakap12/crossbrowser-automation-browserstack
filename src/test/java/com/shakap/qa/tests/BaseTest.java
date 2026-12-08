package com.shakap.qa.tests;

import com.shakap.demoshop.DemoShopServer;
import com.shakap.qa.config.Config;
import com.shakap.qa.driver.BrowserStackLocalManager;
import com.shakap.qa.driver.BrowserTarget;
import com.shakap.qa.driver.DriverManager;
import com.shakap.qa.utils.BrowserStackStatus;
import com.shakap.qa.utils.Screenshots;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;

/**
 * Lifecycle shared by every test:
 * suite start  -> start DemoShop on localhost (if needed) and the BrowserStack Local tunnel (if remote)
 * each test    -> new browser session for the TestNG parameters of the current &lt;test&gt;
 * each test end-> screenshot on failure, mark pass/fail on BrowserStack, quit
 */
public abstract class BaseTest {

    protected static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);
    private static volatile boolean remoteRun;
    private static DemoShopServer demoShop;

    public static boolean isRemoteRun() {
        return remoteRun;
    }

    @BeforeSuite(alwaysRun = true)
    @Parameters("runOn")
    public void beforeSuite(@Optional String runOn) throws Exception {
        remoteRun = "browserstack".equalsIgnoreCase(resolve("run.on", runOn, "local"));
        if (remoteRun && (isBlank(Config.bsUser()) || isBlank(Config.bsKey()))) {
            throw new IllegalStateException("BrowserStack run requested but BROWSERSTACK_USERNAME / "
                    + "BROWSERSTACK_ACCESS_KEY are not set. Get them from https://www.browserstack.com/accounts/settings");
        }
        startDemoShopIfNeeded();
        if (remoteRun && Config.getBool("browserstack.local", true)) {
            BrowserStackLocalManager.start();
        }
        LOG.info("Suite starting: runOn={}, baseUrl={}", remoteRun ? "browserstack" : "local", Config.baseUrl());
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"runOn", "browser", "browserVersion", "os", "osVersion", "deviceName"})
    public void setUp(@Optional String runOn, @Optional String browser, @Optional String browserVersion,
                      @Optional String os, @Optional String osVersion, @Optional String deviceName, Method method) {
        BrowserTarget target = new BrowserTarget(
                "browserstack".equalsIgnoreCase(resolve("run.on", runOn, "local")),
                resolve("browser", browser, "chrome"),
                resolve("browser.version", browserVersion, "latest"),
                // "target." prefix: plain os / os.version clash with the JVM's own os.version property and the
                // Windows OS env var, which silently sent "Windows 10.0" to BrowserStack.
                resolve("target.os", os, "Windows"),
                resolve("target.os.version", osVersion, "11"),
                resolve("target.device", deviceName, null));
        String session = method.getDeclaringClass().getSimpleName() + "." + method.getName();
        LOG.info("[{}] starting {}", target.label(), session);
        DriverManager.start(target, session);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (!DriverManager.hasDriver()) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                Screenshots.save(driver(), result);
            }
            if (DriverManager.target().remote()) {
                BrowserStackStatus.mark(driver(), result);
            }
        } finally {
            DriverManager.quit();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        BrowserStackLocalManager.stop();
        if (demoShop != null) {
            demoShop.stop();
            demoShop = null;
        }
    }

    protected WebDriver driver() {
        return DriverManager.driver();
    }

    /**
     * Full URL for a page of the app. BrowserStack's Safari (macOS and iOS) bypasses the Local tunnel for
     * "localhost", so for those we use bs-local.com, which BrowserStack resolves to the tunnel.
     */
    protected String url(String path) {
        String base = Config.baseUrl();
        BrowserTarget t = DriverManager.target();
        if (t != null && t.remote() && (t.isSafari() || t.isMobile())) {
            base = base.replace("://localhost", "://bs-local.com").replace("://127.0.0.1", "://bs-local.com");
        }
        return base + (path.startsWith("/") ? path : "/" + path);
    }

    /** -D property / env var wins, then the TestNG &lt;parameter&gt;, then config.properties, then the fallback. */
    private static String resolve(String key, String testngParam, String fallback) {
        String explicit = System.getProperty(key);
        if (explicit == null || explicit.isBlank()) {
            explicit = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (explicit != null && !explicit.isBlank()) {
            return explicit.trim();
        }
        if (testngParam != null && !testngParam.isBlank()) {
            return testngParam.trim();
        }
        return Config.get(key, fallback);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static synchronized void startDemoShopIfNeeded() throws Exception {
        if (!Config.getBool("start.demo.app", true) || demoShop != null) {
            return;
        }
        URI base = URI.create(Config.baseUrl());
        String host = base.getHost();
        if (!"localhost".equals(host) && !"127.0.0.1".equals(host)) {
            return; // testing a deployed environment
        }
        int port = base.getPort() == -1 ? 80 : base.getPort();
        if (isUp(Config.baseUrl() + "/health")) {
            LOG.info("DemoShop already running on port {} - reusing it", port);
            return;
        }
        demoShop = new DemoShopServer(port);
        demoShop.start();
        LOG.info("Started DemoShop on http://localhost:{}", port);
    }

    private static boolean isUp(String healthUrl) {
        try {
            HttpURLConnection c = (HttpURLConnection) URI.create(healthUrl).toURL().openConnection();
            c.setConnectTimeout(1000);
            c.setReadTimeout(1000);
            return c.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }
}
