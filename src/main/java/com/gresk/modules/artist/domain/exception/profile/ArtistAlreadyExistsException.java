package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ConflictException;

/** El mensaje no lleva el contacto, que puede ser un teléfono o un email. */
public class ArtistAlreadyExistsException extends ConflictException {

    public ArtistAlreadyExistsException() {
        super("ARTIST_ALREADY_EXISTS", "The promoter already has an artist with this contact");
    }
}
