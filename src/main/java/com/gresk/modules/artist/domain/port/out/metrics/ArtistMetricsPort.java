package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsReading;

/**
 * Puerto de salida del dominio hacia la infraestructura de Spotify.
 * Obtiene las métricas actuales (popularidad, seguidores, último lanzamiento)
 * de un artista ya vinculado mediante su Spotify Artist ID.
 */
public interface ArtistMetricsPort {

    ArtistMetricsReading fetchMetrics(String spotifyArtistId);
}
