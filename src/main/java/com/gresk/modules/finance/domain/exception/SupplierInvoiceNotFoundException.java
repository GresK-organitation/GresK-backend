package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class SupplierInvoiceNotFoundException extends NotFoundException {
    public SupplierInvoiceNotFoundException(UUID id) {
        super("SUPPLIER_INVOICE_NOT_FOUND", "Supplier invoice not found: " + id);
    }
}
