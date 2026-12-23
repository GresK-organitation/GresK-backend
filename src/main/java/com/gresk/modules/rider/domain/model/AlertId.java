package com.gresk.modules.rider.domain.model;

import java.util.UUID;

public record AlertId(UUID value) {

    public static AlertId generate() {
        return new AlertId(UUID.randomUUID());
    }
}
