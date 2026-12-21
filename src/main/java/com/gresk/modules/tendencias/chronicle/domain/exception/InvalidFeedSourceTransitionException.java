package com.gresk.modules.tendencias.chronicle.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class InvalidFeedSourceTransitionException extends ConflictException {
    public InvalidFeedSourceTransitionException(String message) {
        super("INVALID_FEED_SOURCE_TRANSITION", message);
    }
}
