package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.port.in.DeleteExpenseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class DeleteExpenseService implements DeleteExpenseUseCase {

    private final ExpenseDocuments documents;

    @Override
    public void execute(UUID showId, UUID expenseId, UUID promoterId) {
        documents.discard(documents.deleteExpense(showId, expenseId, promoterId));
    }
}
