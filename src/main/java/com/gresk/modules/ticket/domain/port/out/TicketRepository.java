package com.gresk.modules.ticket.domain.port.out;

import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketSales;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Entradas guardadas. Vendida = pagada y no anulada, usada o no. */
public interface TicketRepository {

    /**
     * @throws com.gresk.modules.ticket.domain.exception.DuplicateTicketException si esa persona ya tiene una entrada sin cancelar
     *         para el evento
     */
    Ticket save(Ticket ticket);

    Optional<Ticket> findById(TicketId id);

    /**
     * Igual que {@link #findById}, pero bloquea la entrada hasta el final de la transacción. Es obligatorio para cambiar su
     * estado: dos escaneos a la vez no pueden dar los dos por buena la misma entrada.
     */
    Optional<Ticket> findByIdForUpdate(TicketId id);

    /** Las entradas de un concierto que no están canceladas, bloqueadas hasta que acabe la transacción. */
    List<Ticket> findActiveForUpdate(EventId eventId);

    /** Entradas en {@code PENDING_PAYMENT} reservadas antes de {@code limit}, las más antiguas primero. */
    List<TicketId> findPendingPaymentBefore(Instant limit);

    /** Las de una persona en cualquier estado, la última compra primero. */
    PageResult<Ticket> findByUser(UserId userId, PageQuery page);

    /** Las vendidas a una persona, la última compra primero. */
    List<Ticket> findSoldTo(UserId userId);

    /** Las vendidas de un evento. */
    List<Ticket> findSold(EventId eventId);

    /** Las personas con la entrada de ese evento escaneada. */
    List<UserId> findAttendees(EventId eventId);

    /** Si ya tiene entrada para el evento, sin contar las canceladas. */
    boolean existsActive(UserId userId, EventId eventId);

    /** Totales de lo vendido por evento. Los que no han vendido nada no aparecen. */
    Map<EventId, TicketSales> sumSales(Set<EventId> eventIds);
}
