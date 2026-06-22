package com.smarsh.cache.index;

import com.smarsh.cache.model.CacheEntry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * In-memory index mapping URL -> CacheEntry.
 */
public class CacheIndex {

    private final Map<String, CacheEntry> entries;

    public CacheIndex() {
        this.entries = new HashMap<>();
    }

    public CacheIndex(Map<String, CacheEntry> initialEntries) {
        Objects.requireNonNull(initialEntries, "initialEntries cannot be null");
        this.entries = new HashMap<>(initialEntries);
    }

    public boolean contains(String url) {
        Objects.requireNonNull(url, "url cannot be null");
        return entries.containsKey(url);
    }

    public CacheEntry get(String url) {
        Objects.requireNonNull(url, "url cannot be null");
        return entries.get(url);
    }

    public void put(String url, CacheEntry entry) {
        Objects.requireNonNull(url, "url cannot be null");
        Objects.requireNonNull(entry, "entry cannot be null");
        entries.put(url, entry);
    }

    public int size() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public Map<String, CacheEntry> asMap() {
        return Collections.unmodifiableMap(entries);
    }
}
