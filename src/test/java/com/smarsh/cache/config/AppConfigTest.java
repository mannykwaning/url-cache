package com.smarsh.cache.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    @DisplayName("Uses built-in defaults when no env vars or properties are provided")
    void usesDefaultsWhenNoOverridesProvided() {
        AppConfig config = new AppConfig(Map.of(), new Properties());

        assertEquals(Paths.get("cache"), config.getCacheDir());
        assertEquals("cache-index.json", config.getCacheIndexFilename());
        assertEquals(10, config.getHttpConnectTimeoutSeconds());
        assertEquals(30, config.getHttpReadTimeoutSeconds());
        assertEquals(Paths.get("cache").resolve("cache-index.json"), config.getCacheIndexPath());
    }

    @Test
    @DisplayName("Uses properties when env vars are absent")
    void usesPropertiesWhenEnvironmentIsAbsent() {
        Properties props = new Properties();
        props.setProperty("cache.dir", "./custom-cache");
        props.setProperty("cache.index.filename", "index.json");
        props.setProperty("http.connect.timeout.seconds", "5");
        props.setProperty("http.read.timeout.seconds", "12");

        AppConfig config = new AppConfig(Map.of(), props);

        assertEquals(Paths.get("custom-cache"), config.getCacheDir());
        assertEquals("index.json", config.getCacheIndexFilename());
        assertEquals(5, config.getHttpConnectTimeoutSeconds());
        assertEquals(12, config.getHttpReadTimeoutSeconds());
    }

    @Test
    @DisplayName("Environment variables override property file values")
    void environmentVariablesOverrideProperties() {
        Properties props = new Properties();
        props.setProperty("cache.dir", "./from-props");
        props.setProperty("cache.index.filename", "props.json");
        props.setProperty("http.connect.timeout.seconds", "8");
        props.setProperty("http.read.timeout.seconds", "18");

        Map<String, String> env = Map.of(
                "CACHE_DIR", "./from-env",
                "CACHE_INDEX_FILENAME", "env.json",
                "HTTP_CONNECT_TIMEOUT_SECONDS", "20",
                "HTTP_READ_TIMEOUT_SECONDS", "40");

        AppConfig config = new AppConfig(env, props);

        assertEquals(Paths.get("from-env"), config.getCacheDir());
        assertEquals("env.json", config.getCacheIndexFilename());
        assertEquals(20, config.getHttpConnectTimeoutSeconds());
        assertEquals(40, config.getHttpReadTimeoutSeconds());
    }

    @Test
    @DisplayName("Throws for invalid integer timeout value")
    void throwsForInvalidIntegerTimeout() {
        Properties props = new Properties();
        props.setProperty("http.connect.timeout.seconds", "abc");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new AppConfig(Map.of(), props));

        assertEquals(true, ex.getMessage().contains("Invalid integer"));
    }

    @Test
    @DisplayName("Throws for non-positive timeout value")
    void throwsForNonPositiveTimeout() {
        Properties props = new Properties();
        props.setProperty("http.read.timeout.seconds", "0");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new AppConfig(Map.of(), props));

        assertEquals(true, ex.getMessage().contains("Value must be > 0"));
    }

    @Test
    @DisplayName("Throws when cache index filename contains a path")
    void throwsWhenCacheIndexFilenameContainsPath() {
        Properties props = new Properties();
        props.setProperty("cache.index.filename", "nested/index.json");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new AppConfig(Map.of(), props));

        assertEquals(true, ex.getMessage().contains("must be a file name"));
    }
}
