package com.gresk.modules.booking.domain.exception;

import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.shared.domain.exception.BusinessRuleException;

/** El paso no existe en el recorrido de {@link BookingStatus}. */
public class InvalidBookingStatusTransitionException extends BusinessRuleException {

    public InvalidBookingStatusTransitionException(BookingStatus from, BookingStatus to) {
        super("INVALID_BOOKING_STATUS_TRANSITION", "Una reserva no puede pasar de " + from + " a " + to);
    }
}
