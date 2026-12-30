package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Los gastos apuntados de una promotora. El de otra es como si no existiera. */
@Component
@RequiredArgsConstructor
class OwnedExpenses {

    private final ExpenseRepository expenses;

    Expense find(ExpenseLine line, UUID promoterId) {
        return expenses.findByIdAndPromoterId(new ExpenseId(line.id()), PromoterId.of(promoterId))
                .orElseThrow(() -> new ExpenseNotFoundException("No encontramos ese gasto."));
    }
}
