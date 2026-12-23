package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.UpdateChecklistUseCase;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateChecklistService implements UpdateChecklistUseCase {

    private final OwnedChecklists ownedChecklists;
    private final OwnedRiders ownedRiders;
    private final ChecklistRepository checklists;

    @Override
    public EventRiderChecklist execute(UUID eventId, UUID riderId, UUID promoterId) {
        EventRiderChecklist checklist = ownedChecklists.find(eventId, promoterId);
        checklist.syncWith(ownedRiders.find(riderId != null ? riderId : checklist.getRiderId().value(), promoterId));
        return checklists.save(checklist);
    }
}
