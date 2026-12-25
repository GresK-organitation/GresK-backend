package com.gresk.modules.artist.infrastructure.web.dto.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ArtistSpotifyMetricsResponse(
        UUID artistId, LocalDate snapshotDate, @Schema(description = "De 0 a 100", example = "38") Integer spotifyPopularity,
        Integer spotifyFollowers, LocalDate lastReleaseDate, Integer totalReleases, Instant createdAt) {

    public static ArtistSpotifyMetricsResponse of(ArtistMetricsSnapshot snapshot) {
        return new ArtistSpotifyMetricsResponse(snapshot.artistId().value(), snapshot.snapshotDate(), snapshot.spotifyPopularity(),
                snapshot.spotifyFollowers(), snapshot.lastReleaseDate(), snapshot.totalReleases(), snapshot.createdAt());
    }
}
