package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateTravelPartyMembersUseCase;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateTravelPartyMembersService implements UpdateTravelPartyMembersUseCase {

    private final LogisticsLookups lookups;
    private final TravelPartyRepository travelParties;

    @Override
    public TravelParty execute(UUID travelPartyId, UUID promoterId, List<TravelPartyMember> members) {
        TravelParty travelParty = lookups.travelParty(travelPartyId, promoterId);
        travelParty.replaceMembers(members);
        return travelParties.save(travelParty);
    }
}
