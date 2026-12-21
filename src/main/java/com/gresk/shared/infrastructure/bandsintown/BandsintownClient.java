package com.gresk.shared.infrastructure.bandsintown;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Entrada única a Bandsintown, con reintento y circuit breaker. Sin caché: solo la usa el job que
 * guarda la evolución de cada artista. Ver {@code docs/engineering/external-clients.md}.
 */
@Component
@RequiredArgsConstructor
@CircuitBreaker(name = "bandsintown")
@Retry(name = "bandsintown")
public class BandsintownClient {

    private final BandsintownApiClient api;
    private final BandsintownConfig    config;

    public BandsintownDto.ArtistResponse getArtist(String artistName) {
        return api.getArtist(artistName, config.getAppId());
    }
}
