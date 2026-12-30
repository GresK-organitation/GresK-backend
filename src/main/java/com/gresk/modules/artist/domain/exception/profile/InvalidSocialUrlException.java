package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidSocialUrlException extends ValidationException {
    public InvalidSocialUrlException(String message) {
        super("INVALID_SOCIAL_URL", message);
    }
}
