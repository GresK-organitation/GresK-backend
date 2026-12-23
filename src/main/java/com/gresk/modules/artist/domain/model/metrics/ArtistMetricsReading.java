package com.gresk.modules.artist.domain.model.metrics;

import java.time.LocalDate;

/**
 * Lo que dice Spotify de un artista ahora mismo.
 *
 * @param popularity      de 0 a 100
 * @param lastReleaseDate {@code null} si no ha publicado nada o Spotify no da la fecha
 */
public record ArtistMetricsReading(int popularity, int followers, LocalDate lastReleaseDate, int totalReleases) {}
