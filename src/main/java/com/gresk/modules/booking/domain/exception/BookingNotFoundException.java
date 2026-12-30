package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** No existe o es de otra promotora. */
public class BookingNotFoundException extends NotFoundException {

    public BookingNotFoundException(UUID bookingId) {
        super("BOOKING_NOT_FOUND", "No existe la reserva " + bookingId);
    }
}
