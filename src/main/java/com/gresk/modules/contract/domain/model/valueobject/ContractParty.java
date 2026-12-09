package com.gresk.modules.contract.domain.model.valueobject;

public record ContractParty(
        String  name,
        String  taxId,
        String  address,
        String  signatoryName,
        String  signatoryRole,
        String  email,
        String  country,       // ISO 3166-1 alpha-2, nullable
        boolean taxResident    // false => puede aplicar retención IRNR
) {
    public ContractParty(String name, String taxId, String address,
                          String signatoryName, String signatoryRole, String email) {
        this(name, taxId, address, signatoryName, signatoryRole, email, null, true);
    }

    /** Sin ningún dato que merezca guardarse (ser residente fiscal es el valor por defecto). */
    public boolean isEmpty() {
        return name == null && taxId == null && address == null && signatoryName == null
                && signatoryRole == null && email == null && country == null && taxResident;
    }
}
