package com.gresk.shared.infrastructure.musicbrainz;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Entrada única a MusicBrainz, que solo admite una petición por segundo: cada reintento también gasta
 * turno. Sin caché: lo que encuentra se guarda en el perfil del artista.
 * Ver {@code docs/engineering/external-clients.md}.
 */
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(MusicBrainzProperties.class)
public class MusicBrainzClient {

    private final MusicBrainzApiClient api;
    private final MusicBrainzProperties properties;

    @RateLimiter(name = "musicbrainz")
    @CircuitBreaker(name = "musicbrainz")
    @Retry(name = "musicbrainz")
    public MusicBrainzDto.ArtistSearchResponse searchArtists(String artistName, int limit) {
        return api.searchArtists(properties.userAgent(), "artist:" + artistName, "json", limit);
    }
}
