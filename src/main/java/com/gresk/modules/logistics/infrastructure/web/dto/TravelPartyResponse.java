package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.NeedType;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record TravelPartyResponse(UUID id, UUID tourId, List<Member> members, Instant updatedAt) {

    @Schema(name = "TravelPartyMemberResponse")
    public record Member(UUID id, PersonType personType, UUID personId, String displayName, TravelRole role, List<Need> needs,
                         Preference roomingPreference, boolean active) {}

    @Schema(name = "IndividualNeedResponse")
    public record Need(NeedType type, String description) {}

    @Schema(name = "RoomingPreferenceResponse")
    public record Preference(RoomType preferredRoomType, UUID preferredRoommateId, Set<UUID> doNotShareWith) {}
}
