package com.gresk.modules.artist.infrastructure.adapter.spotify;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.domain.port.out.profile.SpotifyArtistSearchPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adaptador de infraestructura que implementa SpotifyArtistSearchPort.
 * Llama a la Spotify Web API para buscar artistas por nombre y mapea
 * la respuesta al DTO de aplicación.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpotifyArtistSearchAdapter implements SpotifyArtistSearchPort {

    private final SpotifyClient spotify;

    @Override
    public List<SpotifyArtistSuggestion> searchByName(String name, int limit) {
        try {
            SpotifyDto.SpotifyArtistSearchResponse response =
                    spotify.searchArtists(name, limit);

            if (response == null || response.artists() == null
                    || response.artists().items() == null) {
                return List.of();
            }

            return response.artists().items().stream()
                    .map(this::toDTO)
                    .toList();

        } catch (Exception e) {
            log.error("Spotify artist search failed for name '{}': {}", name, e.getMessage());
            return List.of();
        }
    }

    private SpotifyArtistSuggestion toDTO(SpotifyDto.SpotifyArtistResultDTO artist) {
        String imageUrl = (artist.images() != null && !artist.images().isEmpty())
                ? artist.images().get(0).url()
                : null;

        int followers = (artist.followers() != null) ? artist.followers().total() : 0;

        return new SpotifyArtistSuggestion(
                artist.id(),
                artist.name(),
                imageUrl,
                artist.genres() != null ? artist.genres() : List.of(),
                artist.popularity(),
                followers
        );
    }
}
