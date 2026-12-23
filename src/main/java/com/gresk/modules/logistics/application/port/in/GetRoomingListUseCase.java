package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;

import java.util.UUID;

public interface GetRoomingListUseCase {

    RoomingList execute(UUID roomingListId, UUID promoterId);
}
