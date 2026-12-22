package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.application.command.LinkRiderToEventCommand;
import com.gresk.modules.rider.domain.exception.*;
import com.gresk.modules.rider.domain.exception.ChecklistAlreadyExistsException;
import com.gresk.modules.rider.domain.exception.RiderIncompletException;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.ChecklistRepositoryPort;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkRiderToEventUseCase {

    private final RiderRepositoryPort    riderRepository;
    private final ChecklistRepositoryPort checklistRepository;
    private final EventApi events;

    @Transactional
    public EventRiderChecklist execute(LinkRiderToEventCommand command) {
        RiderId riderId  = RiderId.of(command.riderId());
        EventId eventId  = EventId.of(command.eventId());
        PromoterId promoterId = PromoterId.of(command.promoterId());

        TechnicalRider rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new RiderNotFoundException(command.riderId()));

        if (rider.getStatus() != RiderStatus.PUBLISHED || rider.isArchived()) {
            throw new RiderIncompletException("márcalo como listo antes de vincularlo a un show");
        }
        if (!rider.getPromoterId().equals(promoterId)) {
            throw new RiderNotOwnedException(command.riderId());
        }

        events.getOwned(eventId.value(), promoterId.value());

        if (checklistRepository.findByEventId(eventId).isPresent()) {
            throw new ChecklistAlreadyExistsException(command.eventId());
        }

        EventRiderChecklist checklist = EventRiderChecklist.create(eventId, rider);
        return checklistRepository.save(checklist);
    }
}
