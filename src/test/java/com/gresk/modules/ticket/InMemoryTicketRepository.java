package com.gresk.modules.ticket;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

class InMemoryTicketRepository implements TicketRepository {

    private final Map<TicketId, Ticket> tickets = new LinkedHashMap<>();

    @Override
    public Ticket save(Ticket ticket) {
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    @Override
    public Optional<Ticket> findById(TicketId id) {
        return Optional.ofNullable(tickets.get(id));
    }

    @Override
    public Optional<Ticket> findByIdForUpdate(TicketId id) {
        return findById(id);
    }

    @Override
    public List<TicketId> findPendingPaymentBefore(Instant limit) {
        return where(t -> t.getStatus() == TicketStatus.PENDING_PAYMENT && t.getPurchasedAt().toInstant().isBefore(limit))
                .stream().map(Ticket::getId).toList();
    }

    @Override
    public List<Ticket> findByUserId(UserId userId) {
        return where(t -> t.getUserId().equals(userId) && t.getStatus() != TicketStatus.PENDING_PAYMENT);
    }

    @Override
    public List<Ticket> findAllByUserId(UUID userId) {
        return where(t -> t.getUserId().value().equals(userId));
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return !where(t -> t.getUserId().value().equals(userId) && t.getEventId().value().equals(eventId)
                && t.getStatus() != TicketStatus.CANCELLED).isEmpty();
    }

    @Override
    public List<Ticket> findByEventId(EventId eventId) {
        return where(t -> t.getEventId().equals(eventId) && t.getStatus() != TicketStatus.PENDING_PAYMENT);
    }

    private List<Ticket> where(Predicate<Ticket> condition) {
        return tickets.values().stream().filter(condition).toList();
    }
}
