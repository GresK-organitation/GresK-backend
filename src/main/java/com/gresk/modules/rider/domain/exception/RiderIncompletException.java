package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class RiderIncompletException extends BusinessRuleException {
    public RiderIncompletException(String field) {
        super("RIDER_INCOMPLETE", "Al rider le falta algo: " + field, field);
    }
}
