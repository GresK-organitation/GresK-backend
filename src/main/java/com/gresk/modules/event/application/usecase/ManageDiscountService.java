package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.command.SetDiscountCommand;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.RemoveDiscountUseCase;
import com.gresk.modules.event.application.port.in.SetDiscountUseCase;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/** La promotora decide el precio de su evento en cualquier momento hasta que empieza. */
@Service
@RequiredArgsConstructor
@Transactional
public class ManageDiscountService implements SetDiscountUseCase, RemoveDiscountUseCase {

    private final EventRepository events;
    private final OwnedEvents ownedEvents;
    private final EventLineups lineups;

    @Override
    public EventDetails execute(SetDiscountCommand command) {
        Event event = ownedEvents.findForUpdate(command.eventId(), command.promoterId());
        event.setDiscount(command.price(), command.startsHoursBefore(), command.durationHours(), Instant.now());
        return lineups.of(events.save(event));
    }

    @Override
    public EventDetails execute(UUID eventId, UUID promoterId) {
        Event event = ownedEvents.findForUpdate(eventId, promoterId);
        event.endDiscount();
        return lineups.of(events.save(event));
    }
}
