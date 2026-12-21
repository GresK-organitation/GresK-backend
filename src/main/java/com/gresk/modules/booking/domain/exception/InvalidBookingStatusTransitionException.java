package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.booking.domain.model.BookingStatus;

public class InvalidBookingStatusTransitionException extends BusinessRuleException {
    public InvalidBookingStatusTransitionException(BookingStatus from, BookingStatus to) {
        super("INVALID_BOOKING_STATUS_TRANSITION", "Cannot transition booking from " + from + " to " + to);
    }
}
