package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;

public interface GetArtistTractionUseCase {
    ArtistTractionSnapshot execute(String artistId);
}
