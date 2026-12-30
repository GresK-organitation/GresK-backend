package com.gresk.modules.contract.domain.model;

import java.util.UUID;

public record ContractVersionId(UUID value) {

    public static ContractVersionId generate() {
        return new ContractVersionId(UUID.randomUUID());
    }
}
