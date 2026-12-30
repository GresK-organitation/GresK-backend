package com.gresk.modules.expense.application.port.in;

import java.util.UUID;

/** Deshacer el último paso de un gasto: el pago o la aprobación. */
public interface ReopenExpenseUseCase {

    void execute(UUID showId, UUID expenseId, UUID promoterId);
}
