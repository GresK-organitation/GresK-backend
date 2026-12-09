package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.shared.domain.MusicGenre;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** El recinto del listado se hereda siempre del {@code VenueBooking} del show -- ver {@code SetListingDraftCommand}. */
public record SetListingDraftRequest(
        @NotEmpty Set<MusicGenre> genres,
        @NotNull @DecimalMin("0.01") BigDecimal ticketPrice,
        @NotBlank String currency,
        @NotNull @Min(1) Integer totalCapacity,
        String description,
        List<String> artistIds
) {
}
