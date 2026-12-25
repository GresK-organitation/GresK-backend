package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.application.command.PayExpensesCommand;
import com.gresk.modules.expense.application.port.in.PayExpensesUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseFields;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseLine;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseRegister;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.modules.finance.api.ArtistPayment;
import com.gresk.modules.finance.api.ArtistPaymentApi;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class PayExpensesService implements PayExpensesUseCase {

    private final ExpenseRegisters registers;
    private final OwnedExpenses owned;
    private final ExpenseRepository expenses;
    private final ArtistPaymentApi artistPayments;

    private static final String BANK_TRANSFER = "Transferencia";

    @Override
    public void execute(UUID showId, UUID promoterId, PayExpensesCommand command) {
        if (command.expenseIds() == null || command.expenseIds().isEmpty()) throw new InvalidExpenseException("Elige al menos un gasto.");
        LocalDate today = ExpenseCalendar.today();
        LocalDate date = command.paidDate() != null ? command.paidDate() : today;
        if (date.isAfter(today)) throw new InvalidExpenseException("La fecha de pago no puede ser futura.");
        String written = ExpenseFields.text(command.method(), 50);
        String method = written == null ? BANK_TRANSFER : written;

        ExpenseRegister register = registers.lock(showId, promoterId);
        for (UUID id : new LinkedHashSet<>(command.expenseIds())) {
            ExpenseLine line = register.line(id);
            requirePayable(line, method);
            if (line.fromContract()) payArtist(line, register.production().currency(), promoterId, date, method);
            else pay(line, promoterId, date, method);
        }
    }

    private static void requirePayable(ExpenseLine line, String method) {
        if (line.status() == ExpenseStatus.PAID) throw new ExpenseRuleException(line.beneficiary() + " ya está pagado.");
        if (line.status() != ExpenseStatus.APPROVED || line.nextPayment() == null) {
            throw new ExpenseRuleException(line.beneficiary() + " no se puede pagar hasta que esté aprobado.");
        }
        if (line.iban() == null && BANK_TRANSFER.equalsIgnoreCase(method)) {
            throw new ExpenseRuleException("Falta el IBAN de " + line.beneficiary() + ".");
        }
    }

    private void pay(ExpenseLine line, UUID promoterId, LocalDate date, String method) {
        Expense expense = owned.find(line, promoterId);
        expense.pay(date, method);
        expenses.save(expense);
    }

    private void payArtist(ExpenseLine line, String currency, UUID promoterId, LocalDate date, String method) {
        ArtistFee fee = line.artistFee();
        ArtistPayment payment = new ArtistPayment(date, method, fee.withholdingKind(line.withholdingRate()), line.withholdingRate());
        UUID installmentId = line.nextPayment().installmentId();
        if (installmentId != null) {
            artistPayments.payInstallment(installmentId, promoterId, payment);
            return;
        }
        // El contrato no tenía plazos creados: se anota el resto del caché como uno.
        artistPayments.payRemainingFee(fee.contractId(), fee.settlement() == null ? null : fee.settlement().id(), promoterId,
                Money.of(fee.remaining(), currency), payment);
    }
}
