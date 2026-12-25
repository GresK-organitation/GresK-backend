package com.gresk.modules.contract.domain.model.valueobject;

import java.util.UUID;

/**
 * La marca de la promotora, que se copia en cada contrato nuevo.
 *
 * @param logoId     {@code null} si no ha subido ninguno
 * @param footerText {@code null} si no quiere pie
 */
public record CompanyBranding(UUID logoId, String accentColor, String footerText) {

    public CompanyBranding {
        accentColor = ContractLayout.color(accentColor);
        footerText = ContractLayout.text(footerText, 500);
    }

    public static CompanyBranding none() {
        return new CompanyBranding(null, null, null);
    }

    public CompanyBranding withLogo(UUID logoId) {
        return new CompanyBranding(logoId, accentColor, footerText);
    }
}
