package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SupplierNotFoundException extends NotFoundException {
    public SupplierNotFoundException(String supplierId) {
        super("SUPPLIER_NOT_FOUND", "Supplier not found: " + supplierId);
    }
}
