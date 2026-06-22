package com.smarsh.cache.index;

import com.smarsh.cache.model.CacheEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheIndexRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("load returns empty index when file is missing")
    void loadReturnsEmptyWhenFileMissing() throws Exception {
        Path indexFile = tempDir.resolve("cache-index.json");
        CacheIndexRepository repository = new CacheIndexRepository(indexFile);

        CacheIndex loaded = repository.load();

        assertTrue(loaded.isEmpty());
    }

    @Test
    @DisplayName("save then load roundtrip")
    void saveThenLoadRoundtrip() throws Exception {
        Path indexFile = tempDir.resolve("cache-index.json");
        CacheIndexRepository repository = new CacheIndexRepository(indexFile);

        CacheIndex source = new CacheIndex();
        CacheEntry entry = new CacheEntry("abc123.html", Instant.parse("2026-01-01T00:00:00Z"));
        source.put("https://example.com", entry);

        repository.save(source);
        CacheIndex loaded = repository.load();

        assertEquals(1, loaded.size());
        assertEquals(entry, loaded.get("https://example.com"));
    }

    @Test
    @DisplayName("save creates parent directories")
    void saveCreatesParentDirectories() throws Exception {
        Path indexFile = tempDir.resolve("nested").resolve("path").resolve("cache-index.json");
        CacheIndexRepository repository = new CacheIndexRepository(indexFile);

        CacheIndex source = new CacheIndex();
        source.put("https://example.com", new CacheEntry("x.html", Instant.parse("2026-01-01T00:00:00Z")));

        repository.save(source);

        assertTrue(Files.exists(indexFile));
    }

    @Test
    @DisplayName("load throws on malformed json")
    void loadThrowsOnMalformedJson() throws Exception {
        Path indexFile = tempDir.resolve("cache-index.json");
        Files.writeString(indexFile, "{ malformed json", StandardCharsets.UTF_8);

        CacheIndexRepository repository = new CacheIndexRepository(indexFile);

        CacheIndexException ex = assertThrows(CacheIndexException.class, repository::load);
        assertTrue(ex.getMessage().contains("Failed to load cache index file"));
    }

    @Test
    @DisplayName("save rejects null index")
    void saveRejectsNullIndex() {
        Path indexFile = tempDir.resolve("cache-index.json");
        CacheIndexRepository repository = new CacheIndexRepository(indexFile);

        assertThrows(NullPointerException.class, () -> repository.save(null));
    }
}
