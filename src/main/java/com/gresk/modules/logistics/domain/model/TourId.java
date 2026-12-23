package com.gresk.modules.logistics.domain.model;

import java.util.UUID;

public record TourId(UUID value) {

    public static TourId generate() {
        return new TourId(UUID.randomUUID());
    }
}
