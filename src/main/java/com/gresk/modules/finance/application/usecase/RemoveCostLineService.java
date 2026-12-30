package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.RemoveCostLineUseCase;
import com.gresk.modules.finance.domain.exception.CostLineInUseException;
import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.port.out.EventFinancialPlanRepository;
import com.gresk.modules.finance.domain.port.out.SupplierInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RemoveCostLineService implements RemoveCostLineUseCase {

    private final FinanceLookup lookup;
    private final EventFinancialPlanRepository plans;
    private final SupplierInvoiceRepository supplierInvoices;

    @Override
    public void execute(UUID planId, UUID costLineId, UUID promoterId) {
        EventFinancialPlan plan = lookup.plan(planId, promoterId);
        CostLineId line = new CostLineId(costLineId);
        plan.removeCostLine(line);
        if (supplierInvoices.existsByCostLine(line)) throw new CostLineInUseException(costLineId);
        plans.save(plan);
    }
}
