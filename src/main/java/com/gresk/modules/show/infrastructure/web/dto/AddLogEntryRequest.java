package com.gresk.modules.show.infrastructure.web.dto;

import com.gresk.modules.show.application.command.AddLogEntryCommand;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record AddLogEntryRequest(
        @NotNull LogEntryType type,
        @Schema(description = "Quién lo hizo o lo dijo", example = "Marta") @NotBlank @Size(max = 255) String actor,
        @Schema(example = "La agencia acepta el caché") @NotBlank @Size(max = 5000) String description,
        @Schema(description = "Con quién", example = "Agencia") @Size(max = 255) String relatedParty,
        @Size(max = 20) List<@NotBlank @Size(max = 512) String> attachmentAssetIds) {

    public AddLogEntryCommand toCommand(UUID showId, UUID promoterId) {
        return new AddLogEntryCommand(showId, promoterId, type, actor, description, relatedParty, attachmentAssetIds);
    }
}
