package com.gresk.modules.finance.domain.model.valueobject;

import com.gresk.modules.finance.domain.exception.InvalidDealTermsException;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;

/**
 * Lo pactado con el artista. Lleva exactamente los datos que pide su tipo.
 *
 * @param artistPercentage de 0 a 100
 * @param percentageBase   sobre qué va el porcentaje; sin indicar, la taquilla sin IVA ni comisión
 */
public record DealTerms(SettlementDealType type, Money guaranteedAmount, BigDecimal artistPercentage, Money revenueThreshold,
                        PercentageBase percentageBase) {

    public DealTerms {
        if (type == null) throw new InvalidDealTermsException("Indica el tipo de acuerdo.");
        require(type.hasGuarantee(), guaranteedAmount, "importe garantizado");
        require(type.hasPercentage(), artistPercentage, "porcentaje del artista");
        require(type.hasThreshold(), revenueThreshold, "umbral de ingresos");
        if (artistPercentage != null && !Percentages.isValid(artistPercentage)) {
            throw new InvalidDealTermsException("El porcentaje del artista tiene que estar entre 0 y 100.");
        }
        if (percentageBase == null || !type.hasPercentage()) percentageBase = PercentageBase.NET_BOX_OFFICE;
    }

    /** Si para saber cuánto cobra hace falta la comisión de venta de entradas. */
    public boolean needsTicketingCommission() {
        return type.hasPercentage() && percentageBase.deductsCommission();
    }

    private static void require(boolean expected, Object value, String name) {
        if (expected && value == null) throw new InvalidDealTermsException("Falta el " + name + ".");
        if (!expected && value != null) throw new InvalidDealTermsException("Este tipo de acuerdo no lleva " + name + ".");
    }
}
