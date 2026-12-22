package com.gresk.modules.user.domain.model;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.recommendation.RecommendationLabel;

/**
 * Una canción recomendada y por qué.
 *
 * @param isGresKArtist si quien la canta está dado de alta en GresK
 */
public record MusicRecommendation(String trackName, String artistName, String spotifyUrl, String imageUrl, MusicGenre genre,
                                  RecommendationLabel label, boolean isGresKArtist) {

    public static MusicRecommendation of(Track track, MusicGenre genre, RecommendationLabel label, boolean isGresKArtist) {
        return new MusicRecommendation(track.name(), track.artistName(), track.spotifyUrl(), track.imageUrl(), genre, label, isGresKArtist);
    }

    public MusicRecommendation withDefaultImage(String defaultImageUrl) {
        if (imageUrl != null && !imageUrl.isBlank()) return this;
        return new MusicRecommendation(trackName, artistName, spotifyUrl, defaultImageUrl, genre, label, isGresKArtist);
    }
}
