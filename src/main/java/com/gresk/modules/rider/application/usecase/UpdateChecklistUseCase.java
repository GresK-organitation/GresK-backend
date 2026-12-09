package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.ForbiddenOperationException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.rider.domain.exception.ChecklistNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderIncompletException;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.RiderId;
import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.ChecklistRepositoryPort;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pone al día el checklist de un show con su rider, o lo cambia por otro, conservando lo confirmado. */
@Service
@RequiredArgsConstructor
public class UpdateChecklistUseCase {

    private final ChecklistRepositoryPort checklistRepository;
    private final RiderRepositoryPort     riderRepository;
    private final EventRepository         eventRepository;

    /** @param riderId rider nuevo; null para actualizar con el que ya tiene */
    @Transactional
    public EventRiderChecklist execute(String eventId, String riderId, String promoterId) {
        PromoterId promoter = PromoterId.of(promoterId);
        Event event = eventRepository.findById(EventId.of(eventId))
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));
        if (!event.getPromoterId().equals(promoter)) {
            throw new ForbiddenOperationException("Event does not belong to this promoter");
        }
        EventRiderChecklist checklist = checklistRepository.findByEventId(EventId.of(eventId))
                .orElseThrow(() -> new ChecklistNotFoundException(eventId));

        RiderId targetId = riderId != null ? RiderId.of(riderId) : checklist.getRiderId();
        TechnicalRider rider = riderRepository.findById(targetId)
                .orElseThrow(() -> new RiderNotFoundException(targetId.toString()));
        if (!rider.getPromoterId().equals(promoter)) {
            throw new RiderNotOwnedException(targetId.toString());
        }
        boolean switching = !targetId.equals(checklist.getRiderId());
        if (switching && (rider.getStatus() != RiderStatus.PUBLISHED || rider.isArchived())) {
            throw new RiderIncompletException("márcalo como listo antes de vincularlo a un show");
        }
        checklist.syncWith(rider);
        return checklistRepository.save(checklist);
    }
}
