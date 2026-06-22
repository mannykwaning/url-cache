package com.smarsh.cache.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CacheEntryTest {

    @Test
    @DisplayName("Constructor enforces non-null filename")
    void constructorRejectsNullFilename() {
        Instant fetchedAt = Instant.parse("2026-01-01T00:00:00Z");

        assertThrows(NullPointerException.class, () -> new CacheEntry(null, fetchedAt));
    }

    @Test
    @DisplayName("Constructor enforces non-null fetchedAt")
    void constructorRejectsNullFetchedAt() {
        assertThrows(NullPointerException.class, () -> new CacheEntry("abc123.html", null));
    }

    @Test
    @DisplayName("Getters return constructor values")
    void gettersReturnConstructorValues() {
        Instant fetchedAt = Instant.parse("2026-01-01T00:00:00Z");
        CacheEntry entry = new CacheEntry("abc123.html", fetchedAt);

        assertEquals("abc123.html", entry.getFilename());
        assertEquals(fetchedAt, entry.getFetchedAt());
    }

    @Test
    @DisplayName("equals and hashCode are value-based")
    void equalsAndHashCodeAreValueBased() {
        Instant fetchedAt = Instant.parse("2026-01-01T00:00:00Z");
        CacheEntry left = new CacheEntry("abc123.html", fetchedAt);
        CacheEntry right = new CacheEntry("abc123.html", fetchedAt);
        CacheEntry different = new CacheEntry("xyz789.html", fetchedAt);

        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertNotEquals(left, different);
    }

    @Test
    @DisplayName("toString includes key fields for debugging")
    void toStringContainsUsefulFields() {
        Instant fetchedAt = Instant.parse("2026-01-01T00:00:00Z");
        CacheEntry entry = new CacheEntry("abc123.html", fetchedAt);

        String text = entry.toString();

        assertNotNull(text);
        assertEquals(true, text.contains("abc123.html"));
        assertEquals(true, text.contains("2026-01-01T00:00:00Z"));
    }
}
