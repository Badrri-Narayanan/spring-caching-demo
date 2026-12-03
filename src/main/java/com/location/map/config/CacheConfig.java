package com.location.map.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.cache.CacheManagerCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot builds the {@link CaffeineCacheManager} from {@code spring.cache.caffeine.spec}. This registers
 * the caches named in {@code app.cache.ttl} with their own expiry, so each cache can live as long as its data
 * stays fresh.
 */
@Configuration
@EnableCaching
@EnableConfigurationProperties(AppCacheProperties.class)
public class CacheConfig {

    @Bean
    public CacheManagerCustomizer<CaffeineCacheManager> perCacheExpiry(AppCacheProperties properties) {
        return cacheManager -> properties.ttl().forEach((name, ttl) ->
                cacheManager.registerCustomCache(name, Caffeine.newBuilder()
                        .expireAfterWrite(ttl)
                        .maximumSize(properties.maximumSize())
                        .build()));
    }
}
