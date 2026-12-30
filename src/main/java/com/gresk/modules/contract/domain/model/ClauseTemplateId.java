package com.gresk.modules.contract.domain.model;

import java.util.UUID;

public record ClauseTemplateId(UUID value) {

    public static ClauseTemplateId generate() {
        return new ClauseTemplateId(UUID.randomUUID());
    }
}
