package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las estancias de hotel de una gira, por fecha de entrada. */
public interface ListRoomingListsByTourUseCase {

    PageResult<RoomingList> execute(UUID tourId, UUID promoterId, PageQuery page);
}
