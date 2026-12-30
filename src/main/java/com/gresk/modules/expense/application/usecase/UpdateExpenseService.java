package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.command.ExpenseCommand;
import com.gresk.modules.expense.application.port.in.UpdateExpenseUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseFields;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class UpdateExpenseService implements UpdateExpenseUseCase {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ExpenseRepository expenses;
    private final EmailInvoices emailInvoices;
    private final DuplicateInvoices duplicates;

    @Override
    public void execute(UUID showId, UUID expenseId, UUID promoterId, ExpenseCommand command) {
        ExpenseRegister register = registers.lock(showId, promoterId);
        ExpenseLine line = register.line(expenseId);
        boolean closed = register.production().isClosed();
        if (line.fromContract()) {
            completeFee(line, closed, promoterId, command);
            return;
        }
        Expense expense = owned.find(line, promoterId);
        ExpenseDetails before = expense.getDetails();
        expense.change(command.details(), closed);
        if (!command.confirmDuplicate() && !expense.getDetails().sameNumber(before)) duplicates.requireNone(expense);
        emailInvoices.attach(expense, command.emailAttachmentId());
        expenses.save(expense);
    }

    private void completeFee(ExpenseLine fee, boolean closed, UUID promoterId, ExpenseCommand command) {
        boolean taxesChange = !ExpenseFields.same(fee.vatRate(), command.vatRate())
                || !ExpenseFields.same(fee.withholdingRate(), command.withholdingRate());
        if (taxesChange && closed) throw new ExpenseRuleException("La producción ya está cerrada: los impuestos no se pueden cambiar.");
        if (taxesChange && fee.paid().signum() > 0 && fee.pending().signum() == 0) {
            throw new ExpenseRuleException("Este caché ya está pagado: los impuestos no se pueden cambiar.");
        }
        expenses.save(ArtistFeeExtras.of(PromoterId.of(promoterId), fee, command.vatRate(), command.withholdingRate(), command.iban(), command.note()));
    }
}
