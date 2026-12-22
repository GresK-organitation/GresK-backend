package com.gresk.modules.passport.infrastructure.adapter;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.passport.domain.exception.EventNotFoundForStampException;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventStampInfoAdapter implements EventStampInfoPort {

    private final EventApi events;

    @Override
    public EventStampInfo fetch(UUID eventId) {
        EventView event = events.find(eventId)
                .orElseThrow(() -> new EventNotFoundForStampException("Evento no encontrado: " + eventId));
        return new EventStampInfo(
                eventId,
                event.promoterId(),
                event.title(),
                event.coverAssetId(),
                event.venue() != null ? event.venue().id() : null,
                event.venueName(),
                event.city(),
                event.totalCapacity() != null ? event.totalCapacity() : Integer.MAX_VALUE,
                event.date()
        );
    }
}
