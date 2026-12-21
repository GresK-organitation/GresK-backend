package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class RiderNotOwnedException extends ForbiddenException {
    public RiderNotOwnedException(String riderId) {
        super("RIDER_NOT_OWNED", "Rider " + riderId + " does not belong to the requesting promoter");
    }
}
