package com.gresk.modules.expense.application.port.in;

import com.gresk.modules.expense.application.command.PayExpensesCommand;

import java.util.UUID;

/** Anotar como pagados varios gastos a la vez. O se anotan todos o ninguno. */
public interface PayExpensesUseCase {

    void execute(UUID showId, UUID promoterId, PayExpensesCommand command);
}
