package com.gresk.modules.artist.infrastructure.web.dto.epk;

import com.gresk.modules.artist.application.command.epk.UploadEpkAssetCommand;
import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.shared.domain.FileUpload;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UploadEpkAssetRequest(
        @Schema(example = "DOSSIER") @NotNull EpkAssetType type,
        @Schema(description = "Nombre con el que lo ve la promotora", example = "Dosier de prensa 2027") @NotBlank @Size(max = 150)
        String label) {

    public UploadEpkAssetCommand toCommand(UUID artistId, UUID promoterId, FileUpload file) {
        return new UploadEpkAssetCommand(artistId, promoterId, type, label, file);
    }
}
