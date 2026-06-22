# URL Cache

A Java CLI application that fetches HTML page content from the web and caches it locally.
Subsequent runs for the same URL are served from the local cache — no network call is made.

## Requirements

- Java 19+
- Maven 3.6+

## Project Structure

```
url-cache/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/smarsh/cache/
│   │   │   ├── Main.java                      # Entry point, CLI arg parsing
│   │   │   ├── CacheApplication.java          # Orchestrates the full flow
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java             # Loads properties / env vars
│   │   │   ├── model/
│   │   │   │   └── CacheEntry.java            # Value object: filename + fetchedAt
│   │   │   ├── fetcher/
│   │   │   │   ├── ContentFetcher.java        # Interface
│   │   │   │   └── HttpContentFetcher.java    # HttpClient implementation
│   │   │   ├── store/
│   │   │   │   ├── CacheStore.java            # Interface
│   │   │   │   └── FileSystemCacheStore.java  # java.nio.file implementation
│   │   │   └── index/
│   │   │       ├── CacheIndex.java            # In-memory HashMap wrapper
│   │   │       └── CacheIndexRepository.java  # Reads/writes cache-index.json
│   │   └── resources/
│   │       ├── application.properties         # Runtime configuration
│   │       └── logback.xml                    # Logging configuration
│   └── test/
│       └── java/com/smarsh/cache/
│           ├── MainTest.java
│           ├── CacheApplicationTest.java
│           ├── HttpContentFetcherTest.java
│           ├── FileSystemCacheStoreTest.java
│           ├── CacheIndexTest.java
│           └── CacheIndexRepositoryTest.java
└── cache/                                     # Runtime cache directory (gitignored)
    ├── cache-index.json
    └── <sha256-of-url>.html
```

## Build

```bash
# Compile and run tests
mvn clean verify

# Build fat JAR (includes all dependencies)
mvn clean package
```

## Run

```bash
# First run — cache MISS: fetches from web and saves locally
java -jar target/url-cache.jar https://example.com

# Second run — cache HIT: reads from local file
java -jar target/url-cache.jar https://example.com
```

## Configuration

Settings are loaded from `src/main/resources/application.properties`.
Any property can be overridden with an environment variable:

| Property | Env Variable | Default |
|---|---|---|
| `cache.dir` | `CACHE_DIR` | `./cache` |
| `cache.index.filename` | `CACHE_INDEX_FILENAME` | `cache-index.json` |
| `http.connect.timeout.seconds` | `HTTP_CONNECT_TIMEOUT_SECONDS` | `10` |
| `http.read.timeout.seconds` | `HTTP_READ_TIMEOUT_SECONDS` | `30` |

```bash
# Example: override cache directory
CACHE_DIR=/tmp/my-cache java -jar target/url-cache.jar https://example.com
```

## Dependencies

| Library | Purpose |
|---|---|
| `jackson-databind` | JSON serialization of the cache index |
| `jackson-datatype-jsr310` | Jackson support for `java.time.Instant` |
| `slf4j-api` + `logback-classic` | Structured logging |
| `junit-jupiter` | JUnit 5 unit testing |
| `mockito-core` + `mockito-junit-jupiter` | Interface mocking in tests |

## Assumptions

See [DEV_PLAN.md](../DEV_PLAN.md) for the full list of assumptions and design decisions.
