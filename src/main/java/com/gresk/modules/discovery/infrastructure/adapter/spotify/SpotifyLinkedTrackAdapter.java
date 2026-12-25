package com.gresk.modules.discovery.infrastructure.adapter.spotify;

import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.port.out.ArtistLinkedTrackPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Saca la canción de las más escuchadas del artista en Spotify, que no tiene ninguna consulta para varios artistas a la vez: se piden en
 * paralelo para que la espera no crezca con el número de resultados. Si Spotify falla, la tarjeta sale sin canción.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpotifyLinkedTrackAdapter implements ArtistLinkedTrackPort {

    private final SpotifyClient spotify;

    @Override
    public Map<String, LinkedTrack> findTopTracks(Collection<String> spotifyArtistIds) {
        Map<String, LinkedTrack> tracks = new ConcurrentHashMap<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            spotifyArtistIds.forEach(id -> executor.execute(() -> findTopTrack(id).ifPresent(track -> tracks.put(id, track))));
        }
        return tracks;
    }

    private Optional<LinkedTrack> findTopTrack(String spotifyArtistId) {
        try {
            return spotify.topTracks(spotifyArtistId).tracks().stream()
                    .filter(track -> track.previewUrl() != null && !track.previewUrl().isBlank())
                    .findFirst().map(track -> new LinkedTrack(track.name(), track.previewUrl()));
        } catch (RuntimeException e) {
            log.warn("No se han podido pedir a Spotify las canciones del artista {}", spotifyArtistId, e);
            return Optional.empty();
        }
    }
}
