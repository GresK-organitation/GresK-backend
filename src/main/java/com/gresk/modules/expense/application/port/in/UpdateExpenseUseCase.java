package com.gresk.modules.expense.application.port.in;

import com.gresk.modules.expense.application.command.ExpenseCommand;

import java.util.UUID;

/** Cambiar un gasto o completar los impuestos del caché de un artista. */
public interface UpdateExpenseUseCase {

    void execute(UUID showId, UUID expenseId, UUID promoterId, ExpenseCommand command);
}
