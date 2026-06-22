package com.smarsh.cache.store;

import com.smarsh.cache.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * File system implementation of CacheStore.
 *
 * <p>
 * Content is persisted under the configured cache directory using UTF-8
 * encoding.
 * </p>
 */
public class FileSystemCacheStore implements CacheStore {

    private static final Logger logger = LoggerFactory.getLogger(FileSystemCacheStore.class);

    private final Path cacheDir;

    /**
     * Creates the store using application configuration.
     */
    public FileSystemCacheStore(AppConfig appConfig) throws CacheStoreException {
        this(Objects.requireNonNull(appConfig, "appConfig cannot be null").getCacheDir());
    }

    /**
     * Creates the store using an explicit cache directory path.
     */
    public FileSystemCacheStore(Path cacheDir) throws CacheStoreException {
        this.cacheDir = Objects.requireNonNull(cacheDir, "cacheDir cannot be null").normalize();
        ensureCacheDirectoryExists();
    }

    @Override
    public void save(String filename, String content) throws CacheStoreException {
        String safeFilename = validateFilename(filename);
        Objects.requireNonNull(content, "content cannot be null");

        ensureCacheDirectoryExists();
        Path filePath = resolveFilePath(safeFilename);

        try {
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
            logger.debug("Saved cache file: {}", filePath);
        } catch (IOException ex) {
            throw new CacheStoreException("Failed to save cache file: " + filePath, ex);
        }
    }

    @Override
    public String load(String filename) throws CacheStoreException {
        String safeFilename = validateFilename(filename);
        Path filePath = resolveFilePath(safeFilename);

        if (!Files.exists(filePath)) {
            throw new CacheStoreException("Cache file does not exist: " + filePath);
        }

        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            logger.debug("Loaded cache file: {}", filePath);
            return content;
        } catch (IOException ex) {
            throw new CacheStoreException("Failed to load cache file: " + filePath, ex);
        }
    }

    @Override
    public boolean exists(String filename) {
        String safeFilename = validateFilename(filename);
        return Files.exists(resolveFilePath(safeFilename));
    }

    public Path getCacheDir() {
        return cacheDir;
    }

    private Path resolveFilePath(String filename) {
        return cacheDir.resolve(filename).normalize();
    }

    private String validateFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("filename cannot be null or empty");
        }

        String trimmed = filename.trim();
        if (trimmed.contains("/") || trimmed.contains("\\")) {
            throw new IllegalArgumentException("filename must be a file name, not a path: " + trimmed);
        }
        return trimmed;
    }

    private void ensureCacheDirectoryExists() throws CacheStoreException {
        try {
            Files.createDirectories(cacheDir);
        } catch (IOException ex) {
            throw new CacheStoreException("Failed to create cache directory: " + cacheDir, ex);
        }
    }
}
