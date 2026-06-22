package com.smarsh.cache.fetcher;

/**
 * Contract for fetching page content from a URL.
 */
public interface ContentFetcher {

    /**
     * Fetches content for the given URL.
     *
     * @param url the absolute URL to fetch
     * @return response body as text
     * @throws FetchException when request fails or returns non-success status
     */
    String fetch(String url) throws FetchException;
}
