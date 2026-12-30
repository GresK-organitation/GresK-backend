package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.EventFinancialPlan;

import java.util.UUID;

/** El presupuesto de un concierto. */
public interface GetEventFinancialPlanUseCase {

    EventFinancialPlan execute(UUID eventId, UUID promoterId);
}
