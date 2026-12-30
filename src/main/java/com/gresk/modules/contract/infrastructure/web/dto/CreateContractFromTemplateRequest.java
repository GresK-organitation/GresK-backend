package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Un contrato con las cláusulas de sistema de su tipo. Los datos de la parte A son los de la promotora. */
public record CreateContractFromTemplateRequest(
        @NotNull ContractType type,
        @Size(max = 255) String partyAName,
        @Size(max = 50) String partyATaxId,
        @Size(max = 500) String partyAAddress,
        @Size(max = 255) String partyASignatoryName,
        @Size(max = 100) String partyASignatoryRole,
        @Size(max = 255) String partyAEmail,
        @Schema(example = "ES") @Pattern(regexp = "|[A-Za-z]{2}", message = "usa dos letras, como ES") String partyACountry,
        Boolean partyATaxResident,
        UUID linkedEventId,
        UUID linkedArtistId) {

    public CreateContractCommand toCommand(UUID promoterId) {
        ContractParty partyA = new PartyRequest(partyAName, partyATaxId, partyAAddress, partyASignatoryName, partyASignatoryRole, partyAEmail,
                partyACountry, partyATaxResident).toParty();
        return new CreateContractCommand(promoterId, type, partyA, true, linkedEventId, linkedArtistId);
    }
}
