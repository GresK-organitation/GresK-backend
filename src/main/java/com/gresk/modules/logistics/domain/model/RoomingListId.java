package com.gresk.modules.logistics.domain.model;

import java.util.UUID;

public record RoomingListId(UUID value) {

    public static RoomingListId generate() {
        return new RoomingListId(UUID.randomUUID());
    }
}
