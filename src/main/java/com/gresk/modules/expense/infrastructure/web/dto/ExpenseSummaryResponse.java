package com.gresk.modules.expense.infrastructure.web.dto;

import java.util.List;

/** @param open los que aún no están pagados del todo */
public record ExpenseSummaryResponse(ProductionResponse production, ExpenseTotalsResponse totals, List<ExpenseResponse> open) {}
