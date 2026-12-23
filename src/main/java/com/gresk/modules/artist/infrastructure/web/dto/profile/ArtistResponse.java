package com.gresk.modules.artist.infrastructure.web.dto.profile;

import java.math.BigDecimal;
import java.util.List;

public record ArtistResponse(
        String       id,
        String       promoterId,
        String       name,
        String       origin,
        List<String> genres,
        String       imageUrl,
        String       bio,
        String       status,
        String       fee,
        // Lectura numérica del caché en euros (null si el texto no contiene cifras)
        BigDecimal   feeMin,
        BigDecimal   feeMax,
        String       followers,
        List<String> tags,
        String       contact,
        String       instagramUrl,
        String       spotifyUrl,
        // Vinculación Spotify
        String       spotifyArtistId,
        String       spotifyName,
        String       spotifyImageUrl,
        List<String> spotifyGenres,
        boolean      spotifyLinked,
        int          eventsPlayed,
        double       avgRating,
        String       createdAt,
        // Actividad con la promotora; solo se rellena en el listado (GET /me)
        ArtistSummaryResponse summary
) {

    public record ArtistSummaryResponse(
            String  nextKind,
            String  nextRefId,
            String  nextTitle,
            String  nextCity,
            String  nextDate,
            String  lastEventDate,
            int     pendingDocAlerts,
            int     openContracts
    ) {}
}
