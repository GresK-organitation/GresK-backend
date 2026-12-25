package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CrewDocumentRequest(
        @Schema(example = "PASSPORT") @NotNull IdentityDocumentType type,
        @Schema(example = "XDA000000") @NotBlank @Size(max = 100) String documentNumber,
        @Schema(example = "España") @NotBlank @Size(max = 100) String issuingCountry,
        @Schema(description = "Si falta, no caduca", example = "2031-05-20") LocalDate expiryDate) {

    public IdentityDocument toDocument() {
        return new IdentityDocument(type, documentNumber, issuingCountry, expiryDate);
    }
}
