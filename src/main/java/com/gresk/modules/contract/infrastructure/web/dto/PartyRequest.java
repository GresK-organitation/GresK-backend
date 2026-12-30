package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/** Una parte del contrato. En un borrador puede faltar cualquier dato, así que solo se comprueba lo que cabe. */
public record PartyRequest(
        @Schema(example = "Conciertos del Sur S.L.") @Size(max = 255) String name,
        @Schema(example = "B12345678") @Size(max = 50) String taxId,
        @Size(max = 500) String address,
        @Schema(description = "Quien firma en su nombre") @Size(max = 255) String signatoryName,
        @Schema(example = "Administradora") @Size(max = 100) String signatoryRole,
        @Schema(example = "firma@example.com") @Size(max = 255) String email,
        @Schema(description = "ISO 3166-1 de dos letras", example = "ES") @Pattern(regexp = "|[A-Za-z]{2}", message = "usa dos letras, como ES") String country,
        @Schema(description = "Residente fiscal en España. Si no se envía, sí", example = "true") Boolean taxResident) {

    public ContractParty toParty() {
        return new ContractParty(name, taxId, address, signatoryName, signatoryRole, email,
                country == null ? null : country.toUpperCase(Locale.ROOT), !Boolean.FALSE.equals(taxResident));
    }
}
