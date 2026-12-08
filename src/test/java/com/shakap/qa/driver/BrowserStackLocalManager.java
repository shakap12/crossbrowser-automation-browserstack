package com.shakap.qa.driver;

import com.browserstack.local.Local;
import com.shakap.qa.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Starts the BrowserStack Local tunnel once per suite so cloud browsers can reach an app that only exists on this
 * machine / private network (http://localhost:8085). Each run uses its own localIdentifier so parallel CI jobs do not
 * share tunnels.
 */
public final class BrowserStackLocalManager {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserStackLocalManager.class);
    private static final String IDENTIFIER = Config.get("browserstack.local.identifier",
            "poc-" + UUID.randomUUID().toString().substring(0, 8));
    private static Local local;

    private BrowserStackLocalManager() {
    }

    public static String identifier() {
        return IDENTIFIER;
    }

    public static synchronized void start() throws Exception {
        if (local != null && local.isRunning()) {
            return;
        }
        // In CI the tunnel may already be running (e.g. browserstack/github-actions setup-local); reuse it.
        if (Config.getBool("browserstack.local.external", false)) {
            LOG.info("Using externally started BrowserStack Local tunnel, identifier={}", IDENTIFIER);
            return;
        }
        local = new Local();
        Map<String, String> args = new HashMap<>();
        args.put("key", Config.bsKey());
        args.put("localIdentifier", IDENTIFIER);
        args.put("forcelocal", "true");
        LOG.info("Starting BrowserStack Local tunnel, identifier={}", IDENTIFIER);
        local.start(args);
        LOG.info("BrowserStack Local running: {}", local.isRunning());
    }

    public static synchronized void stop() {
        if (local == null) {
            return;
        }
        try {
            local.stop();
            LOG.info("BrowserStack Local stopped");
        } catch (Exception e) {
            LOG.warn("Could not stop BrowserStack Local cleanly: {}", e.getMessage());
        } finally {
            local = null;
        }
    }
}
