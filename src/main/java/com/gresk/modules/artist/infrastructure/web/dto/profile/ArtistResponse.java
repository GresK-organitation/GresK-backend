package com.gresk.modules.artist.infrastructure.web.dto.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.model.profile.NextGig;
import com.gresk.shared.domain.MusicGenre;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** La ficha de un artista. Lo que no se ha rellenado va a {@code null}. */
public record ArtistResponse(
        UUID id, UUID promoterId, String name, String origin, List<MusicGenre> genres, String imageUrl, String bio,
        ArtistStatus status, String fee,
        @Schema(description = "Cifra más baja del caché, en euros; null si el texto no lleva ninguna", example = "800") BigDecimal feeMin,
        @Schema(description = "Cifra más alta del caché; igual que feeMin si solo hay una", example = "1200") BigDecimal feeMax,
        String followers, List<String> tags, String contact, String instagramUrl, String spotifyUrl,
        String spotifyArtistId, String spotifyName, String spotifyImageUrl, List<String> spotifyGenres, boolean spotifyLinked,
        int eventsPlayed, double avgRating, Instant createdAt,
        @Schema(description = "Actividad con la promotora; solo en el listado") ArtistActivityResponse summary) {

    /** Próximo concierto, último concierto y asuntos pendientes. */
    public record ArtistActivityResponse(
            @Schema(description = "EVENT o BOOKING; null si no hay próximo concierto") NextGig.Kind nextKind,
            UUID nextRefId, String nextTitle, String nextCity, Instant nextDate, Instant lastEventDate, int pendingDocAlerts,
            int openContracts) {}
}
