package com.gresk.modules.booking.application.port.in;

public interface ExpireBookingHoldsUseCase {

    /** Caduca las opciones cuya fecha límite ha pasado. */
    void execute();
}
