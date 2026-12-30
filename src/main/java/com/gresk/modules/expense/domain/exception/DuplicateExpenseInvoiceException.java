package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La misma factura del mismo beneficiario ya está apuntada en alguna producción. Se puede confirmar que es otra. */
public class DuplicateExpenseInvoiceException extends ConflictException {

    public DuplicateExpenseInvoiceException(String invoiceNumber, String beneficiary) {
        super("DUPLICATE_EXPENSE_INVOICE", "Ya tienes apuntada la factura " + invoiceNumber + " de " + beneficiary + ". Si es otra distinta, confírmalo.");
    }
}
