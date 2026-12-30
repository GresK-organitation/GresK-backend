package com.gresk.modules.artist.infrastructure.web.dto.profile;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record SpotifyArtistSuggestionResponse(
        String spotifyArtistId, String name, String imageUrl, List<String> genres,
        @Schema(description = "De 0 a 100, según Spotify", example = "38") int popularity, int followers) {

    public static SpotifyArtistSuggestionResponse of(SpotifyArtistSuggestion artist) {
        return new SpotifyArtistSuggestionResponse(artist.spotifyArtistId(), artist.name(), artist.imageUrl(), artist.genres(),
                artist.popularity(), artist.followers());
    }
}
