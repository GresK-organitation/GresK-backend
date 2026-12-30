package com.gresk.modules.artist.api;

import com.gresk.shared.domain.MusicGenre;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Consulta de los artistas dados de alta en GresK, sean de la promotora que sean. */
public interface ArtistCatalogApi {

    Optional<ArtistProfileView> find(UUID artistId);

    /** Los ids de todos los artistas, para los jobs que los recorren uno a uno. */
    List<UUID> findAllIds();

    /** Artistas con perfil de Spotify y alguno de esos géneros, los más recientes primero y 200 como mucho. */
    List<SpotifyArtistView> findOnSpotify(Set<MusicGenre> genres);

    /** La última popularidad medida en Spotify, de 0 a 100; vacío si aún no se ha medido. */
    Optional<Integer> findLatestPopularity(UUID artistId);
}
