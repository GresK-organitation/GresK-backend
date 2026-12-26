package com.gresk.modules.artist.application.command.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.shared.domain.FileUpload;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * La ficha de un artista, tal como llega del formulario de alta o de edición. Son opcionales la foto, el caché, los seguidores, las etiquetas,
 * los enlaces y todo lo de Spotify.
 */
public record SaveArtistCommand(UUID promoterId, String name, String origin, Collection<String> genres, FileUpload photo,
                                  String bio, ArtistStatus status, String fee, String followers, Set<String> tags, String contact,
                                  String instagramUrl, String spotifyUrl, SpotifyLink spotify) {

    /** El perfil elegido en la búsqueda de Spotify; con {@code artistId} vacío si no se ha vinculado ninguno. */
    public record SpotifyLink(String artistId, String name, String imageUrl, List<String> genres) {}
}
