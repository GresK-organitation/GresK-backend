package com.gresk.modules.artist.application.port.in;

import com.gresk.modules.artist.domain.model.ArtistMetricsSnapshot;

public interface GetArtistSpotifyMetricsPort {
    ArtistMetricsSnapshot execute(String artistId, String promoterId);
}
