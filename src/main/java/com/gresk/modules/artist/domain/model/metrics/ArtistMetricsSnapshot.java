package com.gresk.modules.artist.domain.model.metrics;

import com.gresk.shared.domain.id.ArtistId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Las métricas de Spotify de un artista en una fecha. Hay una medición por día como mucho y no cambia. */
public record ArtistMetricsSnapshot(UUID id, ArtistId artistId, LocalDate snapshotDate, Integer spotifyPopularity,
                                    Integer spotifyFollowers, LocalDate lastReleaseDate, Integer totalReleases, Instant createdAt) {

    public static ArtistMetricsSnapshot of(ArtistId artistId, LocalDate date, ArtistMetricsReading reading) {
        return new ArtistMetricsSnapshot(UUID.randomUUID(), artistId, date, reading.popularity(), reading.followers(),
                reading.lastReleaseDate(), reading.totalReleases(), Instant.now());
    }
}
