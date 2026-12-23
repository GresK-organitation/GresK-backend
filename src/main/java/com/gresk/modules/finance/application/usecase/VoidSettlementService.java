package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.VoidSettlementUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VoidSettlementService implements VoidSettlementUseCase {

    private final FinanceLookup lookup;
    private final SettlementRepository settlements;
    private final SettlementBalance balance;

    @Override
    public void execute(UUID settlementId, UUID promoterId) {
        Settlement settlement = lookup.settlement(settlementId, promoterId);
        settlement.voidSettlement();
        balance.cancelPending(settlements.save(settlement));
    }
}
