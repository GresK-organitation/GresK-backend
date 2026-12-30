package com.gresk.shared.infrastructure.spotify;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * Entrada única a Spotify: pone el token, reintenta una vez los fallos pasajeros y corta las llamadas
 * mientras Spotify no responde. Las lecturas que ve el usuario se guardan en caché, también con el
 * circuito abierto.
 *
 * <p>Si falla lanza excepción: cada adaptador decide cómo degradar (sin recomendaciones, sin
 * sugerencias o sin canción). Ver {@code docs/engineering/external-clients.md}.
 */
@Component
@RequiredArgsConstructor
@CircuitBreaker(name = "spotify")
@Retry(name = "spotify")
public class SpotifyClient {

    /** Catálogo centrado en España. */
    private static final String MARKET = "ES";

    private final SpotifyApiClient    api;
    private final SpotifyTokenService tokens;

    @Cacheable("spotifyTrackSearch")
    public SpotifyDto.SpotifySearchResponse searchTracks(String query, int limit) {
        return withToken(token -> api.searchTracks(token, query, "track", MARKET, limit));
    }

    @Cacheable("spotifyArtistSearch")
    public SpotifyDto.SpotifyArtistSearchResponse searchArtists(String name, int limit) {
        return withToken(token -> api.searchArtists(token, name, "artist", limit));
    }

    @Cacheable("spotifyTopTracks")
    public SpotifyDto.ArtistTopTracksResponse topTracks(String spotifyArtistId) {
        return withToken(token -> api.getArtistTopTracks(token, spotifyArtistId, MARKET));
    }

    /** Sin caché: lo usa el job que guarda la evolución de las métricas. */
    public SpotifyDto.ArtistDetailResponse artistDetail(String spotifyArtistId) {
        return withToken(token -> api.getArtistDetail(token, spotifyArtistId));
    }

    /** Sin caché, igual que {@link #artistDetail}. */
    public SpotifyDto.AlbumSearchResponse latestAlbums(String spotifyArtistId, int limit) {
        return withToken(token -> api.getLatestAlbums(token, spotifyArtistId, limit, "album,single"));
    }

    /** Spotify puede anular un token antes de tiempo: ante un 401 se pide otro y se prueba una vez más. */
    private <T> T withToken(Function<String, T> call) {
        String token = tokens.getBearerToken();
        try {
            return call.apply(token);
        } catch (FeignException.Unauthorized e) {
            tokens.discard(token);
            return call.apply(tokens.getBearerToken());
        }
    }
}
