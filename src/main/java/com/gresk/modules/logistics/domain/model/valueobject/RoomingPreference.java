package com.gresk.modules.logistics.domain.model.valueobject;

import java.util.Set;
import java.util.UUID;

/**
 * Cómo quiere dormir una persona. Los ids son de miembros del grupo de viaje.
 *
 * @param preferredRoomType   {@code null} si le da igual
 * @param preferredRoommateId solo cuenta si la otra persona también quiere; {@code null} si no tiene
 */
public record RoomingPreference(RoomType preferredRoomType, UUID preferredRoommateId, Set<UUID> doNotShareWith) {

    public static final RoomingPreference NONE = new RoomingPreference(null, null, Set.of());

    public RoomingPreference {
        doNotShareWith = doNotShareWith == null ? Set.of() : Set.copyOf(doNotShareWith);
    }
}
