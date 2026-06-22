package com.smarsh.cache.fetcher;

/**
 * Exception type for HTTP content-fetch failures.
 */
public class FetchException extends Exception {

    public FetchException(String message) {
        super(message);
    }

    public FetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
