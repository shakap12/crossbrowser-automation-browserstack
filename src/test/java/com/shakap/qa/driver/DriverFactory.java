package com.shakap.qa.driver;

import com.shakap.qa.config.Config;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/** Creates a WebDriver for a {@link BrowserTarget}: a local browser or a BrowserStack Automate session. */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(BrowserTarget target, String sessionName) {
        WebDriver driver = target.remote() ? remote(target, sessionName) : local(target);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.getInt("timeout.pageload", 30)));
        if (!target.isMobile()) {
            try {
                driver.manage().window().setSize(new org.openqa.selenium.Dimension(1366, 900));
            } catch (Exception ignored) {
                // some remote platforms do not allow resizing; tests do not depend on it
            }
        }
        return driver;
    }

    // ---------------------------------------------------------------- local

    private static WebDriver local(BrowserTarget t) {
        boolean headless = Config.getBool("headless", true);
        return switch (t.browser().toLowerCase()) {
            case "chrome" -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=1366,900", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage",
                        "--disable-search-engine-choice-screen");
                yield new ChromeDriver(o);
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) {
                    o.addArguments("--headless=new");
                }
                o.addArguments("--window-size=1366,900", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                yield new EdgeDriver(o);
            }
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) {
                    o.addArguments("-headless");
                }
                yield new FirefoxDriver(o);
            }
            case "safari" -> new SafariDriver(new SafariOptions()); // macOS only, cannot run headless
            default -> throw new IllegalArgumentException("Unsupported local browser: " + t.browser());
        };
    }

    // ---------------------------------------------------------- browserstack

    private static WebDriver remote(BrowserTarget t, String sessionName) {
        String user = Config.bsUser();
        String key = Config.bsKey();
        if (user == null || key == null || user.isBlank() || key.isBlank()) {
            throw new IllegalStateException("BrowserStack run requested but BROWSERSTACK_USERNAME / "
                    + "BROWSERSTACK_ACCESS_KEY are not set. Get them from https://www.browserstack.com/accounts/settings");
        }

        MutableCapabilities caps = new MutableCapabilities();
        caps.setCapability("browserName", t.browser());

        Map<String, Object> bs = new HashMap<>();
        bs.put("userName", user);
        bs.put("accessKey", key);
        bs.put("projectName", Config.get("browserstack.project"));
        bs.put("buildName", Config.get("browserstack.build"));
        bs.put("sessionName", sessionName);
        // Debugging artefacts shown on the session page: video, Selenium logs, console logs, network (HAR) logs.
        bs.put("video", true);
        bs.put("debug", true);
        bs.put("consoleLogs", "verbose");
        bs.put("networkLogs", true);
        bs.put("seleniumVersion", "4.0.0");

        if (t.isMobile()) {
            bs.put("deviceName", t.deviceName());
            bs.put("osVersion", t.osVersion());
            bs.put("realMobile", "true");
        } else {
            caps.setCapability("browserVersion", t.browserVersion() == null ? "latest" : t.browserVersion());
            bs.put("os", t.os());
            bs.put("osVersion", t.osVersion());
        }

        if (Config.getBool("browserstack.local", true)) {
            bs.put("local", true);
            bs.put("localIdentifier", BrowserStackLocalManager.identifier());
        }
        caps.setCapability("bstack:options", bs);

        try {
            return new RemoteWebDriver(URI.create(Config.get("browserstack.hub")).toURL(), caps);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Bad browserstack.hub URL", e);
        }
    }
}
