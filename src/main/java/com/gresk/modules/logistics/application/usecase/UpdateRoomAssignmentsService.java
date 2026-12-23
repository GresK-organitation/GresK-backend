package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.UpdateRoomAssignmentsUseCase;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRoomAssignmentsService implements UpdateRoomAssignmentsUseCase {

    private final LogisticsLookups lookups;
    private final RoomingListRepository roomingLists;

    @Override
    public RoomingList execute(UUID roomingListId, UUID promoterId, List<RoomAssignment> assignments) {
        RoomingList roomingList = lookups.roomingList(roomingListId, promoterId);
        roomingList.assign(assignments);
        return roomingLists.save(roomingList);
    }
}
