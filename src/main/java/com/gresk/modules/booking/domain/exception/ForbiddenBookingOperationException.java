package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ForbiddenBookingOperationException extends ForbiddenException {
    public ForbiddenBookingOperationException(String message) {
        super("BOOKING_FORBIDDEN", message);
    }
}
