package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GetRoomingListUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetRoomingListService implements GetRoomingListUseCase {

    private final LogisticsLookups lookups;

    @Override
    public RoomingList execute(UUID roomingListId, UUID promoterId) {
        return lookups.roomingList(roomingListId, promoterId);
    }
}
