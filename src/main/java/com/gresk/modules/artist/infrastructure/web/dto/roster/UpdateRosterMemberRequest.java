package com.gresk.modules.artist.infrastructure.web.dto.roster;

import com.gresk.modules.artist.application.command.roster.RosterContactData;
import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateRosterMemberRequest(
        @Schema(example = "Laura Prats") @NotBlank @Size(min = 2, max = 100) String name,
        @Schema(example = "BOOKING_AGENT") @NotNull ContactRole role,
        @Schema(example = "+34 600 000 000") @NotBlank @Size(max = 30) String phone,
        @Schema(example = "laura@agencia.example") @Size(max = 255) String email,
        @Size(max = 255) String billingLegalName,
        @Size(max = 255) String billingTaxId,
        @Size(max = 255) String billingAddress,
        @Size(max = 255) String billingIban,
        boolean primary,
        boolean active) {

    public UpdateRosterMemberCommand toCommand(UUID artistId, UUID rosterMemberId, UUID promoterId) {
        return new UpdateRosterMemberCommand(artistId, rosterMemberId, promoterId, new RosterContactData(name, role, phone, email,
                billingLegalName, billingTaxId, billingAddress, billingIban), primary, active);
    }
}
