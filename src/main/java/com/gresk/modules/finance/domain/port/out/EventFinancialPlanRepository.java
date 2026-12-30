package com.gresk.modules.finance.domain.port.out;

import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.EventFinancialPlanId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface EventFinancialPlanRepository {

    /** @throws com.gresk.modules.finance.domain.exception.EventFinancialPlanAlreadyExistsException si es nuevo y el concierto ya tiene uno */
    EventFinancialPlan save(EventFinancialPlan plan);

    Optional<EventFinancialPlan> findByIdAndPromoterId(EventFinancialPlanId id, PromoterId promoterId);

    Optional<EventFinancialPlan> findByEvent(EventId eventId, PromoterId promoterId);
}
