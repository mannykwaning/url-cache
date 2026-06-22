package com.smarsh.cache;

import com.smarsh.cache.fetcher.ContentFetcher;
import com.smarsh.cache.fetcher.FetchException;
import com.smarsh.cache.index.CacheIndex;
import com.smarsh.cache.index.CacheIndexException;
import com.smarsh.cache.index.CacheIndexRepository;
import com.smarsh.cache.model.CacheEntry;
import com.smarsh.cache.store.CacheStore;
import com.smarsh.cache.store.CacheStoreException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Objects;

/**
 * Orchestrates the cache workflow: check index → fetch or load → print → save.
 */
public class CacheApplication {

    private static final Logger logger = LoggerFactory.getLogger(CacheApplication.class);

    private final ContentFetcher contentFetcher;
    private final CacheStore cacheStore;
    private final CacheIndexRepository indexRepository;

    public CacheApplication(
            ContentFetcher contentFetcher,
            CacheStore cacheStore,
            CacheIndexRepository indexRepository) {
        this.contentFetcher = Objects.requireNonNull(contentFetcher, "contentFetcher cannot be null");
        this.cacheStore = Objects.requireNonNull(cacheStore, "cacheStore cannot be null");
        this.indexRepository = Objects.requireNonNull(indexRepository, "indexRepository cannot be null");
    }

    public void run(String url) throws Exception {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }

        String trimmedUrl = url.trim();
        logger.info("Starting cache application for URL: {}", trimmedUrl);

        // Load cache index from disk
        CacheIndex index;
        try {
            index = indexRepository.load();
            logger.debug("Cache index loaded, {} entries", index.size());
        } catch (CacheIndexException ex) {
            logger.warn("Failed to load cache index; treating as empty cache", ex);
            index = new CacheIndex();
        }

        // Check if URL is in cache
        CacheEntry cacheEntry = index.get(trimmedUrl);

        String pageContent;
        if (cacheEntry != null) {
            // Cache HIT: load from store
            logger.info("Cache HIT for URL: {}", trimmedUrl);
            try {
                pageContent = cacheStore.load(cacheEntry.getFilename());
            } catch (CacheStoreException ex) {
                throw new RuntimeException("Failed to load cached content: " + trimmedUrl, ex);
            }
        } else {
            // Cache MISS: fetch from web
            logger.info("Cache MISS for URL: {}", trimmedUrl);
            try {
                pageContent = contentFetcher.fetch(trimmedUrl);
            } catch (FetchException ex) {
                throw new RuntimeException("Failed to fetch URL from web: " + trimmedUrl, ex);
            }

            // Generate filename from URL hash
            String filename = generateFilenameFromUrl(trimmedUrl);

            // Save to store
            try {
                cacheStore.save(filename, pageContent);
                logger.debug("Cached content saved to file: {}", filename);
            } catch (CacheStoreException ex) {
                throw new RuntimeException("Failed to save cached content: " + trimmedUrl, ex);
            }

            // Create and store cache entry
            cacheEntry = new CacheEntry(filename, Instant.now());
            index.put(trimmedUrl, cacheEntry);
            logger.debug("Cache entry created: {}", cacheEntry);
        }

        // Print output
        printResult(trimmedUrl, cacheEntry, pageContent);

        // Save updated index to disk
        try {
            indexRepository.save(index);
            logger.debug("Cache index saved to disk");
        } catch (CacheIndexException ex) {
            logger.error("Failed to save cache index; index will not persist", ex);
        }

        logger.info("Cache application completed successfully for URL: {}", trimmedUrl);
    }

    private String generateFilenameFromUrl(String url) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString() + ".html";
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate filename for URL: " + url, ex);
        }
    }

    private void printResult(String url, CacheEntry entry, String content) {
        System.out.println("=== Cache Result ===");
        System.out.println("Fetched At: " + entry.getFetchedAt());
        System.out.println("URL: " + url);
        System.out.println("Content:");
        System.out.println(content);
        System.out.println("====================");
    }
}
