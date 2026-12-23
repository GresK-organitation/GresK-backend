package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** No existe o es de otra promotora. */
public class SupplierNotFoundException extends NotFoundException {
    public SupplierNotFoundException(UUID supplierId) {
        super("SUPPLIER_NOT_FOUND", "Supplier not found: " + supplierId);
    }
}
