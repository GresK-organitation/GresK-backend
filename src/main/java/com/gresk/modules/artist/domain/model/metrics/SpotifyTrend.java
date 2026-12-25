package com.gresk.modules.artist.domain.model.metrics;

import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;

/**
 * Un artista y cómo ha cambiado en Spotify entre sus dos últimas mediciones.
 *
 * @param popularity         de 0 a 100; {@code null} si aún no se ha medido
 * @param previousPopularity la de la medición anterior; {@code null} si no la hay
 */
public record SpotifyTrend(ArtistId artistId, String spotifyArtistId, String name, LocalDate lastRelease, Integer popularity,
                           Integer previousPopularity) {}
