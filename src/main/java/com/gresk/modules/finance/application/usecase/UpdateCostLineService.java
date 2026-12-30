package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.finance.application.command.CostLineCommand;
import com.gresk.modules.finance.application.port.in.UpdateCostLineUseCase;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateCostLineService implements UpdateCostLineUseCase {

    private final FinanceLookup lookup;
    private final EventFinancialPlanRepository plans;
    private final EventApi events;

    @Override
    public CostLine execute(UUID planId, UUID costLineId, UUID promoterId, CostLineCommand command) {
        EventFinancialPlan plan = lookup.plan(planId, promoterId);
        CostLine line = command.toLine(new CostLineId(costLineId), events.get(plan.getEventId().value()).currency());
        plan.updateCostLine(line);
        plans.save(plan);
        return line;
    }
}
