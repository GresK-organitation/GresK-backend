package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;

import java.util.List;
import java.util.UUID;

/** El reparto con los nombres de quienes duermen en cada habitación, para mandárselo al hotel. */
public interface ExportRoomingListUseCase {

    List<RoomOccupancy> execute(UUID roomingListId, UUID promoterId);
}
