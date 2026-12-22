package com.gresk.modules.artist.api;

import com.gresk.shared.domain.MusicGenre;

import java.util.List;
import java.util.Set;

/** Consulta de los artistas dados de alta en GresK. */
public interface ArtistCatalogApi {

    /** Artistas con perfil de Spotify y alguno de esos géneros, los más recientes primero y 200 como mucho. */
    List<SpotifyArtistView> findOnSpotify(Set<MusicGenre> genres);
}
