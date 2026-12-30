package com.gresk.modules.artist.infrastructure.web.dto.documents;

import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record DocumentExpiryAlertResponse(
        UUID id, UUID promoterId, UUID artistId, String artistName, UUID bandMemberId, String bandMemberName,
        IdentityDocumentType documentType, LocalDate expiryDate,
        @Schema(example = "El pasaporte de Marta Vidal caduca en 45 días.") String message,
        boolean read, Instant createdAt) {}
