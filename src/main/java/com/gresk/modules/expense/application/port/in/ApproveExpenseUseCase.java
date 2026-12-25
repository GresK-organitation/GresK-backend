package com.gresk.modules.expense.application.port.in;

import java.util.UUID;

/** Dar por buena la factura de un gasto. */
public interface ApproveExpenseUseCase {

    void execute(UUID showId, UUID expenseId, UUID promoterId);
}
