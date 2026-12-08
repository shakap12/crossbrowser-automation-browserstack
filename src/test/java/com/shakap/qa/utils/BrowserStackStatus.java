package com.shakap.qa.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;

/** Marks the BrowserStack session passed/failed so the dashboard matches the TestNG result. */
public final class BrowserStackStatus {

    private BrowserStackStatus() {
    }

    public static void mark(WebDriver driver, ITestResult result) {
        boolean passed = result.getStatus() == ITestResult.SUCCESS;
        String reason = passed ? "Passed" : String.valueOf(result.getThrowable());
        reason = reason.replace("\\", "\\\\").replace("\"", "'").replace("\n", " ");
        if (reason.length() > 250) {
            reason = reason.substring(0, 250);
        }
        String script = "browserstack_executor: {\"action\": \"setSessionStatus\", \"arguments\": {\"status\":\""
                + (passed ? "passed" : "failed") + "\", \"reason\": \"" + reason + "\"}}";
        try {
            ((JavascriptExecutor) driver).executeScript(script);
        } catch (Exception ignored) {
            // session may have timed out; the result is still in the TestNG report
        }
    }
}
