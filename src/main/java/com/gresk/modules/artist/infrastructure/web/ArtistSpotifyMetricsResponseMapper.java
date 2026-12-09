package com.gresk.modules.artist.infrastructure.web;

import com.gresk.modules.artist.domain.model.ArtistMetricsSnapshot;
import org.springframework.stereotype.Component;

@Component
public class ArtistSpotifyMetricsResponseMapper {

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
