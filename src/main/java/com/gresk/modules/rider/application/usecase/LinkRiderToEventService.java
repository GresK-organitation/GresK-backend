package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.application.port.in.LinkRiderToEventUseCase;
import com.gresk.modules.rider.domain.exception.ChecklistAlreadyExistsException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class LinkRiderToEventService implements LinkRiderToEventUseCase {

    private final OwnedRiders ownedRiders;
    private final ChecklistRepository checklists;
    private final EventApi events;

    @Override
    public EventRiderChecklist execute(UUID eventId, UUID riderId, UUID promoterId) {
        Rider rider = ownedRiders.find(riderId, promoterId);
        events.getOwned(eventId, promoterId);
        if (checklists.findByEvent(new EventId(eventId)).isPresent()) throw new ChecklistAlreadyExistsException(eventId);
        return checklists.save(EventRiderChecklist.create(new EventId(eventId), rider));
    }
}
