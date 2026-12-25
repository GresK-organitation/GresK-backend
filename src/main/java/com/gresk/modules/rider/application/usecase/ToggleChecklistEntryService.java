package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.ToggleChecklistEntryUseCase;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ToggleChecklistEntryService implements ToggleChecklistEntryUseCase {

    private final OwnedChecklists ownedChecklists;
    private final ChecklistRepository checklists;

    @Override
    public EventRiderChecklist execute(UUID eventId, UUID entryId, UUID promoterId, String notes) {
        EventRiderChecklist checklist = ownedChecklists.find(eventId, promoterId);
        checklist.toggleEntry(entryId, notes);
        return checklists.save(checklist);
    }
}
