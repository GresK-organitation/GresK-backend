package com.gresk.modules.event.domain.port.out;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.event.domain.model.CalendarEvent;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository {
    Event save(Event event);
    Optional<Event> findById(EventId id);
    /**
     * Igual que {@link #findById} pero bloquea la fila hasta el final de la transacción. Para
     * leer-modificar-guardar precio o aforo: {@code save} escribe el evento entero, así que sin
     * bloqueo una compra simultánea desharía un cambio de precio (y al revés).
     */
    Optional<Event> findByIdForUpdate(EventId id);
    /**
     * Ocupa {@code seats} plazas de forma atómica en la base de datos, sin leer antes el aforo: dos
     * compras simultáneas de la última plaza no pueden conseguirla las dos. Al ocupar la última, el
     * evento pasa a {@code SOLD_OUT}.
     *
     * @return {@code false} si no quedan plazas suficientes o el evento ya no está publicado
     */
    boolean tryReserveSeats(EventId id, int seats);

    /** Devuelve plazas ocupadas; un evento {@code SOLD_OUT} vuelve a {@code PUBLISHED}. */
    void releaseSeats(EventId id, int seats);

    PageResult<Event> findAll(EventFilter filter, PageQuery page);

    /** El primero por fecha de los que cumplen el filtro. */
    Optional<Event> findEarliest(EventFilter filter);

    /** Los {@code limit} más recientes por fecha, de nuevo a antiguo. */
    List<Event> findLatest(EventFilter filter, int limit);
    long count(EventFilter filter);
    boolean     existsById(EventId id);
    List<Event> findLastMinute();
    List<Event> findEligibleForFlashDeal();
    List<Event> findWithExpiredDiscount();
    List<CalendarEvent> findCalendarEventsByPromoter(PromoterId promoterId, Instant from, Instant to);

    /** Si el evento existe y es de esa promotora. */
    boolean existsByIdAndPromoter(UUID eventId, UUID promoterId);
}
