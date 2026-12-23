package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidArtistContactException extends ValidationException {
    public InvalidArtistContactException(String message) {
        super("INVALID_ARTIST_CONTACT", message);
    }
}
