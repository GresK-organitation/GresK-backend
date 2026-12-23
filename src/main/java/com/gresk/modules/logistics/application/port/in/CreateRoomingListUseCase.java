package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;

import java.util.List;
import java.util.UUID;

public interface CreateRoomingListUseCase {

    RoomingList execute(UUID tourId, UUID promoterId, HotelStay stay, List<RoomAllotment> allotments);
}
