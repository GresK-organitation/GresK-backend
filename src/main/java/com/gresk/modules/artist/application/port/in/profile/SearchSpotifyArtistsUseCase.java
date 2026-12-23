package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;

import java.util.List;

/**
 * Puerto de entrada para la búsqueda de artistas en Spotify.
 * Lo invoca el controlador REST cuando el promotor escribe el nombre
 * del artista que quiere vincular.
 */
public interface SearchSpotifyArtistsUseCase {

    List<SpotifyArtistSuggestion> execute(String name);
}
