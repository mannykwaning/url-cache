package com.smarsh.cache.store;

/**
 * Contract for storing and retrieving cached page content.
 */
public interface CacheStore {

    /**
     * Saves content under the provided filename.
     *
     * @param filename target file name inside the cache directory
     * @param content  page content to persist
     * @throws CacheStoreException if save fails
     */
    void save(String filename, String content) throws CacheStoreException;

    /**
     * Loads cached content by filename.
     *
     * @param filename file name inside the cache directory
     * @return cached content as text
     * @throws CacheStoreException if load fails
     */
    String load(String filename) throws CacheStoreException;

    /**
     * Checks whether a cached file exists.
     *
     * @param filename file name inside the cache directory
     * @return true when file exists
     */
    boolean exists(String filename);
}
