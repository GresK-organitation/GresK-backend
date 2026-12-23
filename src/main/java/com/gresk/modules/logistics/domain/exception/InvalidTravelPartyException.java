package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidTravelPartyException extends BusinessRuleException {
    public InvalidTravelPartyException(String message) {
        super("INVALID_TRAVEL_PARTY", message);
    }
}
