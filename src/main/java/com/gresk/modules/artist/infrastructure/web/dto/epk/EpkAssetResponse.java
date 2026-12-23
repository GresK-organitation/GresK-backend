package com.gresk.modules.artist.infrastructure.web.dto.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EpkAssetResponse(UUID id, UUID artistId, UUID promoterId, EpkAssetType type, String label, boolean archived,
                               @Schema(description = "De la primera a la actual") List<EpkAssetVersionResponse> versions,
                               Instant createdAt, Instant updatedAt) {}
