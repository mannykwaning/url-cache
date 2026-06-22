package com.smarsh.cache.store;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileSystemCacheStoreTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Constructor creates cache directory when missing")
    void constructorCreatesCacheDirectory() throws Exception {
        Path cachePath = tempDir.resolve("cache-root").resolve("nested");

        FileSystemCacheStore store = new FileSystemCacheStore(cachePath);

        assertTrue(Files.exists(cachePath));
        assertTrue(Files.isDirectory(cachePath));
        assertEquals(cachePath.normalize(), store.getCacheDir());
    }

    @Test
    @DisplayName("save and load roundtrip preserves content")
    void saveAndLoadRoundtrip() throws Exception {
        FileSystemCacheStore store = new FileSystemCacheStore(tempDir.resolve("cache"));
        String filename = "abc123.html";
        String content = "<html><body>Hello</body></html>";

        store.save(filename, content);
        String loaded = store.load(filename);

        assertEquals(content, loaded);
    }

    @Test
    @DisplayName("exists returns false before save and true after save")
    void existsReflectsFilePresence() throws Exception {
        FileSystemCacheStore store = new FileSystemCacheStore(tempDir.resolve("cache"));
        String filename = "exists-check.html";

        assertFalse(store.exists(filename));
        store.save(filename, "data");
        assertTrue(store.exists(filename));
    }

    @Test
    @DisplayName("load throws CacheStoreException when file does not exist")
    void loadThrowsWhenFileMissing() throws Exception {
        FileSystemCacheStore store = new FileSystemCacheStore(tempDir.resolve("cache"));

        CacheStoreException ex = assertThrows(CacheStoreException.class,
                () -> store.load("missing-file.html"));

        assertTrue(ex.getMessage().contains("does not exist"));
    }

    @Test
    @DisplayName("save recreates cache directory if removed after construction")
    void saveRecreatesDirectoryWhenDeleted() throws Exception {
        Path cachePath = tempDir.resolve("cache");
        FileSystemCacheStore store = new FileSystemCacheStore(cachePath);

        Files.deleteIfExists(cachePath);

        store.save("restored.html", "content");

        assertTrue(Files.exists(cachePath));
        assertTrue(store.exists("restored.html"));
    }

    @Test
    @DisplayName("rejects invalid filenames")
    void rejectsInvalidFilenames() throws Exception {
        FileSystemCacheStore store = new FileSystemCacheStore(tempDir.resolve("cache"));

        assertThrows(IllegalArgumentException.class, () -> store.save(null, "x"));
        assertThrows(IllegalArgumentException.class, () -> store.save("   ", "x"));
        assertThrows(IllegalArgumentException.class, () -> store.save("dir/file.html", "x"));

        assertThrows(IllegalArgumentException.class, () -> store.load("../file.html"));
        assertThrows(IllegalArgumentException.class, () -> store.exists("a/b"));
    }

    @Test
    @DisplayName("save rejects null content")
    void saveRejectsNullContent() throws Exception {
        FileSystemCacheStore store = new FileSystemCacheStore(tempDir.resolve("cache"));

        assertThrows(NullPointerException.class, () -> store.save("abc.html", null));
    }
}
