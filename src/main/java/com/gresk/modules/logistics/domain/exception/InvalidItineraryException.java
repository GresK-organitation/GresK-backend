package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El itinerario no puede quedar así. El mensaje es para la promotora. */
public class InvalidItineraryException extends BusinessRuleException {

    public InvalidItineraryException(String message) {
        super("INVALID_ITINERARY", message);
    }
}
