package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class RiderIncompleteException extends BusinessRuleException {

    public RiderIncompleteException(String missing) {
        super("RIDER_INCOMPLETE", "Al rider le falta algo: " + missing, missing);
    }
}
