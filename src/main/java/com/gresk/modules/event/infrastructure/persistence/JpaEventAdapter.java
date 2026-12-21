package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.modules.event.domain.model.CalendarEvent;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaEventAdapter implements EventRepository {

    private final EventJpaRepository repo;
    private final EventMapper mapper;
    private final CalendarEventMapper calendarMapper;

    @Override
    @Transactional
    public Event save(Event event) {
        return mapper.toDomain(repo.save(mapper.toEntity(event)));
    }

    @Override
    public Optional<Event> findById(EventId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Event> findByIdForUpdate(EventId id) {
        return repo.findByIdWithLock(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public boolean tryReserveSeats(EventId id, int seats) {
        return repo.reserveSeats(id.value(), seats) == 1;
    }

    @Override
    @Transactional
    public void releaseSeats(EventId id, int seats) {
        repo.releaseSeats(id.value(), seats);
    }

    @Override
    public List<Event> findWithExpiredDiscount() {
        return repo.findWithExpiredDiscount().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsById(EventId id) {
        return repo.existsById(id.value());
    }


    @Override
    public long count(EventFilter filter) {
        return repo.count(EventSpecifications.fromFilter(filter));
    }

    @Override
    public List<Event> findAll(EventFilter filter, PageRequest pageRequest) {
        return repo.findAll(EventSpecifications.fromFilter(filter), pageRequest)
                .getContent()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findLastMinute() {
        return repo.findLastMinuteEvents()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findEligibleForFlashDeal() {
        return repo.findEligibleForFlashDeal()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<CalendarEvent> findCalendarEventsByPromoter(PromoterId promoterId, Instant from, Instant to) {
        return repo.findByPromoterAndDateRange(promoterId.value(), from, to)
                .stream()
                .map(calendarMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByIdAndPromoter(UUID eventId, UUID promoterId) {
        return repo.existsByIdAndPromoterId(eventId, promoterId);
    }
}
