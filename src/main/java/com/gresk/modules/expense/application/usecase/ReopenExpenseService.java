package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.ReopenExpenseUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ReopenExpenseService implements ReopenExpenseUseCase {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ExpenseRepository expenses;

    @Override
    public void execute(UUID showId, UUID expenseId, UUID promoterId) {
        ExpenseRegister register = registers.lock(showId, promoterId);
        ExpenseLine line = register.line(expenseId);
        if (line.fromContract()) throw new ExpenseRuleException("Los pagos de un artista se gestionan en su contrato.");
        Expense expense = owned.find(line, promoterId);
        expense.reopen();
        if (expense.getStatus() == ExpenseStatus.REVIEW) register.requireOpen();
        expenses.save(expense);
    }
}
