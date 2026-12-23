package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.api.WithholdingKind;
import com.gresk.modules.finance.domain.exception.InvalidWithholdingException;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * La retención de un pago. Los tipos por defecto son orientativos y se pueden cambiar en cada pago: no se consulta ninguna tabla
 * oficial.
 *
 * @param ratePercentage de 0 a 100
 * @param withheldAmount lo que se ingresa en Hacienda en lugar de pagárselo al artista
 */
public record Withholding(WithholdingKind kind, BigDecimal ratePercentage, Money taxBase, Money withheldAmount, String exemptionReason) {

    /** @param rate {@code null} para el tipo por defecto. Sin retención no cuenta. */
    public static Withholding of(Money taxBase, WithholdingKind kind, BigDecimal rate, String exemptionReason) {
        if (kind == WithholdingKind.NONE) {
            return new Withholding(kind, BigDecimal.ZERO, taxBase, Money.zero(taxBase.currency()), null);
        }
        BigDecimal applied = rate == null ? defaultRate(kind) : rate;
        if (!Percentages.isValid(applied)) throw new InvalidWithholdingException("La retención tiene que estar entre 0 y 100.");
        return new Withholding(kind, applied, taxBase, taxBase.percentage(applied), exemptionReason);
    }

    /** Lo que cobra el artista. */
    public Money netAmount() {
        return taxBase.subtract(withheldAmount);
    }

    private static BigDecimal defaultRate(WithholdingKind kind) {
        return switch (kind) {
            case IRPF_DOMESTIC -> BigDecimal.valueOf(15);
            case IRNR_NON_RESIDENT -> BigDecimal.valueOf(24);
            case EU_REVERSE_CHARGE, NONE -> BigDecimal.ZERO;
        };
    }
}
