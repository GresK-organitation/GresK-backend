package com.gresk.modules.artist.domain.exception.profile;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidFollowerCountException extends ValidationException {
    public InvalidFollowerCountException(String message) {
        super("INVALID_FOLLOWER_COUNT", message);
    }
}
