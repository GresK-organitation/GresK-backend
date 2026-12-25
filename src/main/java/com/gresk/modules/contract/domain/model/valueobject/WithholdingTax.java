package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.exception.InvalidContractDataException;

import java.math.BigDecimal;

/**
 * La retención que se aplica al caché.
 *
 * @param ratePercentage de 0 a 100; {@code null} mientras no se ha indicado
 * @param taxBase        suele ser el caché, salvo que se pacte un importe neto de impuestos
 */
public record WithholdingTax(WithholdingTaxType type, BigDecimal ratePercentage, BigDecimal taxBase, BigDecimal withheldAmount,
                             String exemptionReason) {

    private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);

    public WithholdingTax {
        if (type == null) type = WithholdingTaxType.NONE;
        if (type != WithholdingTaxType.NONE && ratePercentage != null
                && (ratePercentage.signum() < 0 || ratePercentage.compareTo(MAX_RATE) > 0)) {
            throw new InvalidContractDataException("La retención va de 0 a 100 %.");
        }
        taxBase = FinancialTerms.rounded(taxBase);
        withheldAmount = FinancialTerms.rounded(withheldAmount);
        exemptionReason = Texts.blankToNull(exemptionReason);
    }

    public static WithholdingTax none() {
        return new WithholdingTax(WithholdingTaxType.NONE, null, null, null, null);
    }

    public boolean applies() {
        return type != WithholdingTaxType.NONE;
    }
}
