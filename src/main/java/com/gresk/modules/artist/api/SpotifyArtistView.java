package com.gresk.modules.artist.api;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Un artista y sus dos últimas mediciones en Spotify.
 *
 * @param popularity         de 0 a 100; {@code null} si aún no se ha medido
 * @param previousPopularity la de la medición anterior; {@code null} si no la hay
 */
public record SpotifyArtistView(UUID id, String spotifyId, String name, LocalDate lastRelease, Integer popularity,
                                Integer previousPopularity) {}
