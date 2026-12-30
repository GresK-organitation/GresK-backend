package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.ApproveExpenseUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ApproveExpenseService implements ApproveExpenseUseCase {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ExpenseRepository expenses;

    @Override
    public void execute(UUID showId, UUID expenseId, UUID promoterId) {
        ExpenseLine line = registers.lock(showId, promoterId).line(expenseId);
        if (line.fromContract()) throw new ExpenseRuleException("El caché se aprueba en la liquidación del artista.");
        Expense expense = owned.find(line, promoterId);
        expense.approve();
        expenses.save(expense);
    }
}
