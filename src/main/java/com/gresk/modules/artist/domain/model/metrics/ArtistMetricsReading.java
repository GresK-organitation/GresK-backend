package com.gresk.modules.artist.domain.model.metrics;

import java.time.LocalDate;

/**
 * Datos de métricas obtenidos de la Spotify Web API para un artista vinculado.
 */
public record ArtistMetricsReading(
        int       popularity,
        int       followers,
        LocalDate lastReleaseDate,
        int       totalReleases
) {}
