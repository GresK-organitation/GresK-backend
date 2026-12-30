package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.ArtistId;

/** El artista no existe. */
public class ArtistNotFoundException extends NotFoundException {

    public ArtistNotFoundException(ArtistId artistId) {
        super("ARTIST_NOT_FOUND", "No existe el artista " + artistId);
    }
}
