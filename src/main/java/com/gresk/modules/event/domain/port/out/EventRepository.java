package com.gresk.modules.event.domain.port.out;

import com.gresk.modules.event.domain.model.CalendarEvent;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    Event save(Event event);
    Optional<Event> findById(EventId id);
    /**
     * Igual que {@link #findById} pero bloquea la fila hasta el final de la transacción. Para
     * leer-modificar-guardar precio o aforo: {@code save} escribe el evento entero, así que sin
     * bloqueo una compra simultánea desharía un cambio de precio (y al revés).
     */
    Optional<Event> findByIdForUpdate(EventId id);
    List<Event> findAll(EventFilter filter, PageRequest pageRequest);
    long count(EventFilter filter);
    boolean     existsById(EventId id);
    List<Event> findLastMinute();
    List<Event> findEligibleForFlashDeal();
    List<Event> findWithExpiredDiscount();
    List<CalendarEvent> findCalendarEventsByPromoter(PromoterId promoterId, Instant from, Instant to);
}
