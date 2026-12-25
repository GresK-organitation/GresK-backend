package com.gresk.modules.ticket.application.usecase;

import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketSales;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

class InMemoryTickets implements TicketRepository {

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
    public List<Ticket> findActiveForUpdate(EventId eventId) {
        return where(t -> t.getEventId().equals(eventId) && t.getStatus() != TicketStatus.CANCELLED);
    }

    @Override
    public List<TicketId> findPendingPaymentBefore(Instant limit) {
        return where(t -> t.getStatus() == TicketStatus.PENDING_PAYMENT && t.getPurchasedAt().isBefore(limit))
                .stream().map(Ticket::getId).toList();
    }

    @Override
    public PageResult<Ticket> findByUser(UserId userId, PageQuery page) {
        List<Ticket> mine = where(t -> t.getUserId().equals(userId));
        return new PageResult<>(mine.stream().skip(page.offset()).limit(page.size()).toList(), page, mine.size());
    }

    @Override
    public List<Ticket> findSoldTo(UserId userId) {
        return where(t -> t.getUserId().equals(userId) && t.getStatus().isSold());
    }

    @Override
    public List<Ticket> findSold(EventId eventId) {
        return where(t -> t.getEventId().equals(eventId) && t.getStatus().isSold());
    }

    @Override
    public List<UserId> findAttendees(EventId eventId) {
        return where(t -> t.getEventId().equals(eventId) && t.getStatus() == TicketStatus.USED).stream().map(Ticket::getUserId).toList();
    }

    @Override
    public boolean existsActive(UserId userId, EventId eventId) {
        return !where(t -> t.getUserId().equals(userId) && t.getEventId().equals(eventId) && t.getStatus() != TicketStatus.CANCELLED).isEmpty();
    }

    @Override
    public Map<EventId, TicketSales> sumSales(Set<EventId> eventIds) {
        Map<EventId, TicketSales> sales = new HashMap<>();
        for (EventId id : eventIds) {
            List<Ticket> sold = findSold(id);
            List<BigDecimal> prices = sold.stream().map(Ticket::getPricePaid).filter(Objects::nonNull).toList();
            if (!sold.isEmpty()) {
                sales.put(id, new TicketSales(sold.size(), prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add), sold.size() - prices.size(),
                        (int) sold.stream().filter(ticket -> ticket.getStatus() == TicketStatus.USED).count()));
            }
        }
        return sales;
    }

    private List<Ticket> where(Predicate<Ticket> condition) {
        return tickets.values().stream().filter(condition).toList();
    }
}
