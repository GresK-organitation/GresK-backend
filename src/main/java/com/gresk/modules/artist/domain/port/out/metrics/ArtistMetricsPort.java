package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;

/** Métricas actuales de un artista en Spotify. */
public interface ArtistMetricsPort {

    /** Lanza una excepción si Spotify no responde o ya no existe el perfil. */
    ArtistMetricsReading fetchMetrics(String spotifyArtistId);
}
