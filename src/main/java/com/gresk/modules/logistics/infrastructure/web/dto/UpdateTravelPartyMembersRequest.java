package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateTravelPartyMembersRequest(@Size(max = 200) List<@NotNull @Valid TravelPartyMemberRequest> members) {

    public List<TravelPartyMember> toMembers() {
        return members == null ? List.of() : members.stream().map(TravelPartyMemberRequest::toMember).toList();
    }
}
