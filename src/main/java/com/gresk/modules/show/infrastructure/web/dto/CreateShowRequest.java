package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.CreateShowCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CreateShowRequest(
        @Schema(example = "Gira de primavera") @NotBlank @Size(max = 255) String name,
        @Schema(description = "Si aún no se sabe, se deja sin fecha", example = "2027-05-01T20:00:00Z") Instant tentativeDate) {

    public CreateShowCommand toCommand(UUID promoterId) {
        return new CreateShowCommand(promoterId, name, tentativeDate);
    }
}
