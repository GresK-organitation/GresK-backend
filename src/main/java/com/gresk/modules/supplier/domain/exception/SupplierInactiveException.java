package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

import java.util.UUID;

public class SupplierInactiveException extends BusinessRuleException {
    public SupplierInactiveException(UUID supplierId) {
        super("SUPPLIER_INACTIVE", "Supplier is inactive: " + supplierId);
    }
}
