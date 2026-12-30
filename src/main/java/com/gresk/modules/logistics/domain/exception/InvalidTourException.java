package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La gira no admite ese cambio. El mensaje es para la promotora. */
public class InvalidTourException extends BusinessRuleException {

    public InvalidTourException(String message) {
        super("INVALID_TOUR", message);
    }
}
