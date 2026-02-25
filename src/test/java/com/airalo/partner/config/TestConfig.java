package com.airalo.partner.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Objects;
import java.util.Properties;

/**
 * Central configuration for Partner API tests.
 *
 * Values are loaded from:
 *   1. Environment variables (highest priority)
 *   2. src/test/resources/airalo-test.properties (defaults)
 */
public final class TestConfig {

    private static final String PROPERTIES_FILE = "airalo-test.properties";

    private final URL baseUrl;
    private final String clientId;
    private final String clientSecret;
    private final String testPackageId;
    private final int testQuantity;
    private final String includeParam;

    private TestConfig(
            URL baseUrl,
            String clientId,
            String clientSecret,
            String testPackageId,
            int testQuantity,
            String includeParam
    ) {
        this.baseUrl = baseUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.testPackageId = testPackageId;
        this.testQuantity = testQuantity;
        this.includeParam = includeParam;
    }

    public static TestConfig load() {
        Properties props = loadProperties();

        String base = envOrProperty("AIRALO_BASE_URL", "airalo.baseUrl", props);
        String clientId = envOrProperty("AIRALO_CLIENT_ID", "airalo.clientId", props);
        String clientSecret = envOrProperty("AIRALO_CLIENT_SECRET", "airalo.clientSecret", props);
        String packageId = props.getProperty("airalo.test.packageId");
        String quantityStr = props.getProperty("airalo.test.quantity");
        String include = props.getProperty("airalo.test.include");

        Objects.requireNonNull(base, "airalo.baseUrl not configured");
        Objects.requireNonNull(clientId, "clientId not configured");
        Objects.requireNonNull(clientSecret, "clientSecret not configured");
        Objects.requireNonNull(packageId, "airalo.test.packageId not configured");
        Objects.requireNonNull(quantityStr, "airalo.test.quantity not configured");

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("airalo.test.quantity must be an integer", e);
        }

        try {
            return new TestConfig(
                    new URL(base.trim()),
                    clientId.trim(),
                    clientSecret.trim(),
                    packageId.trim(),
                    quantity,
                    include != null ? include.trim() : ""
            );
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid AIRALO_BASE_URL or airalo.baseUrl: " + base, e);
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Unable to find " + PROPERTIES_FILE + " on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load " + PROPERTIES_FILE, e);
        }
        return props;
    }

    private static String envOrProperty(String envKey, String propKey, Properties props) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return props.getProperty(propKey);
    }

    public URL getBaseUrl() {
        return baseUrl;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getTestPackageId() {
        return testPackageId;
    }

    public int getTestQuantity() {
        return testQuantity;
    }

    public String getIncludeParam() {
        return includeParam;
    }
}