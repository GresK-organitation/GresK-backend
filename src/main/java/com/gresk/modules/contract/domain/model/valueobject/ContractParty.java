package com.gresk.modules.contract.domain.model.valueobject;

/**
 * Una de las dos partes. En un borrador puede faltar cualquier dato.
 *
 * @param country     ISO 3166-1 de dos letras
 * @param taxResident {@code false} si no es residente fiscal en España y puede tocarle retención de IRNR
 */
public record ContractParty(String name, String taxId, String address, String signatoryName, String signatoryRole, String email,
                            String country, boolean taxResident) {

    public ContractParty {
        name = Texts.blankToNull(name);
        taxId = Texts.blankToNull(taxId);
        address = Texts.blankToNull(address);
        signatoryName = Texts.blankToNull(signatoryName);
        signatoryRole = Texts.blankToNull(signatoryRole);
        email = Texts.blankToNull(email);
        country = Texts.blankToNull(country);
    }

    /** {@code null} si no tiene ningún dato que merezca guardarse: ser residente fiscal es lo que se da por hecho. */
    public ContractParty orNull() {
        boolean blank = name == null && taxId == null && address == null && signatoryName == null && signatoryRole == null
                && email == null && country == null && taxResident;
        return blank ? null : this;
    }
}
