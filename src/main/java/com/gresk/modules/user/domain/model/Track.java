package com.gresk.modules.user.domain.model;

/**
 * Una canción de Spotify.
 *
 * @param popularity de 0 a 100, según Spotify
 */
public record Track(String name, String artistName, String spotifyUrl, String imageUrl, int popularity) {}
