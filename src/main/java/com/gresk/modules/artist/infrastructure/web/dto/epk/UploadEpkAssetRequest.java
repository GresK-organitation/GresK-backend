package com.gresk.modules.artist.infrastructure.web.dto.epk;

import jakarta.validation.constraints.NotBlank;

public record UploadEpkAssetRequest(@NotBlank String type, @NotBlank String label) {}
