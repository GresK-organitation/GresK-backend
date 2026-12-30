package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;

import java.util.List;
import java.util.UUID;

/** Quién duerme en una habitación. @param occupantIds miembros del grupo de viaje */
public record RoomAssignment(UUID id, RoomType roomType, List<UUID> occupantIds, String roomNumber) {

    public RoomAssignment {
        if (id == null) id = UUID.randomUUID();
        Texts.present(roomType, "Indica el tipo de cada habitación");
        if (occupantIds == null || occupantIds.isEmpty()) throw new InvalidLogisticsDataException("Indica quién duerme en cada habitación");
        occupantIds = List.copyOf(occupantIds);
        roomNumber = Texts.optional(roomNumber);
    }

    public static RoomAssignment of(RoomType roomType, UUID... occupantIds) {
        return new RoomAssignment(null, roomType, List.of(occupantIds), null);
    }
}
