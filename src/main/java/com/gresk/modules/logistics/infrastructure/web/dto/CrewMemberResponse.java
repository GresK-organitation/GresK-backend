package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CrewMemberResponse(UUID id, UUID promoterId, String name, String defaultRole, String contactPhone, String contactEmail,
                                 List<Document> documents, boolean active, Instant createdAt, Instant updatedAt) {

    @Schema(name = "CrewDocumentResponse")
    public record Document(IdentityDocumentType type, String documentNumber, String issuingCountry, LocalDate expiryDate) {}
}
