package com.smarsh.cache.store;

/**
 * Exception type for cache store read/write failures.
 */
public class CacheStoreException extends Exception {

    public CacheStoreException(String message) {
        super(message);
    }

    public CacheStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
