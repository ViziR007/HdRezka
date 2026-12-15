package com.automationexercise.config;

/**
 * Run settings. Every value can be overridden from the command line,
 * e.g. {@code ./gradlew test -Dheadless=false -Dbrowser=firefox}.
 */
public final class TestConfig {

    private TestConfig() {
    }

    public static String baseUrl() {
        return System.getProperty("baseUrl", "https://automationexercise.com");
    }

    public static String browser() {
        return System.getProperty("browser", "chrome");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "true"));
    }

    public static String browserSize() {
        return System.getProperty("browserSize", "1920x1080");
    }

    public static long timeoutMs() {
        return Long.parseLong(System.getProperty("timeout", "10000"));
    }
}
