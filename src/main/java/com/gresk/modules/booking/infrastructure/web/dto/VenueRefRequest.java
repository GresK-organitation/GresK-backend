package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "El recinto, esté o no en el catálogo")
public record VenueRefRequest(
        @Schema(description = "Su ficha en el catálogo, si la tiene") UUID venueId,
        @NotBlank @Size(max = 255) String venueName,
        @NotBlank @Size(max = 100) String country,
        @Size(max = 100) String region,
        @NotBlank @Size(max = 100) String city,
        @Positive Double radiusKm) {

    VenueRef toVenue() {
        return new VenueRef(venueId, venueName, new Territory(country, region, city, radiusKm));
    }
}
