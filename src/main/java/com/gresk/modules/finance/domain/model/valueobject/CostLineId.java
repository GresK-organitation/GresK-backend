package com.gresk.modules.finance.domain.model.valueobject;

import java.util.UUID;

public record CostLineId(UUID value) {

    public static CostLineId generate() {
        return new CostLineId(UUID.randomUUID());
    }
}
