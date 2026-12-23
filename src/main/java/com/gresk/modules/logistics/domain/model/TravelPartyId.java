package com.gresk.modules.logistics.domain.model;

import java.util.UUID;

public record TravelPartyId(UUID value) {

    public static TravelPartyId generate() {
        return new TravelPartyId(UUID.randomUUID());
    }
}
