package com.gresk.modules.trends.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class InvalidChronicleTransitionException extends ConflictException {

    public InvalidChronicleTransitionException(String message) {
        super("INVALID_CHRONICLE_TRANSITION", message);
    }
}
