package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.RoomingListId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface RoomingListRepository {

    RoomingList save(RoomingList roomingList);

    Optional<RoomingList> findById(RoomingListId id, PromoterId promoterId);

    /** Por fecha de entrada. */
    PageResult<RoomingList> findPageByTour(TourId tourId, PromoterId promoterId, PageQuery page);

    /** Todos, por fecha de entrada. */
    List<RoomingList> findByTour(TourId tourId, PromoterId promoterId);
}
