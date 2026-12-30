package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class IncompleteEventException extends BusinessRuleException {
    public IncompleteEventException(String message) {
        super("INCOMPLETE_EVENT", message);
    }
}
