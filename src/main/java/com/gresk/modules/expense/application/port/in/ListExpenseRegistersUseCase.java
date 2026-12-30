package com.gresk.modules.expense.application.port.in;

import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;

import java.util.List;
import java.util.UUID;

/** Los gastos de todas las producciones de una promotora, la fecha más lejana primero. */
public interface ListExpenseRegistersUseCase {

    List<ExpenseRegister> execute(UUID promoterId);
}
