package com.smarsh.cache.fetcher;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HttpContentFetcherTest {

    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    @Test
    @DisplayName("fetch returns response body for 2xx status")
    void fetchReturnsBodyForSuccessStatus() throws Exception {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("<html>ok</html>");

        String result = fetcher.fetch("https://example.com");

        assertEquals("<html>ok</html>", result);
    }

    @Test
    @DisplayName("fetch throws for non-2xx status")
    void fetchThrowsForNonSuccessStatus() throws Exception {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(404);

        FetchException ex = assertThrows(FetchException.class,
                () -> fetcher.fetch("https://example.com/not-found"));

        assertTrue(ex.getMessage().contains("Non-success HTTP status 404"));
    }

    @Test
    @DisplayName("fetch wraps IOException as FetchException")
    void fetchWrapsIoException() throws Exception {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenThrow(new IOException("network down"));

        FetchException ex = assertThrows(FetchException.class,
                () -> fetcher.fetch("https://example.com"));

        assertTrue(ex.getMessage().contains("I/O error fetching URL"));
        assertTrue(ex.getCause() instanceof IOException);
    }

    @Test
    @DisplayName("fetch restores interrupt flag when interrupted")
    void fetchRestoresInterruptFlagWhenInterrupted() throws Exception {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenThrow(new InterruptedException("interrupted"));

        try {
            FetchException ex = assertThrows(FetchException.class,
                    () -> fetcher.fetch("https://example.com"));

            assertTrue(ex.getMessage().contains("Fetch interrupted"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            // Clear interrupted status so it does not leak into other tests.
            Thread.interrupted();
        }
    }

    @Test
    @DisplayName("fetch rejects null or blank URL")
    void fetchRejectsNullOrBlankUrl() {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        assertThrows(FetchException.class, () -> fetcher.fetch(null));
        assertThrows(FetchException.class, () -> fetcher.fetch("   "));
    }

    @Test
    @DisplayName("fetch rejects unsupported URL schemes")
    void fetchRejectsUnsupportedScheme() {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        FetchException ex = assertThrows(FetchException.class,
                () -> fetcher.fetch("ftp://example.com"));

        assertTrue(ex.getMessage().contains("http:// or https://"));
    }

    @Test
    @DisplayName("fetch rejects URLs without a valid host")
    void fetchRejectsMissingHost() {
        HttpContentFetcher fetcher = new HttpContentFetcher(httpClient, Duration.ofSeconds(5));

        FetchException ex = assertThrows(FetchException.class,
                () -> fetcher.fetch("https:///path-only"));

        assertTrue(ex.getMessage().contains("valid host"));
    }
}
