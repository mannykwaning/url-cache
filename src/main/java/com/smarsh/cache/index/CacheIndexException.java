package com.smarsh.cache.index;

/**
 * Exception type for cache-index read/write failures.
 */
public class CacheIndexException extends Exception {

    public CacheIndexException(String message) {
        super(message);
    }

    public CacheIndexException(String message, Throwable cause) {
        super(message, cause);
    }
}
