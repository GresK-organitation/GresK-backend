package com.gresk.modules.artist.infrastructure.web.dto.metrics;

import java.time.Instant;
import java.time.LocalDate;

public record ArtistSpotifyMetricsResponse(
        String artistId,
        LocalDate snapshotDate,
        Integer spotifyPopularity,
        Integer spotifyFollowers,
        LocalDate lastReleaseDate,
        Integer totalReleases,
        Instant createdAt
) {}
