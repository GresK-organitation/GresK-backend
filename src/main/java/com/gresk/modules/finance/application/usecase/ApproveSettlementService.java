package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.ApproveSettlementUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ApproveSettlementService implements ApproveSettlementUseCase {

    private final FinanceLookup lookup;
    private final SettlementBalance balance;

    @Override
    public SettlementDetails execute(UUID settlementId, UUID promoterId) {
        Settlement settlement = lookup.settlement(settlementId, promoterId);
        SettlementAgreement agreement = lookup.agreement(settlement.getAgreementId().value(), promoterId);
        settlement.approve();
        return new SettlementDetails(balance.scheduleRemaining(settlement, agreement), agreement);
    }
}
