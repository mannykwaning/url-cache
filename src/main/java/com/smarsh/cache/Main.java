package com.smarsh.cache;

import com.smarsh.cache.config.AppConfig;
import com.smarsh.cache.fetcher.HttpContentFetcher;
import com.smarsh.cache.index.CacheIndexRepository;
import com.smarsh.cache.store.FileSystemCacheStore;
import com.smarsh.cache.store.CacheStoreException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point for the URL Cache application.
 *
 * Usage:
 * java -jar url-cache.jar <url>
 *
 * Example:
 * java -jar url-cache.jar https://example.com
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            logger.info("URL Cache application starting");

            // Validate args
            if (args.length == 0) {
                System.err.println("Usage: java -jar url-cache.jar <url>");
                System.err.println("Example: java -jar url-cache.jar https://example.com");
                System.exit(1);
            }

            String url = args[0];

            // Load configuration
            AppConfig config = new AppConfig();
            logger.info("Configuration loaded: cacheDir={}", config.getCacheDir());

            // Create dependencies
            HttpContentFetcher fetcher = new HttpContentFetcher(config);
            FileSystemCacheStore store = new FileSystemCacheStore(config);
            CacheIndexRepository repository = new CacheIndexRepository(config);

            // Run application
            CacheApplication app = new CacheApplication(fetcher, store, repository);
            app.run(url);

            logger.info("URL Cache application completed successfully");
        } catch (CacheStoreException ex) {
            logger.error("Cache store error", ex);
            System.err.println("ERROR: " + ex.getMessage());
            System.exit(1);
        } catch (Exception ex) {
            logger.error("Unexpected error", ex);
            System.err.println("ERROR: " + ex.getMessage());
            System.exit(1);
        }
    }
}
