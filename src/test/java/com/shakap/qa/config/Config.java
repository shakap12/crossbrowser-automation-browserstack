package com.shakap.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings with this precedence: JVM property (-Dkey) &gt; environment variable (KEY_NAME) &gt; config.properties.
 */
public final class Config {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                FILE.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (notBlank(sys)) {
            return sys.trim();
        }
        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (notBlank(env)) {
            return env.trim();
        }
        String file = FILE.getProperty(key);
        return file == null ? null : file.trim();
    }

    public static String get(String key, String fallback) {
        String v = get(key);
        return notBlank(v) ? v : fallback;
    }

    public static int getInt(String key, int fallback) {
        String v = get(key);
        return notBlank(v) ? Integer.parseInt(v) : fallback;
    }

    public static boolean getBool(String key, boolean fallback) {
        String v = get(key);
        return notBlank(v) ? Boolean.parseBoolean(v) : fallback;
    }

    public static String baseUrl() {
        String url = get("base.url", "http://localhost:8085");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static boolean isRemote() {
        return "browserstack".equalsIgnoreCase(get("run.on", "local"));
    }

    public static String bsUser() {
        return get("browserstack.username", System.getenv("BROWSERSTACK_USERNAME"));
    }

    public static String bsKey() {
        return get("browserstack.access.key", System.getenv("BROWSERSTACK_ACCESS_KEY"));
    }

    static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
