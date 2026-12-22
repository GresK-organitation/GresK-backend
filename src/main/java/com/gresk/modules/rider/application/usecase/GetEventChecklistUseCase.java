package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.domain.exception.ChecklistNotFoundException;
import com.gresk.modules.rider.domain.model.ChecklistChanges;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepositoryPort;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetEventChecklistUseCase {

    private final ChecklistRepositoryPort checklistRepository;
    private final EventApi events;
    private final RiderRepositoryPort riderRepository;

    public record Result(EventRiderChecklist checklist, ChecklistChanges changes) {}

    @Transactional(readOnly = true)
    public Result execute(String eventId, String promoterId) {
        events.getOwned(EventId.of(eventId).value(), PromoterId.of(promoterId).value());
        EventRiderChecklist checklist = checklistRepository.findByEventId(EventId.of(eventId))
                .orElseThrow(() -> new ChecklistNotFoundException(eventId));
        ChecklistChanges changes = riderRepository.findById(checklist.getRiderId())
                .map(checklist::changesAgainst)
                .orElseGet(() -> new ChecklistChanges(List.of(), List.of(), List.of()));
        return new Result(checklist, changes);
    }
}
