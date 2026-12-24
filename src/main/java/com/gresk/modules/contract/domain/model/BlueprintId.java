package com.gresk.modules.contract.domain.model;

import java.util.UUID;

public record BlueprintId(UUID value) {

    public static BlueprintId generate() {
        return new BlueprintId(UUID.randomUUID());
    }
}
