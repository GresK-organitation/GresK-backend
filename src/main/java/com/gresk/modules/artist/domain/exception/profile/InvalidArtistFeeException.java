package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidArtistFeeException extends ValidationException {
    public InvalidArtistFeeException(String message) {
        super("INVALID_ARTIST_FEE", message);
    }
}
