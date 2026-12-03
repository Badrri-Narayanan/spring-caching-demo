# Spring Caching Demo

A small Spring Boot 3 API for countries and cities that shows Spring's cache abstraction with
[Caffeine](https://github.com/ben-manes/caffeine) as the cache provider and SQLite as the database.
Nothing to install apart from Java 21: the database is a local file that is created and seeded on first start.

## Run it

```bash
./gradlew bootRun
```

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- The database is written to `location.db` in the working directory. Set `DB_PATH` to put it elsewhere.
- `src/main/resources/schema.sql` and `data.sql` run on every start and are idempotent.

Run the tests with `./gradlew test`.

## What each endpoint demonstrates

Slow lookups sleep for `app.simulated-latency` (3 seconds by default), so a cache hit is easy to spot:
call an endpoint twice and the second call returns at once. The service logs `... using DB` on every miss.

| Endpoint | Annotation | What to observe |
| --- | --- | --- |
| `GET /countries` | `@Cacheable("all-countries")` | First call takes 3s, later calls are instant until the entry expires (10 min). |
| `GET /country?countryCode=IN` | `@Cacheable(value = "country", unless = "#result.code == 'US'")` | Cached for every country except `US`. `unless` is checked against the **result**, after the method runs. |
| `GET /country/capital?countryCode=IN` | `@Cacheable(value = "addresses", condition = "#countryCode == 'IN'")` | Cached for `IN` only. `condition` is checked against the **arguments**, before the method runs. |
| `GET /cities/country?countryCode=FR` | `@Cacheable("cities")` | Cached, with a short 30s expiry. |
| `POST /country/visit?countryCode=JP` | `@CacheEvict(value = "countries-visited", allEntries = true)` | Records a visit and evicts the cached visited list. |
| `GET /countries/fetch-visited` | `@Cacheable("countries-visited")` | Cached list of visited countries, rebuilt after each visit. |
| `GET /cities` | none | Not cached, for comparison. |

Country codes are case-insensitive: they are trimmed and upper-cased before they reach the cache, so `in`
and `IN` share one cache entry. Unknown countries and missing capitals return `404` as a
[problem detail](https://www.rfc-editor.org/rfc/rfc9457); blank codes return `400`.

### Why `@CacheEvict` and not `@CachePut` for visits

`@CachePut` stores the annotated method's own return value under the method's own key. On `visitCountry`
it would cache the string `"Visited Japan successfully"` under the key `JP`, and it would never touch the
list cached by `countriesVisited()`. Evicting the list is the correct way to keep it fresh.

## Cache configuration

The caches are Caffeine caches with their own expiry, set in `application.properties`:

```properties
app.cache.maximum-size=1000
app.cache.ttl.all-countries=10m
app.cache.ttl.country=1h
app.cache.ttl.addresses=1h
app.cache.ttl.countries-visited=5m
app.cache.ttl.cities=30s
```

`CacheConfig` registers each named cache with its expiry. Any other cache name falls back to
`spring.cache.caffeine.spec`.

## Caveats

- Cached values are JPA entities, and Caffeine stores them by reference: a caller that changes a returned
  object changes the cached copy too. Real services usually cache immutable DTOs or records.
- The visited list is kept in memory, so it is shared by every caller and cleared on restart.
