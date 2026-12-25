package com.gresk.modules.artist.infrastructure.adapter.spotify;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.domain.port.out.profile.SpotifyArtistSearchPort;
import com.gresk.shared.infrastructure.spotify.SpotifyClient;
import com.gresk.shared.infrastructure.spotify.SpotifyDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpotifyArtistSearchAdapter implements SpotifyArtistSearchPort {

    private final SpotifyClient spotify;

    @Override
    public List<SpotifyArtistSuggestion> searchByName(String name, int limit) {
        try {
            SpotifyDto.SpotifyArtistSearchResponse response = spotify.searchArtists(name, limit);
            if (response == null || response.artists() == null || response.artists().items() == null) return List.of();
            return response.artists().items().stream().map(SpotifyArtistSearchAdapter::toSuggestion).toList();
        } catch (RuntimeException e) {   // red, límite de peticiones o circuito abierto: se da de alta sin vincular
            log.warn("Spotify artist search failed", e);
            return List.of();
        }
    }

    private static SpotifyArtistSuggestion toSuggestion(SpotifyDto.SpotifyArtistResultDTO artist) {
        boolean hasImage = artist.images() != null && !artist.images().isEmpty();
        return new SpotifyArtistSuggestion(artist.id(), artist.name(), hasImage ? artist.images().getFirst().url() : null,
                artist.genres() == null ? List.of() : artist.genres(), artist.popularity(),
                artist.followers() == null ? 0 : artist.followers().total());
    }
}
