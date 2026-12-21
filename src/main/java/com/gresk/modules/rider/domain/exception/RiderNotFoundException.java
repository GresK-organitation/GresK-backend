package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class RiderNotFoundException extends NotFoundException {
    public RiderNotFoundException(String riderId) {
        super("RIDER_NOT_FOUND", "Rider not found: " + riderId);
    }
}
