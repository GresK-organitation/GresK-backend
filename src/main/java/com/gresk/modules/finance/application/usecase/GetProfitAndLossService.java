package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.application.port.in.GetProfitAndLossUseCase;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanNotFoundException;
import com.gresk.modules.finance.domain.model.valueobject.ProfitAndLoss;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetProfitAndLossService implements GetProfitAndLossUseCase {

    private final EventApi events;
    private final EventEconomics economics;

    @Override
    public ProfitAndLoss execute(UUID eventId, UUID promoterId) {
        EventView event = events.getOwned(eventId, promoterId);
        return economics.profitAndLoss(event).orElseThrow(() -> new EventFinancialPlanNotFoundException(eventId));
    }
}
