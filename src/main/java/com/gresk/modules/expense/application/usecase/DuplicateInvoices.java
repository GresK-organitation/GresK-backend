package com.gresk.modules.expense.application.usecase;

import com.gresk.modules.expense.domain.exception.DuplicateExpenseInvoiceException;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Avisa antes de apuntar dos veces la misma factura, que es como se acaba pagando dos veces. */
@Component
@RequiredArgsConstructor
class DuplicateInvoices {

    private final ExpenseRepository expenses;

    /** @throws DuplicateExpenseInvoiceException si otro gasto de la promotora tiene ese número y ese beneficiario */
    void requireNone(Expense expense) {
        ExpenseDetails details = expense.getDetails();
        if (details.invoiceNumber() == null || details.beneficiary() == null) return;
        if (expenses.existsOtherWithInvoice(expense.getId(), expense.getPromoterId(), details.beneficiary(), details.invoiceNumber())) {
            throw new DuplicateExpenseInvoiceException(details.invoiceNumber(), details.beneficiary());
        }
    }
}
