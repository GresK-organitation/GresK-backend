package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.shared.domain.exception.BusinessRuleException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Cómo se ve un contrato. Cada contrato guarda su copia: cambiar la marca de la promotora no altera
 * los que ya existen.
 */
public record ContractLayout(
        String  title,          // null = «Contrato de …» según el tipo
        String  intro,
        String  footer,
        UUID    logoId,
        String  logoPosition,   // LEFT, CENTER, RIGHT, NONE
        String  logoSize,       // SMALL, MEDIUM, LARGE
        String  accentColor,    // #RRGGBB
        boolean pageNumbers
) {
    private static final Set<String> POSITIONS = Set.of("LEFT", "CENTER", "RIGHT", "NONE");
    private static final Set<String> SIZES = Set.of("SMALL", "MEDIUM", "LARGE");
    public static final String DEFAULT_COLOR = "#000000";

    public ContractLayout {
        title = blank(title, 160);
        intro = blank(intro, 2000);
        footer = blank(footer, 500);
        logoPosition = oneOf(logoPosition, POSITIONS, "LEFT");
        logoSize = oneOf(logoSize, SIZES, "MEDIUM");
        accentColor = color(accentColor);
    }

    public static ContractLayout branded(CompanyBranding branding) {
        return new ContractLayout(null, null, branding.footerText(), branding.logoId(), "LEFT", "MEDIUM",
                branding.accentColor(), true);
    }

    public static String color(String value) {
        if (value == null || value.isBlank()) return DEFAULT_COLOR;
        if (!value.matches("#[0-9a-fA-F]{6}")) throw new BusinessRuleException("INVALID_CONTRACT_LAYOUT", "El color se indica como #RRGGBB");
        return value.toUpperCase(Locale.ROOT);
    }

    private static String oneOf(String value, Set<String> allowed, String fallback) {
        if (value == null || value.isBlank()) return fallback;
        if (!allowed.contains(value)) throw new BusinessRuleException("INVALID_CONTRACT_LAYOUT", "Valor no admitido: " + value);
        return value;
    }

    private static String blank(String value, int max) {
        if (value == null || value.isBlank()) return null;
        if (value.length() > max) throw new BusinessRuleException("INVALID_CONTRACT_LAYOUT", "Texto demasiado largo (máximo " + max + ")");
        return value.trim();
    }
}
