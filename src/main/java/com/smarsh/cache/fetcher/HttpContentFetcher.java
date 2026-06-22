package com.smarsh.cache.fetcher;

import com.smarsh.cache.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

/**
 * HTTP implementation of ContentFetcher based on java.net.http.HttpClient.
 */
public class HttpContentFetcher implements ContentFetcher {

    private static final Logger logger = LoggerFactory.getLogger(HttpContentFetcher.class);

    private final HttpClient httpClient;
    private final Duration readTimeout;

    /**
     * Creates a fetcher using app-configured timeout values.
     */
    public HttpContentFetcher(AppConfig appConfig) {
        Objects.requireNonNull(appConfig, "appConfig cannot be null");

        this.readTimeout = Duration.ofSeconds(appConfig.getHttpReadTimeoutSeconds());
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(appConfig.getHttpConnectTimeoutSeconds()))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Constructor for tests where a custom HttpClient is injected.
     */
    public HttpContentFetcher(HttpClient httpClient, Duration readTimeout) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient cannot be null");
        this.readTimeout = Objects.requireNonNull(readTimeout, "readTimeout cannot be null");
    }

    @Override
    public String fetch(String url) throws FetchException {
        URI uri = toValidUri(url);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .timeout(readTimeout)
                .header("Accept", "text/html,application/xhtml+xml;q=0.9,*/*;q=0.8")
                .header("User-Agent", "url-cache/1.0")
                .build();

        logger.debug("Fetching URL from web: {}", uri);

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            if (statusCode < 200 || statusCode >= 300) {
                throw new FetchException("Non-success HTTP status " + statusCode + " for URL: " + uri);
            }

            logger.info("Fetched URL successfully with status {}: {}", statusCode, uri);
            return response.body();
        } catch (IOException ex) {
            throw new FetchException("I/O error fetching URL: " + uri, ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new FetchException("Fetch interrupted for URL: " + uri, ex);
        }
    }

    private URI toValidUri(String rawUrl) throws FetchException {
        if (rawUrl == null || rawUrl.trim().isEmpty()) {
            throw new FetchException("URL cannot be null or empty");
        }

        String trimmed = rawUrl.trim();
        try {
            URI uri = new URI(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null ||
                    (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                throw new FetchException("URL must start with http:// or https:// : " + trimmed);
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new FetchException("URL must contain a valid host: " + trimmed);
            }
            return uri;
        } catch (URISyntaxException ex) {
            throw new FetchException("Invalid URL syntax: " + trimmed, ex);
        }
    }
}
