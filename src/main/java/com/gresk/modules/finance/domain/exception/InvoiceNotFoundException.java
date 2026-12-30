package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class InvoiceNotFoundException extends NotFoundException {
    public InvoiceNotFoundException(UUID id) {
        super("INVOICE_NOT_FOUND", "Invoice not found: " + id);
    }
}
