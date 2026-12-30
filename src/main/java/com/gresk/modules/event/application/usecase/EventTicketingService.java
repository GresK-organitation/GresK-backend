package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventTicketingApi;
import com.gresk.modules.event.api.ReservedSeatView;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.EventSoldOutException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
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

    private final EventRepository events;

    @Override
    public ReservedSeatView reserveSeat(UUID eventId) {
        EventId id = new EventId(eventId);
        Event event = events.findById(id).orElseThrow(() -> new EventNotFoundException(eventId));
        event.assertCanSellTickets(Instant.now());
        // La lectura solo sirve para dar el motivo exacto: quien decide si queda plaza es la base de datos.
        if (!events.tryReserveSeats(id, 1)) throw new EventSoldOutException();
        Price price = event.effectivePrice();
        return new ReservedSeatView(price.amount(), price.currency());
    }

    @Override
    public void releaseSeat(UUID eventId) {
        events.releaseSeats(new EventId(eventId), 1);
    }

    @Override
    public void requireDoorsOpen(UUID eventId) {
        events.findById(new EventId(eventId)).orElseThrow(() -> new EventNotFoundException(eventId)).assertDoorsOpen(Instant.now());
    }

    @Override
    public boolean isOwnedBy(UUID eventId, UUID promoterId) {
        return events.existsByIdAndPromoter(new EventId(eventId), PromoterId.of(promoterId));
    }
}
