package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class VenueCapacityExceededException extends BusinessRuleException {
    public VenueCapacityExceededException(int requested, int maxCapacity) {
        super("VENUE_CAPACITY_EXCEEDED", "Requested capacity " + requested + " exceeds venue configuration maximum of " + maxCapacity, requested, maxCapacity);
    }
}
