package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.ListRoomingListsByTourUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListRoomingListsByTourService implements ListRoomingListsByTourUseCase {

    private final LogisticsLookups lookups;
    private final RoomingListRepository roomingLists;

    @Override
    public PageResult<RoomingList> execute(UUID tourId, UUID promoterId, PageQuery page) {
        Tour tour = lookups.tour(tourId, promoterId);
        return roomingLists.findPageByTour(tour.getId(), tour.getPromoterId(), page);
    }
}
