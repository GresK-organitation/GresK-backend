package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.GetEventFinancialPlanUseCase;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanNotFoundException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventFinancialPlanService implements GetEventFinancialPlanUseCase {

    private final EventFinancialPlanRepository plans;

    @Override
    public EventFinancialPlan execute(UUID eventId, UUID promoterId) {
        return plans.findByEvent(new EventId(eventId), PromoterId.of(promoterId)).orElseThrow(() -> new EventFinancialPlanNotFoundException(eventId));
    }
}
