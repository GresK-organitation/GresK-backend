package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record SettlementId(UUID value) {

    public static SettlementId generate() {
        return new SettlementId(UUID.randomUUID());
    }
}
