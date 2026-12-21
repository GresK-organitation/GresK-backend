package com.gresk.modules.finance.infrastructure.adapter;

import com.gresk.modules.expense.application.ExpenseQueryService;
import com.gresk.modules.finance.domain.port.out.ProductionCostProviderPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductionCostProviderAdapter implements ProductionCostProviderPort {

    private final ExpenseQueryService expenses;

    @Override
    public Optional<List<Cost>> costsOfEvent(UUID eventId, PromoterId promoterId) {
        return expenses.ofEvent(eventId, promoterId.value())
                .filter(r -> !r.expenses().isEmpty())
                .map(r -> r.expenses().stream().map(e -> new Cost(e.category(), e.forecast(), e.variable())).toList());
    }
}
