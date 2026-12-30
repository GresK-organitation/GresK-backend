package com.gresk.modules.logistics.domain.model;

import java.util.UUID;

public record CrewMemberId(UUID value) {

    public static CrewMemberId generate() {
        return new CrewMemberId(UUID.randomUUID());
    }
}
