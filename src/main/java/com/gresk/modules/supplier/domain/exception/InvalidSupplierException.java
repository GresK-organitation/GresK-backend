package com.gresk.modules.supplier.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Faltan datos del proveedor o de uno de sus precios. */
public class InvalidSupplierException extends ValidationException {
    public InvalidSupplierException(String message) {
        super("INVALID_SUPPLIER", message);
    }
}
