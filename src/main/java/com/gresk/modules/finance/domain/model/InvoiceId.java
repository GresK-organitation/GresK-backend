package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record InvoiceId(UUID value) {

    public static InvoiceId generate() {
        return new InvoiceId(UUID.randomUUID());
    }
}
