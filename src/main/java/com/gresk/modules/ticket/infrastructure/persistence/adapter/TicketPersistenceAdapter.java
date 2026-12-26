package com.gresk.modules.ticket.infrastructure.persistence.adapter;

import com.gresk.modules.ticket.domain.exception.DuplicateTicketException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketSales;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.ticket.infrastructure.persistence.entity.TicketEntity;
import com.gresk.modules.ticket.infrastructure.persistence.mapper.TicketEntityMapper;
import com.gresk.modules.ticket.infrastructure.persistence.repository.TicketJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketPersistenceAdapter implements TicketRepository {

    private static final String ONE_TICKET_PER_USER_AND_EVENT = "uq_tickets_user_event";
    private static final Set<TicketStatus> SOLD = Arrays.stream(TicketStatus.values()).filter(TicketStatus::isSold).collect(Collectors.toSet());
    private static final Sort LATEST_FIRST = Sort.by("purchasedAt", "id").descending();

    private final TicketJpaRepository jpa;
    private final TicketEntityMapper mapper;

    @Override
    @Transactional
    public Ticket save(Ticket ticket) {
        TicketEntity changed = mapper.toEntity(ticket);
        TicketEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        try {
            // Con flush, la restricción de la base de datos salta aquí y no al cerrar la transacción.
            return mapper.toDomain(jpa.saveAndFlush(saved));
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                    && ONE_TICKET_PER_USER_AND_EVENT.equals(violation.getConstraintName())) {
                throw new DuplicateTicketException();
            }
            throw e;
        }
    }

    @Override
    public Optional<Ticket> findById(TicketId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Ticket> findByIdForUpdate(TicketId id) {
        return jpa.findByIdWithLock(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public List<Ticket> findActiveForUpdate(EventId eventId) {
        return toDomain(jpa.findByEventIdAndStatusNotWithLock(eventId.value(), TicketStatus.CANCELLED));
    }

    @Override
    public List<TicketId> findPendingPaymentBefore(Instant limit) {
        return jpa.findIdsByStatusBefore(TicketStatus.PENDING_PAYMENT, limit).stream().map(TicketId::new).toList();
    }

    @Override
    public PageResult<Ticket> findByUser(UserId userId, PageQuery page) {
        return Pages.toResult(jpa.findByUserId(userId.value(), Pages.toPageable(page, LATEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public List<Ticket> findSoldTo(UserId userId) {
        return toDomain(jpa.findByUserIdAndStatusIn(userId.value(), SOLD, LATEST_FIRST));
    }

    @Override
    public List<Ticket> findSold(EventId eventId) {
        return toDomain(jpa.findByEventIdAndStatusIn(eventId.value(), SOLD));
    }

    @Override
    public List<UserId> findAttendees(EventId eventId) {
        return jpa.findUserIds(eventId.value(), TicketStatus.USED).stream().map(UserId::of).toList();
    }

    @Override
    public boolean existsActive(UserId userId, EventId eventId) {
        return jpa.existsByUserIdAndEventIdAndStatusNot(userId.value(), eventId.value(), TicketStatus.CANCELLED);
    }

    @Override
    public Map<EventId, TicketSales> sumSales(Set<EventId> eventIds) {
        return jpa.sumSales(eventIds.stream().map(EventId::value).toList(), SOLD).stream().collect(Collectors.toMap(
                row -> new EventId(row.getEventId()),
                row -> new TicketSales((int) row.getSold(), row.getPaid(), (int) row.getUnpriced(), (int) row.getUsed())));
    }

    private List<Ticket> toDomain(List<TicketEntity> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }
}
