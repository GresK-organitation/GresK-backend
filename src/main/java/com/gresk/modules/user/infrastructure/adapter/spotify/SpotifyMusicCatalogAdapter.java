package com.gresk.modules.user.infrastructure.adapter.spotify;

import com.gresk.modules.user.domain.model.Track;
import com.gresk.modules.user.domain.port.out.MusicCatalogPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpotifyMusicCatalogAdapter implements MusicCatalogPort {

    private final SpotifyClient spotify;

    @Override
    public List<Track> search(String query, int limit) {
        try {
            SpotifyDto.SpotifySearchResponse response = spotify.searchTracks(query, limit);
            if (response == null || response.tracks() == null || response.tracks().items() == null) return List.of();
            return response.tracks().items().stream().map(SpotifyMusicCatalogAdapter::toTrack).toList();
        } catch (FeignException | CallNotPermittedException e) {
            log.warn("Spotify no responde a la búsqueda [{}]: {}", query, e.getMessage());
            return List.of();
        }
    }

    private static Track toTrack(SpotifyDto.SpotifyTrackDTO track) {
        return new Track(
                track.name(),
                track.artists() == null || track.artists().isEmpty() ? "Unknown Artist" : track.artists().getFirst().name(),
                track.externalUrls() == null ? "#" : track.externalUrls().getOrDefault("spotify", "#"),
                track.album() == null || track.album().images() == null || track.album().images().isEmpty()
                        ? null : track.album().images().getFirst().url(),
                track.popularity());
    }
}
