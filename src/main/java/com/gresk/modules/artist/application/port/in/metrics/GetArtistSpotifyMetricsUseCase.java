package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;

public interface GetArtistSpotifyMetricsUseCase {
    ArtistMetricsSnapshot execute(String artistId, String promoterId);
}
