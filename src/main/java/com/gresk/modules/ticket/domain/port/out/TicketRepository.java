package com.gresk.modules.ticket.domain.port.out;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository {

    /**
     * @throws com.gresk.modules.ticket.domain.exception.DuplicateTicketException si esa persona ya
     *         tiene una entrada sin cancelar para el evento
     */
    Ticket save(Ticket ticket);

    Optional<Ticket> findById(TicketId id);

    /**
     * Igual que {@link #findById} pero bloquea la entrada hasta el final de la transacción. Para
     * cambiar su estado: dos escaneos a la vez no pueden dar los dos por buena la misma entrada.
     */
    Optional<Ticket> findByIdForUpdate(TicketId id);

    /** Entradas en {@code PENDING_PAYMENT} reservadas antes de {@code limit}, las más antiguas primero. */
    List<TicketId> findPendingPaymentBefore(Instant limit);

    /** Entradas de una persona, sin las pendientes de pago. */
    List<Ticket> findByUserId(UserId userId);

    /** Entradas de una persona en cualquier estado. */
    List<Ticket> findAllByUserId(UUID userId);

    /** Si ya tiene entrada para el evento, sin contar las canceladas. */
    boolean existsByUserIdAndEventId(UUID userId, UUID eventId);

    /** Entradas de un evento, sin las pendientes de pago: aún no son ventas. */
    List<Ticket> findByEventId(EventId eventId);
}
