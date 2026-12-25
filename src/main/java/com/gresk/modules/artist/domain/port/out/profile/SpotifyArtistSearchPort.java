package com.gresk.modules.artist.domain.port.out.profile;

import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;

import java.util.List;

/** Búsqueda de artistas en Spotify. */
public interface SpotifyArtistSearchPort {

    /** Vacía si no hay ninguno o si Spotify no responde: vincular el perfil es opcional. */
    List<SpotifyArtistSuggestion> searchByName(String name, int limit);
}
