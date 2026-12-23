package com.gresk.modules.artist.domain.exception.roster;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidBillingDetailsException extends ValidationException {
    public InvalidBillingDetailsException(String message) {
        super("INVALID_BILLING_DETAILS", message);
    }
}
