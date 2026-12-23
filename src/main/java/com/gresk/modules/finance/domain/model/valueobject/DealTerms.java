package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.domain.exception.InvalidDealTermsException;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * Lo pactado con el artista. Lleva exactamente los datos que pide su tipo.
 *
 * @param artistPercentage de 0 a 100
 */
public record DealTerms(SettlementDealType type, Money guaranteedAmount, BigDecimal artistPercentage, Money revenueThreshold) {

    public DealTerms {
        if (type == null) throw new InvalidDealTermsException("Indica el tipo de acuerdo.");
        require(type.hasGuarantee(), guaranteedAmount, "importe garantizado");
        require(type.hasPercentage(), artistPercentage, "porcentaje del artista");
        require(type.hasThreshold(), revenueThreshold, "umbral de ingresos");
        if (artistPercentage != null && !Percentages.isValid(artistPercentage)) {
            throw new InvalidDealTermsException("El porcentaje del artista tiene que estar entre 0 y 100.");
        }
    }

    private static void require(boolean expected, Object value, String name) {
        if (expected && value == null) throw new InvalidDealTermsException("Falta el " + name + ".");
        if (!expected && value != null) throw new InvalidDealTermsException("Este tipo de acuerdo no lleva " + name + ".");
    }
}
