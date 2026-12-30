package com.gresk.modules.artist.infrastructure.web.dto.roster;

import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateBandMemberDocumentRequest(
        @Schema(example = "PASSPORT") @NotNull IdentityDocumentType documentType,
        @Schema(example = "XDA000000") @NotBlank @Size(max = 100) String documentNumber,
        @Schema(example = "España") @NotBlank @Size(max = 100) String issuingCountry,
        @Schema(description = "Si falta, no caduca", example = "2031-05-20") LocalDate expiryDate) {

    public UpdateBandMemberDocumentCommand toCommand(UUID artistId, UUID bandMemberId, UUID promoterId) {
        return new UpdateBandMemberDocumentCommand(artistId, bandMemberId, promoterId, documentType, documentNumber, issuingCountry,
                expiryDate);
    }
}
