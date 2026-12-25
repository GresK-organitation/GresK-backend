package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import io.swagger.v3.oas.annotations.media.Schema;

public record PartyResponse(String name, String taxId, String address, String signatoryName, String signatoryRole, String email,
                            @Schema(description = "ISO 3166-1 de dos letras", example = "ES") String country,
                            @Schema(description = "Residente fiscal en España") boolean taxResident) {

    /** {@code null} si la parte no tiene datos. */
    public static PartyResponse of(ContractParty party) {
        return party == null ? null : of(party, party.email());
    }

    /** El resto de los datos figuran en el propio contrato; el correo solo sirve para avisar a esa parte. */
    public static PartyResponse withoutEmail(ContractParty party) {
        return party == null ? null : of(party, null);
    }

    private static PartyResponse of(ContractParty party, String email) {
        return new PartyResponse(party.name(), party.taxId(), party.address(), party.signatoryName(), party.signatoryRole(), email,
                party.country(), party.taxResident());
    }
}
