package com.gresk.modules.artist.infrastructure.web.mapper.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.ArtistSpotifyMetricsResponse;
import org.springframework.stereotype.Component;

@Component
public class ArtistSpotifyMetricsWebMapper {

    public ArtistSpotifyMetricsResponse toResponse(ArtistMetricsSnapshot s) {
        return new ArtistSpotifyMetricsResponse(
                s.artistId().value().toString(),
                s.snapshotDate(),
                s.spotifyPopularity(),
                s.spotifyFollowers(),
                s.lastReleaseDate(),
                s.totalReleases(),
                s.createdAt()
        );
    }
}
