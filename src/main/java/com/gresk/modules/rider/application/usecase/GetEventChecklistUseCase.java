package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.model.ChecklistChanges;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import java.util.List;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.ForbiddenOperationException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.rider.domain.exception.ChecklistNotFoundException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.port.out.ChecklistRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetEventChecklistUseCase {

    private final ChecklistRepositoryPort checklistRepository;
    private final EventRepository eventRepository;
    private final RiderRepositoryPort riderRepository;

    public record Result(EventRiderChecklist checklist, ChecklistChanges changes) {}

    @Transactional(readOnly = true)
    public Result execute(String eventId, String promoterId) {
        Event event = eventRepository.findById(EventId.of(eventId))
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));
        if (!event.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ForbiddenOperationException("Event does not belong to this promoter");
        }
        EventRiderChecklist checklist = checklistRepository.findByEventId(EventId.of(eventId))
                .orElseThrow(() -> new ChecklistNotFoundException(eventId));
        ChecklistChanges changes = riderRepository.findById(checklist.getRiderId())
                .map(checklist::changesAgainst)
                .orElseGet(() -> new ChecklistChanges(List.of(), List.of(), List.of()));
        return new Result(checklist, changes);
    }
}
