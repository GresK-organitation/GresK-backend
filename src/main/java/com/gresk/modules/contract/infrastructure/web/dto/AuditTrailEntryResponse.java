package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditTrailEntryResponse(
        UUID id,
        AuditAction action,
        @Schema(description = "El id de la promotora que lo hizo") String actor,
        Instant occurredAt,
        @Schema(description = "Datos del momento, como a qué correo se envió") Map<String, Object> metadata) {

    public static AuditTrailEntryResponse of(AuditTrailEntry entry) {
        return new AuditTrailEntryResponse(entry.id(), entry.action(), entry.actor(), entry.occurredAt(), entry.metadata());
    }
}
