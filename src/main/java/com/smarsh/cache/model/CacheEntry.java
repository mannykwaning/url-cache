package com.smarsh.cache.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable value object representing a single entry in the cache index.
 *
 * <p>
 * Each URL maps to a CacheEntry containing:
 * <ul>
 * <li>The local filename where the cached content is stored (SHA-256 hash of
 * URL + .html)</li>
 * <li>The exact timestamp when the content was first fetched from the web</li>
 * </ul>
 *
 * <p>
 * This object is serialized/deserialized by Jackson to/from the
 * cache-index.json file.
 */
public class CacheEntry {

    @JsonProperty("filename")
    private final String filename;

    @JsonProperty("fetchedAt")
    private final Instant fetchedAt;

    /**
     * Constructs a CacheEntry.
     *
     * @param filename  The name of the file where cached content is stored (SHA-256
     *                  hex + .html)
     * @param fetchedAt The timestamp when content was fetched from the web
     * @throws NullPointerException if either argument is null
     */
    @JsonCreator
    public CacheEntry(
            @JsonProperty("filename") String filename,
            @JsonProperty("fetchedAt") Instant fetchedAt) {
        this.filename = Objects.requireNonNull(filename, "filename cannot be null");
        this.fetchedAt = Objects.requireNonNull(fetchedAt, "fetchedAt cannot be null");
    }

    /**
     * Returns the filename where cached content is stored.
     *
     * @return filename (SHA-256 hex of URL + .html)
     */
    public String getFilename() {
        return filename;
    }

    /**
     * Returns the exact timestamp when content was fetched from the web.
     *
     * @return fetchedAt as an Instant (ISO-8601 UTC)
     */
    public Instant getFetchedAt() {
        return fetchedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof CacheEntry))
            return false;
        CacheEntry that = (CacheEntry) o;
        return Objects.equals(filename, that.filename) &&
                Objects.equals(fetchedAt, that.fetchedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filename, fetchedAt);
    }

    @Override
    public String toString() {
        return "CacheEntry{" +
                "filename='" + filename + '\'' +
                ", fetchedAt=" + fetchedAt +
                '}';
    }
}
