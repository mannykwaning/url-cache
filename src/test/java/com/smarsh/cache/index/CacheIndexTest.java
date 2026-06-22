package com.smarsh.cache.index;

import com.smarsh.cache.model.CacheEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheIndexTest {

    @Test
    @DisplayName("new index starts empty")
    void newIndexStartsEmpty() {
        CacheIndex index = new CacheIndex();

        assertTrue(index.isEmpty());
        assertEquals(0, index.size());
    }

    @Test
    @DisplayName("put and get roundtrip")
    void putAndGetRoundtrip() {
        CacheIndex index = new CacheIndex();
        CacheEntry entry = new CacheEntry("abc123.html", Instant.parse("2026-01-01T00:00:00Z"));

        index.put("https://example.com", entry);

        assertTrue(index.contains("https://example.com"));
        assertEquals(entry, index.get("https://example.com"));
        assertEquals(1, index.size());
    }

    @Test
    @DisplayName("get returns null for missing url")
    void getReturnsNullForMissingUrl() {
        CacheIndex index = new CacheIndex();

        assertFalse(index.contains("https://missing.com"));
        assertNull(index.get("https://missing.com"));
    }

    @Test
    @DisplayName("constructor copies initial map")
    void constructorCopiesInitialMap() {
        Map<String, CacheEntry> initial = Map.of(
                "https://example.com", new CacheEntry("x.html", Instant.parse("2026-01-01T00:00:00Z")));

        CacheIndex index = new CacheIndex(initial);

        assertEquals(1, index.size());
        assertNotNull(index.get("https://example.com"));
    }

    @Test
    @DisplayName("asMap is unmodifiable")
    void asMapIsUnmodifiable() {
        CacheIndex index = new CacheIndex();
        index.put("https://example.com", new CacheEntry("x.html", Instant.parse("2026-01-01T00:00:00Z")));

        Map<String, CacheEntry> view = index.asMap();

        assertThrows(UnsupportedOperationException.class,
                () -> view.put("https://another.com", new CacheEntry("y.html", Instant.now())));
    }

    @Test
    @DisplayName("null arguments are rejected")
    void nullArgumentsAreRejected() {
        CacheIndex index = new CacheIndex();

        assertThrows(NullPointerException.class, () -> new CacheIndex(null));
        assertThrows(NullPointerException.class, () -> index.contains(null));
        assertThrows(NullPointerException.class, () -> index.get(null));
        assertThrows(NullPointerException.class, () -> index.put(null,
                new CacheEntry("x.html", Instant.parse("2026-01-01T00:00:00Z"))));
        assertThrows(NullPointerException.class, () -> index.put("https://example.com", null));
    }
}
