package com.gresk.modules.artist.infrastructure.web.dto.roster;

import com.gresk.modules.artist.application.command.roster.AddBandMemberCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddBandMemberRequest(
        @Schema(example = "Marta Vidal") @NotBlank @Size(min = 2, max = 100) String name,
        @Schema(description = "Qué toca o qué hace", example = "Batería") @Size(max = 100) String roleInBand) {

    public AddBandMemberCommand toCommand(UUID artistId, UUID promoterId) {
        return new AddBandMemberCommand(artistId, promoterId, name, roleInBand);
    }
}
