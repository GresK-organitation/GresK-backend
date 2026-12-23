package com.gresk.shared.infrastructure.share;

import io.swagger.v3.oas.annotations.media.Schema;

public record ShareLinkRequest(
        @Schema(description = "De 0 (sin caducidad) a 365. Sin indicarlo, 30 días si el enlace es nuevo", example = "7") Integer expiresInDays) {}
