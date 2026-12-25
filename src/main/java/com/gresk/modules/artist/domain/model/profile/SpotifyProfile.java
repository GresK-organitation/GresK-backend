package com.gresk.modules.artist.domain.model.profile;

import java.util.List;

/**
 * Vinculación opcional de un artista con su perfil de Spotify.
 *
 * @param artistId    {@code null} si no está vinculado, y entonces los demás datos también faltan
 * @param imageUrl    {@code null} si el perfil no tiene foto
 */
public record SpotifyProfile(String artistId, String spotifyName, String imageUrl, List<String> genres) {

    public SpotifyProfile {
        if (artistId == null || artistId.isBlank()) {
            artistId = null;
            spotifyName = null;
            imageUrl = null;
            genres = null;
        }
        genres = genres == null ? List.of() : List.copyOf(genres);
    }

    public static SpotifyProfile of(String artistId, String spotifyName, String imageUrl, List<String> genres) {
        return new SpotifyProfile(artistId, spotifyName, imageUrl, genres);
    }

    public boolean isLinked() {
        return artistId != null;
    }
}
