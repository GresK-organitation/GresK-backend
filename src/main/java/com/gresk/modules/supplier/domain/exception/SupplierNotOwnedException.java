package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class SupplierNotOwnedException extends ForbiddenException {
    public SupplierNotOwnedException(String supplierId) {
        super("SUPPLIER_NOT_OWNED", "Supplier " + supplierId + " does not belong to the requesting promoter");
    }
}
