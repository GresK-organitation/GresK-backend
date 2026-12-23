package com.gresk.modules.agenda.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record SyncResultResponse(
        @Schema(description = "Entradas de la agenda que se han llevado al calendario") int pushedCount,
        @Schema(description = "Eventos del calendario que se han traído o actualizado") int pulledCount,
        Instant syncedAt) {}
