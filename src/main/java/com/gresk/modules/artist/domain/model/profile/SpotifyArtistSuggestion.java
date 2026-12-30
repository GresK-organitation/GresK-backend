package com.gresk.modules.artist.domain.model.profile;

import java.util.List;

/**
 * Un artista de Spotify que podría ser el que busca la promotora.
 *
 * @param imageUrl   {@code null} si no tiene foto
 * @param popularity de 0 a 100, calculada por Spotify
 */
public record SpotifyArtistSuggestion(String spotifyArtistId, String name, String imageUrl, List<String> genres, int popularity,
                                      int followers) {}
