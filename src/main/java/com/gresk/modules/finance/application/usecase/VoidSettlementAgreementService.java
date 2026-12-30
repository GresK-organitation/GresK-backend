package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.VoidSettlementAgreementUseCase;
import com.gresk.modules.finance.domain.exception.InvalidSettlementStatusTransitionException;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VoidSettlementAgreementService implements VoidSettlementAgreementUseCase {

    private final FinanceLookup lookup;
    private final SettlementAgreementRepository agreements;
    private final SettlementRepository settlements;

    @Override
    public void execute(UUID agreementId, UUID promoterId) {
        SettlementAgreement agreement = lookup.agreement(agreementId, promoterId);
        settlements.findCurrent(agreement.getId()).ifPresent(settlement -> {
            if (settlement.getStatus() != SettlementStatus.DRAFT) {
                throw new InvalidSettlementStatusTransitionException("No se puede anular un acuerdo con una liquidación aprobada o pagada.");
            }
            settlement.voidSettlement();
            settlements.save(settlement);
        });
        agreement.voidAgreement();
        agreements.save(agreement);
    }
}
