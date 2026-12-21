package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.event.api.ReservedSeatView;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class EventTicketingService implements EventTicketingApi {

    private final EventRepository eventRepository;

    @Override
    public ReservedSeatView reserveSeat(UUID eventId) {
        Event event = eventRepository.findByIdForUpdate(new EventId(eventId))
                .orElseThrow(() -> new EventNotFoundException(eventId.toString()));
        event.assertCanSellTickets(Instant.now());
        event.decrementCapacity();
        eventRepository.save(event);

        Price price = event.effectivePrice();
        return new ReservedSeatView(price.amount(), price.currency());
    }
}
