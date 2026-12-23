package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.SelectVenueCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record SelectVenueRequest(
        @NotNull UUID venueId,
        @Schema(description = "El código de uno de los aforos de la sala", example = "PISTA") @NotBlank @Size(max = 50) String capacityConfigCode) {

    public SelectVenueCommand toCommand(UUID showId, UUID promoterId) {
        return new SelectVenueCommand(showId, promoterId, venueId, capacityConfigCode);
    }
}
