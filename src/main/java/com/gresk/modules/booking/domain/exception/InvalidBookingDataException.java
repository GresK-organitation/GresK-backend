package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato de la reserva que no puede ser. */
public class InvalidBookingDataException extends ValidationException {

    public InvalidBookingDataException(String message) {
        super("INVALID_BOOKING_DATA", message);
    }
}
