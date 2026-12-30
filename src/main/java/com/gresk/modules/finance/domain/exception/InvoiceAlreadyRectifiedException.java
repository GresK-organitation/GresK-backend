package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class InvoiceAlreadyRectifiedException extends ConflictException {
    public InvoiceAlreadyRectifiedException(String invoiceNumber) {
        super("INVOICE_ALREADY_RECTIFIED", "Invoice already rectified: " + invoiceNumber);
    }
}
