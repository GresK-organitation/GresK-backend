package com.gresk.modules.logistics.domain.model.valueobject;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Una fecha de la gira.
 *
 * @param bookingId la reserva de esa fecha; de ella salen el recinto y los horarios del libro de gira
 * @param venueName el recinto tal como se escribió, por si la reserva ya no se puede leer
 */
public record TourLeg(UUID bookingId, int sequenceOrder, LocalDate showDate, String venueName, String venueCity) {

    public TourLeg {
        Texts.present(bookingId, "Indica la reserva de cada fecha");
        Texts.present(showDate, "Indica el día de cada fecha");
        venueName = Texts.required(venueName, "Indica el recinto de cada fecha");
        venueCity = Texts.optional(venueCity);
    }
}
