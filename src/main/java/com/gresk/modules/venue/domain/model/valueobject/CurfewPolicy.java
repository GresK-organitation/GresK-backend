package com.gresk.modules.venue.domain.model.valueobject;

import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/** Restricción de ruido/hora límite impuesta por la licencia municipal o el vecindario. */
public record CurfewPolicy(LocalTime hardCutoff, Integer maxDecibels, Set<DayOfWeek> restrictedDays, String notes) {

    public CurfewPolicy {
        if (hardCutoff == null) {
            throw new InvalidVenueDataException("Falta la hora límite.");
        }
        restrictedDays = restrictedDays == null ? Set.of() : Set.copyOf(restrictedDays);
    }
}
