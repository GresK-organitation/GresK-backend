package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.expense.application.port.in.CreateExpenseUseCase;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class CreateExpenseService implements CreateExpenseUseCase {

    private final ExpenseRegisters registers;
    private final ExpenseRepository expenses;
    private final EmailInvoices emailInvoices;
    private final DuplicateInvoices duplicates;

    @Override
    public ExpenseId execute(UUID showId, UUID promoterId, ExpenseCommand command) {
        registers.lock(showId, promoterId).requireOpen();
        Expense expense = Expense.create(PromoterId.of(promoterId), showId, command.details(), Instant.now());
        if (!command.confirmDuplicate()) duplicates.requireNone(expense);
        emailInvoices.attach(expense, command.emailAttachmentId());
        return expenses.save(expense).getId();
    }
}
