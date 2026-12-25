package com.gresk.modules.finance.domain.model;

import java.util.UUID;

public record EventFinancialPlanId(UUID value) {

    public static EventFinancialPlanId generate() {
        return new EventFinancialPlanId(UUID.randomUUID());
    }
}
