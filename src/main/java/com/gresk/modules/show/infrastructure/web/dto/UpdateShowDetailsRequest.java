package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.UpdateShowDetailsCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record UpdateShowDetailsRequest(
        @Schema(example = "Gira de primavera") @NotBlank @Size(max = 255) String name,
        @Schema(example = "2027-05-01T20:00:00Z") Instant scheduledDate) {

    public UpdateShowDetailsCommand toCommand(UUID showId, UUID promoterId) {
        return new UpdateShowDetailsCommand(showId, promoterId, name, scheduledDate);
    }
}
