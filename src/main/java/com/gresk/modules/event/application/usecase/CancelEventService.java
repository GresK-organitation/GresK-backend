package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.event.EventCancelledEvent;
import com.gresk.modules.event.application.port.in.CancelEventUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CancelEventService implements CancelEventUseCase {

    private final EventRepository events;
    private final OwnedEvents ownedEvents;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void execute(UUID eventId, UUID promoterId) {
        Event event = ownedEvents.findForUpdate(eventId, promoterId);
        if (event.getStatus() == EventStatus.CANCELLED) return;
        event.cancel();
        event.endDiscount();
        events.save(event);
        eventPublisher.publishEvent(new EventCancelledEvent(eventId, promoterId));
    }
}
