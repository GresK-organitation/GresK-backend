package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class BookingNotFoundException extends NotFoundException {
    public BookingNotFoundException(String bookingId) {
        super("BOOKING_NOT_FOUND", "Booking not found: " + bookingId);
    }
}
