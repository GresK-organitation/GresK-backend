package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidTourException extends BusinessRuleException {
    public InvalidTourException(String message) {
        super("INVALID_TOUR", message);
    }
}
