package com.gresk.modules.logistics.domain.model;

import java.util.UUID;

public record ItineraryId(UUID value) {

    public static ItineraryId generate() {
        return new ItineraryId(UUID.randomUUID());
    }
}
