package com.shakap.qa.listeners;

import com.shakap.qa.config.Config;
import com.shakap.qa.tests.BaseTest;
import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Attaches a retry analyzer to every test. Retries happen only on remote grids (a device may drop or a session may
 * fail to start); locally a failure is always a real failure, so it is never retried.
 */
public class RetryTransformer implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor ctor, Method method) {
        annotation.setRetryAnalyzer(RemoteRetry.class);
    }

    public static class RemoteRetry implements IRetryAnalyzer {
        private int attempts;

        @Override
        public boolean retry(ITestResult result) {
            if (!BaseTest.isRemoteRun()) {
                return false;
            }
            return attempts++ < Config.getInt("retry.remote", 1);
        }
    }
}
