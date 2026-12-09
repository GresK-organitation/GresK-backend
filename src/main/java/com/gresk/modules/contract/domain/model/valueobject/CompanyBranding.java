package com.gresk.modules.contract.domain.model.valueobject;

import java.util.UUID;

/** La marca de la promotora que se copia en los contratos nuevos y usa el PDF del rider. */
public record CompanyBranding(UUID logoId, String accentColor, String footerText) {

    public static CompanyBranding none() {
        return new CompanyBranding(null, ContractLayout.DEFAULT_COLOR, null);
    }
}
