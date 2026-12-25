package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Un tramo del calendario, con los dos extremos incluidos. Tiene un máximo porque acota listados que no van por páginas. */
public record DateRange(Instant from, Instant to) {

    private static final int MAX_DAYS = 1500;

    public DateRange {
        if (from == null || to == null || from.isAfter(to)) throw new InvalidBookingDataException("La fecha inicial va antes que la final");
        if (from.plus(MAX_DAYS, ChronoUnit.DAYS).isBefore(to)) throw new InvalidBookingDataException("Pide como mucho cuatro años de una vez");
    }
}
