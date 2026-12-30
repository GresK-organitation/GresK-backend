package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.domain.model.EventFinancialPlan;

import java.math.BigDecimal;
import java.util.UUID;

/** Abre el presupuesto de un concierto propio. */
public interface CreateEventFinancialPlanUseCase {

    EventFinancialPlan execute(UUID eventId, UUID promoterId, BigDecimal deviationThresholdPercentage);
}
