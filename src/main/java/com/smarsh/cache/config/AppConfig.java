package com.smarsh.cache.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Application configuration loader.
 *
 * <p>
 * Configuration values are resolved in the following priority order:
 * 1) Environment variable
 * 2) application.properties (classpath)
 * 3) Built-in default value
 */
public class AppConfig {

    static final String DEFAULT_PROPERTIES_FILE = "application.properties";

    static final String PROP_CACHE_DIR = "cache.dir";
    static final String PROP_CACHE_INDEX_FILENAME = "cache.index.filename";
    static final String PROP_HTTP_CONNECT_TIMEOUT_SECONDS = "http.connect.timeout.seconds";
    static final String PROP_HTTP_READ_TIMEOUT_SECONDS = "http.read.timeout.seconds";

    static final String ENV_CACHE_DIR = "CACHE_DIR";
    static final String ENV_CACHE_INDEX_FILENAME = "CACHE_INDEX_FILENAME";
    static final String ENV_HTTP_CONNECT_TIMEOUT_SECONDS = "HTTP_CONNECT_TIMEOUT_SECONDS";
    static final String ENV_HTTP_READ_TIMEOUT_SECONDS = "HTTP_READ_TIMEOUT_SECONDS";

    static final String DEFAULT_CACHE_DIR = "./cache";
    static final String DEFAULT_CACHE_INDEX_FILENAME = "cache-index.json";
    static final int DEFAULT_HTTP_CONNECT_TIMEOUT_SECONDS = 10;
    static final int DEFAULT_HTTP_READ_TIMEOUT_SECONDS = 30;

    private final Map<String, String> environment;
    private final Properties properties;

    private final Path cacheDir;
    private final String cacheIndexFilename;
    private final int httpConnectTimeoutSeconds;
    private final int httpReadTimeoutSeconds;

    /**
     * Loads configuration from classpath application.properties and process
     * environment.
     */
    public AppConfig() {
        this(System.getenv(), loadClasspathProperties(DEFAULT_PROPERTIES_FILE));
    }

    /**
     * Constructor exposed for testing/custom bootstrapping.
     */
    public AppConfig(Map<String, String> environment, Properties properties) {
        this.environment = Objects.requireNonNull(environment, "environment cannot be null");
        this.properties = Objects.requireNonNull(properties, "properties cannot be null");

        this.cacheDir = Paths.get(resolveString(ENV_CACHE_DIR, PROP_CACHE_DIR, DEFAULT_CACHE_DIR)).normalize();
        this.cacheIndexFilename = resolveString(
                ENV_CACHE_INDEX_FILENAME,
                PROP_CACHE_INDEX_FILENAME,
                DEFAULT_CACHE_INDEX_FILENAME);
        this.httpConnectTimeoutSeconds = resolvePositiveInt(
                ENV_HTTP_CONNECT_TIMEOUT_SECONDS,
                PROP_HTTP_CONNECT_TIMEOUT_SECONDS,
                DEFAULT_HTTP_CONNECT_TIMEOUT_SECONDS);
        this.httpReadTimeoutSeconds = resolvePositiveInt(
                ENV_HTTP_READ_TIMEOUT_SECONDS,
                PROP_HTTP_READ_TIMEOUT_SECONDS,
                DEFAULT_HTTP_READ_TIMEOUT_SECONDS);

        validate();
    }

    public Path getCacheDir() {
        return cacheDir;
    }

    public String getCacheIndexFilename() {
        return cacheIndexFilename;
    }

    public int getHttpConnectTimeoutSeconds() {
        return httpConnectTimeoutSeconds;
    }

    public int getHttpReadTimeoutSeconds() {
        return httpReadTimeoutSeconds;
    }

    public Path getCacheIndexPath() {
        return cacheDir.resolve(cacheIndexFilename);
    }

    private String resolveString(String envKey, String propKey, String defaultValue) {
        String envValue = trimToNull(environment.get(envKey));
        if (envValue != null) {
            return envValue;
        }

        String propValue = trimToNull(properties.getProperty(propKey));
        if (propValue != null) {
            return propValue;
        }

        return defaultValue;
    }

    private int resolvePositiveInt(String envKey, String propKey, int defaultValue) {
        String rawValue = resolveString(envKey, propKey, String.valueOf(defaultValue));
        try {
            int parsed = Integer.parseInt(rawValue);
            if (parsed <= 0) {
                throw new IllegalArgumentException("Value must be > 0 for key: " + envKey + "/" + propKey);
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer for key: " + envKey + "/" + propKey + " -> " + rawValue,
                    ex);
        }
    }

    private void validate() {
        if (cacheIndexFilename.isEmpty()) {
            throw new IllegalArgumentException("Cache index filename cannot be empty");
        }
        if (cacheIndexFilename.contains("/") || cacheIndexFilename.contains("\\")) {
            throw new IllegalArgumentException(
                    "Cache index filename must be a file name, not a path: " + cacheIndexFilename);
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static Properties loadClasspathProperties(String fileName) {
        Properties props = new Properties();
        try (InputStream inputStream = AppConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream != null) {
                props.load(inputStream);
            }
            return props;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load configuration from classpath file: " + fileName, ex);
        }
    }
}
