package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record PaymentInstallmentId(UUID value) {

    public static PaymentInstallmentId generate() {
        return new PaymentInstallmentId(UUID.randomUUID());
    }
}
