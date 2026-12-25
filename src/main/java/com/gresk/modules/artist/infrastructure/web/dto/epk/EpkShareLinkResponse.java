package com.gresk.modules.artist.infrastructure.web.dto.epk;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record EpkShareLinkResponse(
        UUID id, UUID epkAssetId, int versionNumber, String token,
        @Schema(description = "Ruta pública de descarga, relativa a la API", example = "/api/v1/public/epk/9f1c2b7a")
        String publicUrl,
        Instant expiresAt, Integer maxDownloads, int downloadCount, boolean revoked, Instant createdAt) {}
