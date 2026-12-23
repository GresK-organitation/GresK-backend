package com.gresk.modules.logistics.domain.model.valueobject;

import java.util.List;
import java.util.UUID;

/** Una persona del grupo de viaje. @param id el suyo dentro del grupo: con él se la nombra en los viajes y las habitaciones */
public record TravelPartyMember(UUID id, PersonRef person, String displayName, TravelRole role, List<IndividualNeed> needs,
                                RoomingPreference roomingPreference, boolean active) {

    public TravelPartyMember {
        if (id == null) id = UUID.randomUUID();
        Texts.present(person, "Indica quién es cada persona");
        displayName = Texts.required(displayName, "Indica el nombre de cada persona");
        Texts.present(role, "Indica el papel de cada persona");
        needs = needs == null ? List.of() : List.copyOf(needs);
        if (roomingPreference == null) roomingPreference = RoomingPreference.NONE;
    }

    public boolean accepts(TravelPartyMember roommate) {
        return !roomingPreference.doNotShareWith().contains(roommate.id()) && !roommate.roomingPreference.doNotShareWith().contains(id);
    }

    public boolean prefers(TravelPartyMember roommate) {
        return roommate.id().equals(roomingPreference.preferredRoommateId());
    }
}
