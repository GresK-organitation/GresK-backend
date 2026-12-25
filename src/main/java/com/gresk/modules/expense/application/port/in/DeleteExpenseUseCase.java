package com.gresk.modules.expense.application.port.in;

import java.util.UUID;

/** Borrar un gasto que no esté pagado. */
public interface DeleteExpenseUseCase {

    void execute(UUID showId, UUID expenseId, UUID promoterId);
}
