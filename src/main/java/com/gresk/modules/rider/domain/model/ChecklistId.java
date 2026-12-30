package com.gresk.modules.rider.domain.model;

import java.util.UUID;

public record ChecklistId(UUID value) {

    public static ChecklistId generate() {
        return new ChecklistId(UUID.randomUUID());
    }
}
