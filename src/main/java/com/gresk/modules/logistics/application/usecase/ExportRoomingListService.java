package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;
import com.gresk.modules.logistics.application.port.in.ExportRoomingListUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExportRoomingListService implements ExportRoomingListUseCase {

    private final LogisticsLookups lookups;
    private final TravelPartyRepository travelParties;

    @Override
    public List<RoomOccupancy> execute(UUID roomingListId, UUID promoterId) {
        RoomingList roomingList = lookups.roomingList(roomingListId, promoterId);
        Map<UUID, String> names = travelParties.findByTour(roomingList.getTourId(), roomingList.getPromoterId())
                .map(TravelParty::getMembers).orElse(List.of()).stream()
                .collect(Collectors.toMap(TravelPartyMember::id, TravelPartyMember::displayName));
        return roomingList.getAssignments().stream().map(room -> new RoomOccupancy(room.roomType(), room.roomNumber(),
                room.occupantIds().stream().map(id -> names.getOrDefault(id, id.toString())).toList())).toList();
    }
}
