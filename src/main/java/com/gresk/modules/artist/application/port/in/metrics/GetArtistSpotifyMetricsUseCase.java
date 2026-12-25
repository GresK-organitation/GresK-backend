package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;

import java.util.UUID;

/** La última medición de Spotify de un artista propio. */
public interface GetArtistSpotifyMetricsUseCase {

    ArtistMetricsSnapshot execute(UUID artistId, UUID promoterId);
}
