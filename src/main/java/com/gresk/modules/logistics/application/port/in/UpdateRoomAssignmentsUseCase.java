package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;

import java.util.List;
import java.util.UUID;

/** Sustituye el reparto por uno hecho a mano. */
public interface UpdateRoomAssignmentsUseCase {

    RoomingList execute(UUID roomingListId, UUID promoterId, List<RoomAssignment> assignments);
}
