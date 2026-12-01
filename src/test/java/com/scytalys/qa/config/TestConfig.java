package com.scytalys.qa.config;

import java.util.Map;

/**
 * Test settings with defaults. Each one can be overridden by a system property (-Dbrowser=firefox)
 * or an environment variable (BROWSER=firefox; dots become underscores, e.g. BASE_URL).
 */
public final class TestConfig {

    private static final Map<String, String> DEFAULT_USERNAMES = Map.of(
            "standard", "standard_user",
            "locked", "locked_out_user");

    private TestConfig() {
    }

    public static String baseUrl() {
        return get("base.url", "https://www.saucedemo.com");
    }

    /** chromium, firefox or webkit. */
    public static String browser() {
        return get("browser", "chromium");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    /** User types used in the feature files: "standard" or "locked". */
    public static String username(String userType) {
        return get("user." + userType, DEFAULT_USERNAMES.get(userType));
    }

    public static String password() {
        return get("password", "secret_sauce");
    }

    private static String get(String key, String defaultValue) {
        String value = System.getProperty(key, System.getenv(key.toUpperCase().replace('.', '_')));
        if (value != null) {
            return value;
        }
        if (defaultValue == null) {
            throw new IllegalStateException("No value configured for '" + key + "'");
        }
        return defaultValue;
    }
}
