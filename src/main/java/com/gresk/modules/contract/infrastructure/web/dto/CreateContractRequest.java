package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Un contrato en blanco. Los datos de la parte A son los de la promotora. */
@Schema(example = """
        {"type": "PERFORMANCE", "partyAName": "Promotora Ejemplo SL", "partyATaxId": "B12345678",
         "partyAAddress": "Carrer Nou 1, 08001 Barcelona", "partyACountry": "ES", "partyATaxResident": true}""")
public record CreateContractRequest(
        @NotNull ContractType type,
        @Size(max = 255) String partyAName,
        @Size(max = 50) String partyATaxId,
        @Size(max = 500) String partyAAddress,
        @Size(max = 255) String partyASignatoryName,
        @Size(max = 100) String partyASignatoryRole,
        @Size(max = 255) String partyAEmail,
        @Schema(example = "ES") @Pattern(regexp = "|[A-Za-z]{2}", message = "usa dos letras, como ES") String partyACountry,
        Boolean partyATaxResident) {

    public CreateContractCommand toCommand(UUID promoterId) {
        ContractParty partyA = new PartyRequest(partyAName, partyATaxId, partyAAddress, partyASignatoryName, partyASignatoryRole, partyAEmail,
                partyACountry, partyATaxResident).toParty();
        return new CreateContractCommand(promoterId, type, partyA, false, null, null);
    }
}
