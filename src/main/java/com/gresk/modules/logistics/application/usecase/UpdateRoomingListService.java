package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateRoomingListUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRoomingListService implements UpdateRoomingListUseCase {

    private final LogisticsLookups lookups;
    private final RoomingListRepository roomingLists;

    @Override
    public RoomingList execute(UUID roomingListId, UUID promoterId, HotelStay stay, List<RoomAllotment> allotments) {
        RoomingList roomingList = lookups.roomingList(roomingListId, promoterId);
        roomingList.update(stay, allotments);
        return roomingLists.save(roomingList);
    }
}
