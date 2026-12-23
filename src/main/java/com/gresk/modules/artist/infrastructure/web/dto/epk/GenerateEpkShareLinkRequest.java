package com.gresk.modules.artist.infrastructure.web.dto.epk;

import com.gresk.modules.artist.application.command.epk.GenerateEpkShareLinkCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import java.time.Duration;
import java.util.UUID;

public record GenerateEpkShareLinkRequest(
        @Schema(description = "Versión que se descarga; si falta, la actual", example = "2") @Positive Integer versionNumber,
        @Schema(description = "Horas que dura el enlace, un año como mucho", example = "72") @Min(1) @Max(8760) int expiresInHours,
        @Schema(description = "Máximo de descargas; si falta, sin límite", example = "10") @Positive Integer maxDownloads) {

    public GenerateEpkShareLinkCommand toCommand(UUID artistId, UUID epkAssetId, UUID promoterId) {
        return new GenerateEpkShareLinkCommand(artistId, epkAssetId, promoterId, versionNumber, Duration.ofHours(expiresInHours),
                maxDownloads);
    }
}
