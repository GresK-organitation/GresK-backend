package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.finance.api.ProductionCost;
import com.gresk.modules.finance.api.ProductionCostProvider;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Los gastos de una producción, para el resultado y las liquidaciones de {@code finance}. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ProductionCostService implements ProductionCostProvider {

    private final ShowApi shows;
    private final ExpenseRegisters registers;

    @Override
    public Optional<List<ProductionCost>> findCosts(UUID eventId, UUID promoterId) {
        return shows.findByEvent(eventId, promoterId).map(show -> registers.get(show.id(), promoterId).lines()).filter(lines -> !lines.isEmpty())
                .map(lines -> lines.stream().map(line -> new ProductionCost(line.category(), line.forecast(), line.variable())).toList());
    }
}
