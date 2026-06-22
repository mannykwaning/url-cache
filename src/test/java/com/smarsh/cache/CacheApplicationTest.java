package com.smarsh.cache;

import com.smarsh.cache.fetcher.ContentFetcher;
import com.smarsh.cache.fetcher.FetchException;
import com.smarsh.cache.index.CacheIndex;
import com.smarsh.cache.index.CacheIndexException;
import com.smarsh.cache.index.CacheIndexRepository;
import com.smarsh.cache.model.CacheEntry;
import com.smarsh.cache.store.CacheStore;
import com.smarsh.cache.store.CacheStoreException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CacheApplicationTest {

    @Mock
    private ContentFetcher fetcher;

    @Mock
    private CacheStore store;

    @Mock
    private CacheIndexRepository repository;

    private CacheApplication app;

    @BeforeEach
    void setUp() {
        app = new CacheApplication(fetcher, store, repository);
    }

    @Test
    @DisplayName("Cache MISS: fetches from web, saves, and indexes")
    void cacheMissFetchesSavesAndIndexes() throws Exception {
        String url = "https://example.com";
        String content = "<html>page</html>";

        CacheIndex emptyIndex = new CacheIndex();
        when(repository.load()).thenReturn(emptyIndex);
        when(fetcher.fetch(url)).thenReturn(content);

        app.run(url);

        verify(repository, times(1)).load();
        verify(fetcher, times(1)).fetch(url);
        verify(store, times(1)).save(anyString(), any(String.class));
        verify(repository, times(1)).save(any(CacheIndex.class));
    }

    @Test
    @DisplayName("Cache HIT: loads from store without fetching")
    void cacheHitLoadsWithoutFetching() throws Exception {
        String url = "https://example.com";
        String filename = "abc123.html";
        String content = "<html>cached</html>";

        CacheIndex index = new CacheIndex();
        CacheEntry entry = new CacheEntry(filename, Instant.parse("2026-01-01T00:00:00Z"));
        index.put(url, entry);

        when(repository.load()).thenReturn(index);
        when(store.load(filename)).thenReturn(content);

        app.run(url);

        verify(repository, times(1)).load();
        verify(fetcher, never()).fetch(anyString());
        verify(store, never()).save(anyString(), anyString());
        verify(store, times(1)).load(filename);
        verify(repository, times(1)).save(any(CacheIndex.class));
    }

    @Test
    @DisplayName("Handles fetch failure by propagating exception")
    void handlesFetchFailure() throws Exception {
        String url = "https://example.com";

        CacheIndex emptyIndex = new CacheIndex();
        when(repository.load()).thenReturn(emptyIndex);
        when(fetcher.fetch(url)).thenThrow(new FetchException("Network error"));

        assertThrows(RuntimeException.class, () -> app.run(url));

        verify(fetcher, times(1)).fetch(url);
        verify(store, never()).save(anyString(), anyString());
    }

    @Test
    @DisplayName("Handles store load failure by propagating exception")
    void handlesStoreLoadFailure() throws Exception {
        String url = "https://example.com";
        String filename = "abc123.html";

        CacheIndex index = new CacheIndex();
        CacheEntry entry = new CacheEntry(filename, Instant.parse("2026-01-01T00:00:00Z"));
        index.put(url, entry);

        when(repository.load()).thenReturn(index);
        when(store.load(filename)).thenThrow(new CacheStoreException("Disk error"));

        assertThrows(RuntimeException.class, () -> app.run(url));

        verify(store, times(1)).load(filename);
    }

    @Test
    @DisplayName("Rejects null or blank URL")
    void rejectsNullOrBlankUrl() {
        assertThrows(IllegalArgumentException.class, () -> app.run(null));
        assertThrows(IllegalArgumentException.class, () -> app.run("   "));
    }

    @Test
    @DisplayName("Handles index load failure gracefully by treating as empty")
    void handlesIndexLoadFailureGracefully() throws Exception {
        String url = "https://example.com";
        String content = "<html>fetched</html>";

        when(repository.load()).thenThrow(new CacheIndexException("Corrupted index"));
        when(fetcher.fetch(url)).thenReturn(content);

        app.run(url);

        verify(fetcher, times(1)).fetch(url);
        verify(store, times(1)).save(anyString(), any(String.class));
    }
}
