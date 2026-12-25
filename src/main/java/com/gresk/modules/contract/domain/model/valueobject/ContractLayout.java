package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.exception.InvalidContractLayoutException;

import java.util.Locale;
import java.util.UUID;

/**
 * Cómo se ve un contrato. Cada uno guarda su copia: cambiar la marca de la promotora no altera los que ya existen.
 *
 * @param title       {@code null} para «Contrato de …» según el tipo
 * @param accentColor {@code #RRGGBB}
 */
public record ContractLayout(String title, String intro, String footer, UUID logoId, LogoPosition logoPosition, LogoSize logoSize,
                             String accentColor, boolean pageNumbers) {

    public static final String DEFAULT_COLOR = "#000000";

    public ContractLayout {
        title = text(title, 160);
        intro = text(intro, 2000);
        footer = text(footer, 500);
        if (logoPosition == null) logoPosition = LogoPosition.LEFT;
        if (logoSize == null) logoSize = LogoSize.MEDIUM;
        accentColor = color(accentColor);
    }

    public static ContractLayout branded(CompanyBranding branding) {
        return new ContractLayout(null, null, branding.footerText(), branding.logoId(), LogoPosition.LEFT, LogoSize.MEDIUM,
                branding.accentColor(), true);
    }

    static String color(String value) {
        if (value == null || value.isBlank()) return DEFAULT_COLOR;
        if (!value.matches("#[0-9a-fA-F]{6}")) throw new InvalidContractLayoutException("El color se indica como #RRGGBB.");
        return value.toUpperCase(Locale.ROOT);
    }

    static String text(String value, int max) {
        if (value == null || value.isBlank()) return null;
        if (value.length() > max) throw new InvalidContractLayoutException("Texto demasiado largo (máximo " + max + ").");
        return value.trim();
    }
}
