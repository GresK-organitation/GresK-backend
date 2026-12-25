package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record SupplierInvoiceId(UUID value) {

    public static SupplierInvoiceId generate() {
        return new SupplierInvoiceId(UUID.randomUUID());
    }
}
