package com.gresk.modules.show.domain.model.valueobject;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.shared.domain.id.VenueId;

/** El recinto y el aforo elegidos, tal como estaban entonces: si después cambia la ficha de la sala, la producción no cambia. */
public record VenueBooking(VenueId venueId, String venueName, String capacityConfigCode, String capacityConfigLabel,
                           int confirmedCapacity, String street, String city, String country, Double latitude, Double longitude) {

    public VenueBooking {
        if (venueId == null || venueName == null || venueName.isBlank()) throw new InvalidShowDataException("Falta el recinto.");
        if (capacityConfigCode == null || capacityConfigCode.isBlank()) throw new InvalidShowDataException("Falta el aforo del recinto.");
        if (confirmedCapacity < 1) throw new InvalidShowDataException("El aforo tiene que ser de al menos una persona.");
    }
}
