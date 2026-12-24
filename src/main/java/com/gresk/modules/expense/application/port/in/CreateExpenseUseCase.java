package com.gresk.modules.expense.application.port.in;

import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.expense.domain.model.ExpenseId;

import java.util.UUID;

/** Apuntar un gasto en una producción abierta. */
public interface CreateExpenseUseCase {

    ExpenseId execute(UUID showId, UUID promoterId, ExpenseCommand command);
}
