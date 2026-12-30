package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La reserva no admite ese cambio; el mensaje dice por qué. */
public class InvalidBookingException extends BusinessRuleException {

    public InvalidBookingException(String message) {
        super("INVALID_BOOKING", message);
    }
}
