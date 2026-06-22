package com.smarsh.cache.index;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smarsh.cache.config.AppConfig;
import com.smarsh.cache.model.CacheEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/**
 * Persists CacheIndex to a JSON file and reconstructs it on load.
 */
public class CacheIndexRepository {

    private static final Logger logger = LoggerFactory.getLogger(CacheIndexRepository.class);

    private final Path indexFilePath;
    private final ObjectMapper objectMapper;

    public CacheIndexRepository(AppConfig appConfig) {
        this(Objects.requireNonNull(appConfig, "appConfig cannot be null").getCacheIndexPath());
    }

    public CacheIndexRepository(Path indexFilePath) {
        this(indexFilePath, buildObjectMapper());
    }

    CacheIndexRepository(Path indexFilePath, ObjectMapper objectMapper) {
        this.indexFilePath = Objects.requireNonNull(indexFilePath, "indexFilePath cannot be null").normalize();
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper cannot be null");
    }

    public CacheIndex load() throws CacheIndexException {
        if (!Files.exists(indexFilePath)) {
            logger.debug("Cache index file not found, returning empty index: {}", indexFilePath);
            return new CacheIndex();
        }

        try {
            Map<String, CacheEntry> map = objectMapper.readValue(
                    indexFilePath.toFile(),
                    new TypeReference<Map<String, CacheEntry>>() {
                    });
            return new CacheIndex(map);
        } catch (IOException ex) {
            throw new CacheIndexException("Failed to load cache index file: " + indexFilePath, ex);
        }
    }

    public void save(CacheIndex cacheIndex) throws CacheIndexException {
        Objects.requireNonNull(cacheIndex, "cacheIndex cannot be null");

        try {
            Path parent = indexFilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            objectMapper.writeValue(indexFilePath.toFile(), cacheIndex.asMap());
            logger.debug("Saved cache index file: {}", indexFilePath);
        } catch (IOException ex) {
            throw new CacheIndexException("Failed to save cache index file: " + indexFilePath, ex);
        }
    }

    public Path getIndexFilePath() {
        return indexFilePath;
    }

    private static ObjectMapper buildObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }
}
