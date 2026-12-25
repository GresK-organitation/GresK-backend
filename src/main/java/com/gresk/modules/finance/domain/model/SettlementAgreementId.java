package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record SettlementAgreementId(UUID value) {

    public static SettlementAgreementId generate() {
        return new SettlementAgreementId(UUID.randomUUID());
    }
}
