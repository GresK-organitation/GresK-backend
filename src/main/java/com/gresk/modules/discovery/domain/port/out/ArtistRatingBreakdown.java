package com.gresk.modules.discovery.domain.port.out;

/** Medias de cada dimensión de la reseña, agregadas sobre todos los eventos del artista. */
public record ArtistRatingBreakdown(
        int reviewCount,
        double avgArtist,
        double avgSound,
        double avgAmbience,
        double avgVenue,
        double avgSetlist,
        double avgOverall
) {
    public static ArtistRatingBreakdown empty() {
        return new ArtistRatingBreakdown(0, 0, 0, 0, 0, 0, 0);
    }
}
