package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;

import java.util.UUID;

/** Reparte las habitaciones entre quienes viajan, según sus preferencias. Sustituye al reparto que hubiera. */
public interface GenerateRoomAssignmentsUseCase {

    /**
     * @throws TravelPartyNotFoundException       si la gira no tiene grupo de viaje
     * @throws InsufficientRoomAllotmentException si no caben todos
     */
    RoomingList execute(UUID roomingListId, UUID promoterId);
}
