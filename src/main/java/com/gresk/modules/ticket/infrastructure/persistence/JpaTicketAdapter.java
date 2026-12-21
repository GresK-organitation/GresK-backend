package com.gresk.modules.ticket.infrastructure.persistence;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.ticket.domain.exception.DuplicateTicketException;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketId;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import com.gresk.modules.ticket.domain.port.out.TicketRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaTicketAdapter implements TicketRepository {

    private static final String ONE_TICKET_PER_USER_AND_EVENT = "uq_tickets_user_event";

    private final SpringDataTicketRepository repo;
    private final TicketMapper mapper;

    @Override
    @Transactional
    public Ticket save(Ticket ticket) {
        try {
            // Con flush, la restricción de la base de datos salta aquí y no al cerrar la transacción.
            return mapper.toDomain(repo.saveAndFlush(mapper.toEntity(ticket)));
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
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Ticket> findByIdForUpdate(TicketId id) {
        return repo.findByIdWithLock(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<TicketId> findPendingPaymentBefore(Instant limit) {
        return repo.findIdsByStatusBefore(TicketStatus.PENDING_PAYMENT, limit.atZone(ZoneOffset.UTC)).stream()
                .map(TicketId::new)
                .toList();
    }

    @Override
    public List<Ticket> findByUserId(UserId userId) {
        return toDomain(repo.findByUserIdAndStatusNot(userId.value(), TicketStatus.PENDING_PAYMENT));
    }

    @Override
    public List<Ticket> findAllByUserId(UUID userId) {
        return toDomain(repo.findByUserId(userId));
    }

    @Override
    public boolean existsByUserIdAndEventId(UUID userId, UUID eventId) {
        return repo.existsByUserIdAndEventIdAndStatusNot(userId, eventId, TicketStatus.CANCELLED);
    }

    @Override
    public List<Ticket> findByEventId(EventId eventId) {
        return toDomain(repo.findByEventIdAndStatusNot(eventId.value(), TicketStatus.PENDING_PAYMENT));
    }

    private List<Ticket> toDomain(List<JpaTicketEntity> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }
}
