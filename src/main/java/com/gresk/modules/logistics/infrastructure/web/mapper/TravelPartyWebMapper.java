package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.infrastructure.web.dto.TravelPartyResponse;
import org.springframework.stereotype.Component;

@Component
public class TravelPartyWebMapper {

    public TravelPartyResponse toResponse(TravelParty travelParty) {
        return new TravelPartyResponse(travelParty.getId().value(), travelParty.getTourId().value(),
                travelParty.getMembers().stream().map(TravelPartyWebMapper::toResponse).toList(), travelParty.getUpdatedAt());
    }

    private static TravelPartyResponse.Member toResponse(TravelPartyMember member) {
        RoomingPreference preference = member.roomingPreference();
        return new TravelPartyResponse.Member(member.id(), member.person().type(), member.person().personId(), member.displayName(), member.role(),
                member.needs().stream().map(need -> new TravelPartyResponse.Need(need.type(), need.description())).toList(),
                new TravelPartyResponse.Preference(preference.preferredRoomType(), preference.preferredRoommateId(), preference.doNotShareWith()),
                member.active());
    }
}
