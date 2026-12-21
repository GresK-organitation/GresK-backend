package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class InvoiceNotFoundException extends NotFoundException {
    public InvoiceNotFoundException(String id) {
        super("INVOICE_NOT_FOUND", "Invoice not found: " + id);
    }
}
