package com.gresk.modules.artist.api;

import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Ficha pública de un artista.
 *
 * @param imageAssetId    {@code null} si no tiene foto
 * @param bio             vacía si no tiene
 * @param spotifyArtistId {@code null} si no está vinculado a Spotify
 * @param spotifyUrl      vacía si no tiene
 */
public record ArtistProfileView(UUID id, String name, String origin, Set<MusicGenre> genres, String imageAssetId, String bio,
                                double avgRating, String spotifyArtistId, String spotifyUrl, Instant createdAt) {}
