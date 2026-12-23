package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;

import java.util.List;

/** Busca en Spotify el perfil que corresponde a un artista, para vincularlo al darlo de alta. */
public interface SearchSpotifyArtistsUseCase {

    List<SpotifyArtistSuggestion> execute(String name);
}
