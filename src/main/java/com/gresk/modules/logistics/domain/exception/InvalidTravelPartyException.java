package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El grupo de viaje no puede quedar así. El mensaje es para la promotora. */
public class InvalidTravelPartyException extends BusinessRuleException {

    public InvalidTravelPartyException(String message) {
        super("INVALID_TRAVEL_PARTY", message);
    }
}
