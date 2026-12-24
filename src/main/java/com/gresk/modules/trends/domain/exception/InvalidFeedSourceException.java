package com.gresk.modules.trends.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** El nombre o las direcciones de un medio no valen. El mensaje es para el usuario. */
public class InvalidFeedSourceException extends ValidationException {

    public InvalidFeedSourceException(String message) {
        super("INVALID_FEED_SOURCE", message);
    }
}
