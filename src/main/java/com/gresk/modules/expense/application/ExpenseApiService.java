package com.gresk.modules.expense.application;

import com.gresk.modules.expense.api.ExpenseApi;
import com.gresk.modules.expense.api.ProductionCostView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ExpenseApiService implements ExpenseApi {

    private final ExpenseQueryService expenses;

    @Override
    public Optional<List<ProductionCostView>> findCosts(UUID eventId, UUID promoterId) {
        return expenses.ofEvent(eventId, promoterId).filter(register -> !register.expenses().isEmpty())
                .map(register -> register.expenses().stream()
                        .map(expense -> new ProductionCostView(expense.category(), expense.forecast(), expense.variable())).toList());
    }
}
