package com.shakap.qa.driver;

/**
 * One browser/OS/device combination to run on. Built from TestNG &lt;parameter&gt;s, with -D overrides.
 *
 * @param remote         true = BrowserStack Automate, false = this machine
 * @param browser        chrome | firefox | edge | safari
 * @param browserVersion e.g. latest, latest-1, 126.0 (BrowserStack only)
 * @param os             Windows | OS X (BrowserStack desktop only)
 * @param osVersion      11, 10, Sonoma, Ventura ... or the mobile OS version
 * @param deviceName     e.g. iPhone 15 (BrowserStack real devices only; null for desktop)
 */
public record BrowserTarget(boolean remote, String browser, String browserVersion, String os, String osVersion,
                            String deviceName) {

    public boolean isMobile() {
        return deviceName != null && !deviceName.isBlank();
    }

    public boolean isSafari() {
        return "safari".equalsIgnoreCase(browser);
    }

    public String label() {
        if (!remote) {
            return "local " + browser;
        }
        return isMobile()
                ? deviceName + " " + osVersion + " " + browser
                : os + " " + osVersion + " " + browser + " " + browserVersion;
    }
}
