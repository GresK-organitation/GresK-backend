package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.GetSettlementUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSettlementService implements GetSettlementUseCase {

    private final FinanceLookup lookup;

    @Override
    public SettlementDetails execute(UUID settlementId, UUID promoterId) {
        Settlement settlement = lookup.settlement(settlementId, promoterId);
        return new SettlementDetails(settlement, lookup.agreement(settlement.getAgreementId().value(), promoterId));
    }
}
