package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.ImportPlannedCostsUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.show.api.PlannedCostView;
import com.gresk.modules.show.api.ShowFinancesApi;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ImportPlannedCostsService implements ImportPlannedCostsUseCase {

    private final ExpenseRegisters registers;
    private final ExpenseRepository expenses;
    private final ShowFinancesApi shows;

    @Override
    public void execute(UUID showId, UUID promoterId) {
        ExpenseRegister register = registers.lock(showId, promoterId);
        register.requireOpen();
        if (register.lines().stream().anyMatch(line -> !line.fromContract())) {
            throw new ExpenseRuleException("Esta producción ya tiene gastos apuntados.");
        }
        boolean hasArtistFees = !register.lines().isEmpty();
        Instant now = Instant.now();
        for (PlannedCostView cost : shows.findPlannedCosts(showId, promoterId)) {
            CostSubcategory category = toCategory(cost.category());
            // El caché de un artista con contrato ya está: copiarlo lo contaría dos veces.
            if (cost.amount().signum() <= 0 || (category == CostSubcategory.ARTIST_FEE && hasArtistFees)) continue;
            expenses.save(Expense.create(PromoterId.of(promoterId), showId, ExpenseDetails.planned(category, cost.label(), cost.amount()), now));
        }
    }

    private static CostSubcategory toCategory(String planned) {
        return switch (planned) {
            case "VENUE_RENTAL" -> CostSubcategory.VENUE_RENTAL;
            case "ARTIST_FEES" -> CostSubcategory.ARTIST_FEE;
            case "PRODUCTION_TECHNICAL" -> CostSubcategory.PRODUCTION;
            case "INSURANCE" -> CostSubcategory.INSURANCE;
            case "TICKETING_FEES" -> CostSubcategory.TICKETING_COMMISSION;
            default -> CostSubcategory.OTHER;
        };
    }
}
