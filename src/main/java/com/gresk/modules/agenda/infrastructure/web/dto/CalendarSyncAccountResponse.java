package com.gresk.modules.agenda.infrastructure.web.dto;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record CalendarSyncAccountResponse(
        UUID id,
        CalendarProvider provider,
        String externalAccountEmail,
        SyncStatus status,
        Instant lastSyncedAt,
        @Schema(description = "Por qué falló la última sincronización, para enseñarlo tal cual") String lastError,
        Instant createdAt) {}
