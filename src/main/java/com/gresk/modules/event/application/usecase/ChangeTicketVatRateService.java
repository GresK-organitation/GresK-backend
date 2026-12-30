package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.ChangeTicketVatRateUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ChangeTicketVatRateService implements ChangeTicketVatRateUseCase {

    private final EventRepository events;
    private final OwnedEvents ownedEvents;
    private final EventLineups lineups;

    @Override
    public EventDetails execute(UUID eventId, UUID promoterId, BigDecimal rate) {
        Event event = ownedEvents.findForUpdate(eventId, promoterId);
        event.changeTicketVatRate(rate);
        return lineups.of(events.save(event));
    }
}
