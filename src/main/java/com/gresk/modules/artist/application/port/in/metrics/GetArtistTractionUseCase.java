package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;

import java.util.UUID;

/** La última medición de Bandsintown de un artista propio. */
public interface GetArtistTractionUseCase {

    ArtistTractionSnapshot execute(UUID artistId, UUID promoterId);
}
