package com.location.map.config;

import java.time.Duration;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Per-cache expiry, bound from {@code app.cache.*}.
 *
 * @param maximumSize upper bound on entries in each cache listed in {@code ttl}
 * @param ttl         cache name to expire-after-write duration
 */
@ConfigurationProperties("app.cache")
public record AppCacheProperties(@DefaultValue("1000") long maximumSize, Map<String, Duration> ttl) {

    public AppCacheProperties {
        ttl = ttl == null ? Map.of() : Map.copyOf(ttl);
    }
}
