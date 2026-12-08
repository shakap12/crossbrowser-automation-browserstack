package com.shakap.qa.listeners;

import com.shakap.qa.driver.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.concurrent.atomic.AtomicInteger;

/** Logs each result with the browser it ran on, and a one-line summary at the end of the suite. */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger("RESULT");
    private final AtomicInteger passed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicInteger skipped = new AtomicInteger();

    @Override
    public void onTestSuccess(ITestResult r) {
        passed.incrementAndGet();
        LOG.info("PASS  {} [{}] {} ms", name(r), where(), r.getEndMillis() - r.getStartMillis());
    }

    @Override
    public void onTestFailure(ITestResult r) {
        failed.incrementAndGet();
        LOG.error("FAIL  {} [{}] {}", name(r), where(), r.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        skipped.incrementAndGet();
        LOG.warn("SKIP  {} [{}] {}", name(r), where(), r.getThrowable() == null ? "" : r.getThrowable().getMessage());
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("==== {}: {} passed, {} failed, {} skipped/retried ====", suite.getName(), passed, failed, skipped);
    }

    private static String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
    }

    private static String where() {
        return DriverManager.target() == null ? "-" : DriverManager.target().label();
    }
}
