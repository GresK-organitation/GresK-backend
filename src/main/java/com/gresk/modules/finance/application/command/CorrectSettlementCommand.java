package com.gresk.modules.finance.application.command;

import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Los datos buenos de una liquidación que estaba mal.
 *
 * @param ticketingCommission lo que cobra quien vende las entradas, sin IVA; {@code null} para la que esté apuntada en los gastos
 */
public record CorrectSettlementCommand(UUID promoterId, UUID settlementId, SettlementDealType dealType, BigDecimal guaranteedAmount,
                                       BigDecimal artistPercentage, BigDecimal revenueThreshold, PercentageBase percentageBase,
                                       BigDecimal ticketingCommission) {

    public CreateSettlementAgreementCommand agreement(UUID contractId) {
        return new CreateSettlementAgreementCommand(promoterId, contractId, dealType, guaranteedAmount, artistPercentage, revenueThreshold, percentageBase);
    }
}
