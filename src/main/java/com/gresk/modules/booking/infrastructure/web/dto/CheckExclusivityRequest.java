package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.application.query.CheckExclusivityQuery;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "La zona protegida es la del recinto")
public record CheckExclusivityRequest(
        @NotNull UUID artistId,
        @NotNull @Valid VenueRefRequest venue,
        @NotNull Instant eventDate,
        @PositiveOrZero @Max(3650) int daysBefore,
        @PositiveOrZero @Max(3650) int daysAfter,
        @Schema(description = "La reserva que se está cambiando, para no compararla consigo misma") UUID excludeBookingId) {

    public CheckExclusivityQuery toQuery(UUID promoterId) {
        VenueRef place = venue.toVenue();
        return new CheckExclusivityQuery(promoterId, artistId, place, eventDate,
                new TerritorialExclusivity(place.territory(), daysBefore, daysAfter), excludeBookingId);
    }
}
