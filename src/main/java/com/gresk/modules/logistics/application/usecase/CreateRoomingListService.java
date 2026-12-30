package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.CreateRoomingListUseCase;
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
public class CreateRoomingListService implements CreateRoomingListUseCase {

    private final LogisticsLookups lookups;
    private final RoomingListRepository roomingLists;

    @Override
    public RoomingList execute(UUID tourId, UUID promoterId, HotelStay stay, List<RoomAllotment> allotments) {
        return roomingLists.save(RoomingList.create(lookups.tour(tourId, promoterId), stay, allotments));
    }
}
