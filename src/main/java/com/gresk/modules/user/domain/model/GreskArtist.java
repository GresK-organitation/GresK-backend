package com.gresk.modules.user.domain.model;

import com.gresk.shared.domain.recommendation.RecommendationLabel;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Un artista de GresK que también está en Spotify, con lo que decide por qué se recomienda. */
public record GreskArtist(String spotifyId, String name, boolean playingThisWeek, LocalDate lastRelease, Integer popularity,
                          Integer previousPopularity) {

    private static final int RECENT_RELEASE_DAYS = 7;
    /** Puntos de popularidad que tiene que ganar entre dos mediciones para estar en alza. */
    private static final int TRENDING_GROWTH = 5;

    /** El motivo más fuerte: tocar pronto cerca pesa más que un disco nuevo, y un disco nuevo más que estar en alza. */
    public RecommendationLabel label(LocalDate today) {
        if (playingThisWeek) return RecommendationLabel.PLAYING_THIS_WEEK;
        if (lastRelease != null && ChronoUnit.DAYS.between(lastRelease, today) <= RECENT_RELEASE_DAYS) {
            return RecommendationLabel.NEW_RELEASE;
        }
        if (popularity != null && previousPopularity != null && popularity - previousPopularity >= TRENDING_GROWTH) {
            return RecommendationLabel.TRENDING_THIS_WEEK;
        }
        return RecommendationLabel.NUEVO_ARTISTA;
    }
}
