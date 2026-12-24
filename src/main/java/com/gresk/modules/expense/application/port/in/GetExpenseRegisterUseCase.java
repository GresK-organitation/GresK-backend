package com.gresk.modules.expense.application.port.in;

import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;

import java.util.UUID;

/** Los gastos de una producción con sus totales. */
public interface GetExpenseRegisterUseCase {

    ExpenseRegister execute(UUID showId, UUID promoterId);
}
