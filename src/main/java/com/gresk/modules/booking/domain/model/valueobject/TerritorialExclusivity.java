package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** El artista no toca cerca ({@code territory}) desde unos días antes del concierto hasta unos días después. */
public record TerritorialExclusivity(Territory territory, int daysBefore, int daysAfter) {

    public TerritorialExclusivity {
        if (territory == null) throw new InvalidBookingDataException("Indica el territorio de la exclusividad");
        if (daysBefore < 0 || daysAfter < 0) throw new InvalidBookingDataException("Los días de exclusividad no pueden ser negativos");
    }

    /** Si, para un concierto en {@code eventDate}, impide otro en ese sitio y esa fecha. */
    public boolean covers(Instant eventDate, Territory otherPlace, Instant otherDate) {
        return territory.overlaps(otherPlace)
                && !otherDate.isBefore(eventDate.minus(daysBefore, ChronoUnit.DAYS))
                && !otherDate.isAfter(eventDate.plus(daysAfter, ChronoUnit.DAYS));
    }
}
