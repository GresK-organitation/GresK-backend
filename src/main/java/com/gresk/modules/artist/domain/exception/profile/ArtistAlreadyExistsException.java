package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ConflictException;

public class ArtistAlreadyExistsException extends ConflictException {
    public ArtistAlreadyExistsException(String contact) {
        super("ARTIST_ALREADY_EXISTS", "An artist with this contact already exists for this promoter: " + contact);
    }
}
