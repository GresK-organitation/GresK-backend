package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record RoomingPreferenceRequest(RoomType preferredRoomType, UUID preferredRoommateId, @Size(max = 200) Set<@NotNull UUID> doNotShareWith) {

    public RoomingPreference toPreference() {
        return new RoomingPreference(preferredRoomType, preferredRoommateId, doNotShareWith);
    }
}
