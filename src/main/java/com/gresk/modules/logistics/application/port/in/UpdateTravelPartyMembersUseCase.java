package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;

import java.util.List;
import java.util.UUID;

/** Sustituye a todo el grupo de viaje. */
public interface UpdateTravelPartyMembersUseCase {

    TravelParty execute(UUID travelPartyId, UUID promoterId, List<TravelPartyMember> members);
}
