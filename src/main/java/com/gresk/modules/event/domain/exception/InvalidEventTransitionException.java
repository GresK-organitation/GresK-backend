package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidEventTransitionException extends BusinessRuleException {
    public InvalidEventTransitionException(String message) {
        super("INVALID_EVENT_TRANSITION", message);
    }
}
