package com.gresk.modules.expense.infrastructure.web.dto;

import java.util.List;
import java.util.UUID;

/** @param closingBlockers lo que impide cerrar la producción; vacío si ya se puede */
public record ExpenseRegisterResponse(ProductionResponse production, ExpenseTotalsResponse totals, List<ExpenseResponse> expenses,
                                      List<ClosingBlocker> closingBlockers) {

    public record ClosingBlocker(String message, UUID expenseId) {}
}
