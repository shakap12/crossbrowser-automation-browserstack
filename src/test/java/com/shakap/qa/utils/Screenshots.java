package com.shakap.qa.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;

/** Saves a PNG to target/screenshots when a test fails (local runs; BrowserStack also keeps a video). */
public final class Screenshots {

    private static final Logger LOG = LoggerFactory.getLogger(Screenshots.class);

    private Screenshots() {
    }

    public static void save(WebDriver driver, ITestResult result) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName()
                    + "_" + Thread.currentThread().getId() + ".png";
            Path file = dir.resolve(name);
            Files.write(file, png);
            LOG.info("Failure screenshot: {}", file.toAbsolutePath());
        } catch (Exception e) {
            LOG.warn("Could not save screenshot: {}", e.getMessage());
        }
    }
}
