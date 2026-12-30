package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateSettlementAgreementCommand(UUID promoterId, UUID contractId, SettlementDealType dealType, BigDecimal guaranteedAmount,
                                               BigDecimal artistPercentage, BigDecimal revenueThreshold, PercentageBase percentageBase) {

    public DealTerms terms(String currency) {
        return new DealTerms(dealType, money(guaranteedAmount, currency), artistPercentage, money(revenueThreshold, currency), percentageBase);
    }

    private static Money money(BigDecimal amount, String currency) {
        return amount == null ? null : Money.of(amount, currency);
    }
}
