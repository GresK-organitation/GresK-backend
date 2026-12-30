package com.gresk.modules.logistics.infrastructure.persistence.mapper;

import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.TravelPartyId;
import com.gresk.modules.logistics.domain.model.valueobject.IndividualNeed;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.infrastructure.persistence.entity.IndividualNeedEmbeddable;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TravelPartyEntity;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TravelPartyMemberEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class TravelPartyEntityMapper {

    public TravelParty toDomain(TravelPartyEntity entity) {
        return TravelParty.reconstitute(new TravelPartyId(entity.getId()), new TourId(entity.getTourId()), PromoterId.of(entity.getPromoterId()),
                entity.getMembers().stream().map(TravelPartyEntityMapper::toDomain).toList(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public TravelPartyEntity toEntity(TravelParty travelParty) {
        TravelPartyEntity entity = TravelPartyEntity.builder()
                .id(travelParty.getId().value()).tourId(travelParty.getTourId().value()).promoterId(travelParty.getPromoterId().value())
                .createdAt(travelParty.getCreatedAt()).updatedAt(travelParty.getUpdatedAt())
                .build();
        for (TravelPartyMember member : travelParty.getMembers()) entity.getMembers().add(toEntity(member, entity, entity.getMembers().size()));
        return entity;
    }

    private static TravelPartyMember toDomain(TravelPartyMemberEntity member) {
        return new TravelPartyMember(member.getId(), new PersonRef(member.getPersonType(), member.getPersonId()), member.getDisplayName(),
                member.getRole(), member.getNeeds().stream().map(need -> new IndividualNeed(need.getType(), need.getDescription())).toList(),
                new RoomingPreference(member.getPreferredRoomType(), member.getPreferredRoommateId(), member.getDoNotShareWith()),
                member.isActive());
    }

    private static TravelPartyMemberEntity toEntity(TravelPartyMember member, TravelPartyEntity travelParty, int position) {
        RoomingPreference preference = member.roomingPreference();
        TravelPartyMemberEntity entity = TravelPartyMemberEntity.builder()
                .id(member.id()).travelParty(travelParty).position(position)
                .personType(member.person().type()).personId(member.person().personId())
                .displayName(member.displayName()).role(member.role()).active(member.active())
                .preferredRoomType(preference.preferredRoomType()).preferredRoommateId(preference.preferredRoommateId())
                .doNotShareWith(new HashSet<>(preference.doNotShareWith()))
                .build();
        for (IndividualNeed need : member.needs()) {
            entity.getNeeds().add(new IndividualNeedEmbeddable(need.type(), need.description(), entity.getNeeds().size()));
        }
        return entity;
    }
}
