package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/** @param sequenceOrder el orden de la fecha en la gira */
public record TourLegRequest(@NotNull UUID bookingId, @Schema(example = "1") int sequenceOrder, @NotNull LocalDate showDate,
                             @NotBlank @Size(max = 255) String venueName, @Size(max = 100) String venueCity) {

    public TourLeg toLeg() {
        return new TourLeg(bookingId, sequenceOrder, showDate, venueName, venueCity);
    }
}
