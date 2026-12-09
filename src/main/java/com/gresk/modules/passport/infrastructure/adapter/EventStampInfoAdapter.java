package com.gresk.modules.passport.infrastructure.adapter;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.passport.domain.exception.EventNotFoundForStampException;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventStampInfoAdapter implements EventStampInfoPort {

    private final EventRepository eventRepository;

    @Override
    public EventStampInfo fetch(UUID eventId) {
        Event event = eventRepository.findById(EventId.of(eventId.toString()))
                .orElseThrow(() -> new EventNotFoundForStampException("Evento no encontrado: " + eventId));

        VenueSnapshot venue = event.getVenueSnapshot();

        return new EventStampInfo(
                eventId,
                event.getPromoterId().value(),
                event.getTitle(),
                event.getCoverImage() != null ? event.getCoverImage().value() : null,
                venue != null ? venue.venueId().value() : null,
                venue != null ? venue.venueName() : null,
                venue != null ? venue.city() : null,
                event.getCapacity() != null ? event.getCapacity().total() : Integer.MAX_VALUE,
                event.getEventDate()
        );
    }
}
