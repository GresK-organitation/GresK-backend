package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;

import java.util.List;
import java.util.UUID;

/** Cambia el hotel, las noches y las habitaciones contratadas. Si cambia cuántas hay, el reparto se vacía. */
public interface UpdateRoomingListUseCase {

    RoomingList execute(UUID roomingListId, UUID promoterId, HotelStay stay, List<RoomAllotment> allotments);
}
