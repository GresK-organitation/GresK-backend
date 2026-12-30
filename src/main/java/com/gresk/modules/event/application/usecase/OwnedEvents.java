package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca un evento de una promotora para cambiarlo, bloqueado hasta el final de la transacción. */
@Component
@RequiredArgsConstructor
class OwnedEvents {

    private final EventRepository events;

    Event findForUpdate(UUID eventId, UUID promoterId) {
        return events.findByIdForUpdate(new EventId(eventId))
                .filter(event -> event.getPromoterId().value().equals(promoterId))
                .orElseThrow(() -> new EventNotFoundException(eventId));
    }
}
