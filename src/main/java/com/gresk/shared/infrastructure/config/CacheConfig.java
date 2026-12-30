package com.gresk.shared.infrastructure.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * Cachés en memoria con caducidad y tamaño máximo. La caché va por fuera de los demás aspectos
 * ({@code order = 0}): un dato guardado se sirve sin abrir transacción y aunque el circuit breaker del
 * proveedor esté abierto.
 */
@Configuration
@EnableCaching(order = 0)
public class CacheConfig {

    private static final int MAX_ENTRIES = 2_000;

    /** El de por defecto. Un módulo con otras necesidades declara el suyo y lo nombra en {@code @Cacheable}. */
    @Bean
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(expiringAfter(Duration.ofHours(1)));
        manager.registerCustomCache("spotifyArtistSearch", expiringAfter(Duration.ofMinutes(15)).build());
        manager.registerCustomCache("spotifyTopTracks", expiringAfter(Duration.ofHours(6)).build());
        manager.registerCustomCache("shownArtists", expiringAfter(Duration.ofDays(1)).build());
        return manager;
    }

    private static Caffeine<Object, Object> expiringAfter(Duration ttl) {
        return Caffeine.newBuilder().maximumSize(MAX_ENTRIES).expireAfterWrite(ttl);
    }
}
