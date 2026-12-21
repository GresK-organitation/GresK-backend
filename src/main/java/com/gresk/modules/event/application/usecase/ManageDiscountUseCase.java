package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.ForbiddenOperationException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

/** La promotora decide el precio de su evento en cualquier momento hasta que empieza. */
@Service
@RequiredArgsConstructor
@Transactional
public class ManageDiscountUseCase {

    private final EventRepository eventRepository;

    public Event set(String eventId, String promoterId, BigDecimal price,
                     Integer startsHoursBefore, Integer durationHours) {
        Event event = findOwned(eventId, promoterId);
        event.setDiscount(price, startsHoursBefore, durationHours, Instant.now());
        return eventRepository.save(event);
    }

    public Event remove(String eventId, String promoterId) {
        Event event = findOwned(eventId, promoterId);
        event.endDiscount();
        return eventRepository.save(event);
    }

    private Event findOwned(String eventId, String promoterId) {
        Event event = eventRepository.findByIdForUpdate(EventId.of(eventId))
                .orElseThrow(() -> new EventNotFoundException("Event not found with ID: " + eventId));
        if (!event.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ForbiddenOperationException("Promoter is not the owner of this event");
        }
        return event;
    }
}
