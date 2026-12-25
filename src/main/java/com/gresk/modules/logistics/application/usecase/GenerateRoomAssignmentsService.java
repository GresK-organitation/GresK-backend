package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GenerateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.modules.logistics.domain.service.RoomingListGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class GenerateRoomAssignmentsService implements GenerateRoomAssignmentsUseCase {

    private final LogisticsLookups lookups;
    private final RoomingListRepository roomingLists;

    @Override
    public RoomingList execute(UUID roomingListId, UUID promoterId) {
        RoomingList roomingList = lookups.roomingList(roomingListId, promoterId);
        TravelParty travelParty = lookups.travelPartyOf(roomingList.getTourId().value(), promoterId);
        roomingList.assign(RoomingListGenerator.generate(travelParty.getActiveMembers(), roomingList.getAllotments()));
        return roomingLists.save(roomingList);
    }
}
