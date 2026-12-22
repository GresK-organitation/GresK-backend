package com.gresk.modules.user.infrastructure.adapter.cache;

import com.gresk.modules.user.domain.port.out.ShownArtistsPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Lo recuerda un día y en memoria: si se pierde, lo peor que pasa es repetir una recomendación. */
@Component
@RequiredArgsConstructor
public class CacheShownArtistsAdapter implements ShownArtistsPort {

    private static final String CACHE_NAME = "shownArtists";

    private final CacheManager cacheManager;

    @Override
    @SuppressWarnings("unchecked")
    public Set<String> getShownIds(UUID userId) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        Set<String> shown = cache == null ? null : cache.get(userId, Set.class);
        return shown == null ? Set.of() : shown;
    }

    @Override
    public void markShown(UUID userId, Set<String> spotifyArtistIds) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        if (cache == null) return;
        Set<String> merged = new HashSet<>(getShownIds(userId));
        merged.addAll(spotifyArtistIds);
        cache.put(userId, merged);
    }
}
