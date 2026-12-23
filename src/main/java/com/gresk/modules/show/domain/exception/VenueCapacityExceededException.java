package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class VenueCapacityExceededException extends BusinessRuleException {

    public VenueCapacityExceededException(int requested, int maximum) {
        super("VENUE_CAPACITY_EXCEEDED", "El aforo pedido (" + requested + ") supera el máximo del recinto (" + maximum + ")",
                requested, maximum);
    }
}
