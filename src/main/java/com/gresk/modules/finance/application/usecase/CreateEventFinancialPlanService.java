package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.finance.application.port.in.CreateEventFinancialPlanUseCase;
import com.gresk.modules.finance.domain.exception.EventFinancialPlanAlreadyExistsException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateEventFinancialPlanService implements CreateEventFinancialPlanUseCase {

    private final EventFinancialPlanRepository plans;
    private final EventApi events;

    @Override
    public EventFinancialPlan execute(UUID eventId, UUID promoterId, BigDecimal deviationThresholdPercentage) {
        events.getOwned(eventId, promoterId);
        EventId event = new EventId(eventId);
        PromoterId owner = PromoterId.of(promoterId);
        if (plans.findByEvent(event, owner).isPresent()) throw new EventFinancialPlanAlreadyExistsException(eventId);
        return plans.save(EventFinancialPlan.create(owner, event, deviationThresholdPercentage));
    }
}
