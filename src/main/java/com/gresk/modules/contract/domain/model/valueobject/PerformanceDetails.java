package com.gresk.modules.contract.domain.model.valueobject;

import java.time.LocalDate;

/** Dónde y cuándo se toca. En un borrador puede faltar cualquier dato. */
public record PerformanceDetails(String venue, LocalDate eventDate, Integer durationMinutes, String showTime) {

    public PerformanceDetails {
        venue = Texts.blankToNull(venue);
        showTime = Texts.blankToNull(showTime);
    }

    /** {@code null} si no se ha indicado nada. */
    public PerformanceDetails orNull() {
        return venue == null && eventDate == null && durationMinutes == null && showTime == null ? null : this;
    }
}
