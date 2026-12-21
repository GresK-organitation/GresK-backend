package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ForbiddenOperationException extends ForbiddenException {
    public ForbiddenOperationException(String message) {
        super("EVENT_FORBIDDEN", message);
    }
}
