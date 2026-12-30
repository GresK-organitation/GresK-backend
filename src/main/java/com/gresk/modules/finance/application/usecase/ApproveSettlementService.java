package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.ApproveSettlementUseCase;
import com.gresk.modules.finance.domain.exception.SettlementBeforeEventException;
import com.gresk.modules.finance.domain.exception.SettlementOutdatedException;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ApproveSettlementService implements ApproveSettlementUseCase {

    private final FinanceLookup lookup;
    private final SettlementBalance balance;
    private final EventApi events;
    private final EventEconomics economics;
    private final SettlementViews views;

    @Override
    public SettlementDetails execute(UUID settlementId, UUID promoterId) {
        Settlement settlement = lookup.settlement(settlementId, promoterId);
        SettlementAgreement agreement = lookup.agreement(settlement.getAgreementId().value(), promoterId);
        settlement.approve();
        requireFinalBoxOffice(settlement, promoterId);
        return views.of(balance.scheduleRemaining(settlement, agreement));
    }

    /** Ya no se venden entradas y las vendidas son las del cálculo que ha visto la promotora. */
    private void requireFinalBoxOffice(Settlement settlement, UUID promoterId) {
        EventView event = events.getOwned(settlement.getEventId().value(), promoterId);
        if (!event.isSaleOver(Instant.now())) throw new SettlementBeforeEventException();
        if (!settlement.getBreakdown().isFor(economics.boxOffice(event))) throw new SettlementOutdatedException();
    }
}
