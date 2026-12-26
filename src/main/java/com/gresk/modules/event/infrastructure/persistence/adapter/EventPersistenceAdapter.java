package com.gresk.modules.event.infrastructure.persistence.adapter;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.event.infrastructure.persistence.entity.EventEntity;
import com.gresk.modules.event.infrastructure.persistence.mapper.EventEntityMapper;
import com.gresk.modules.event.infrastructure.persistence.repository.EventJpaRepository;
import com.gresk.modules.event.infrastructure.persistence.repository.EventSpecifications;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventPersistenceAdapter implements EventRepository {

    /** El id desempata: sin él, dos eventos a la misma hora podrían repetirse o faltar entre páginas. */
    private static final Sort BY_DATE = Sort.by("eventDate", "id");

    private final EventJpaRepository jpa;
    private final EventEntityMapper mapper;

    @Override
    @Transactional
    public Event save(Event event) {
        EventEntity changed = mapper.toEntity(event);
        EventEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Event> findById(EventId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<Event> findAllById(Collection<EventId> ids) {
        return toDomain(jpa.findAllById(ids.stream().map(EventId::value).toList()));
    }

    @Override
    @Transactional
    public Optional<Event> findByIdForUpdate(EventId id) {
        return jpa.findByIdWithLock(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public boolean tryReserveSeats(EventId id, int seats) {
        return jpa.reserveSeats(id.value(), seats) == 1;
    }

    @Override
    @Transactional
    public void releaseSeats(EventId id, int seats) {
        jpa.releaseSeats(id.value(), seats);
    }

    @Override
    public boolean existsById(EventId id) {
        return jpa.existsById(id.value());
    }

    @Override
    public boolean existsByIdAndPromoter(EventId id, PromoterId promoterId) {
        return jpa.existsByIdAndPromoterId(id.value(), promoterId.value());
    }

    @Override
    public PageResult<Event> search(EventFilter filter, PageQuery page) {
        return Pages.toResult(jpa.findAll(EventSpecifications.matching(filter), Pages.toPageable(page, BY_DATE)), page, mapper::toDomain);
    }

    @Override
    public List<Event> findLatest(EventFilter filter, int limit) {
        return toDomain(jpa.findAll(EventSpecifications.matching(filter),
                Pages.toPageable(PageQuery.first(limit), BY_DATE.descending())).getContent());
    }

    @Override
    public PageResult<Event> findOnSaleBetween(Instant from, Instant to, PageQuery page) {
        return Pages.toResult(jpa.findOnSaleBetween(from, to, Pages.toPageable(page, BY_DATE)), page, mapper::toDomain);
    }

    @Override
    public List<Event> findUpcoming(String city, Set<MusicGenre> genres, Instant now, int limit) {
        return toDomain(jpa.findUpcoming(city, genres, now, Pages.toPageable(PageQuery.first(limit), BY_DATE)));
    }

    @Override
    public Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to) {
        return jpa.findArtistsPlaying(artistIds, city, from, to);
    }

    @Override
    public List<Event> findByPromoter(PromoterId promoterId, Instant from, Instant to) {
        return toDomain(jpa.findByPromoter(promoterId.value(), from, to));
    }

    @Override
    public List<Event> findAnnounced(Instant from, Instant to) {
        return toDomain(jpa.findAnnounced(from, to));
    }

    @Override
    public List<EventId> findWithDiscountDue(Instant now) {
        return jpa.findIdsWithDiscountDue(now).stream().map(EventId::new).toList();
    }

    @Override
    public List<EventId> findWithDiscountExpired(Instant now) {
        return jpa.findIdsWithDiscountExpired(now).stream().map(EventId::new).toList();
    }

    @Override
    public List<EventId> findStartedBefore(Instant limit) {
        return jpa.findIdsStartedBefore(limit).stream().map(EventId::new).toList();
    }

    private List<Event> toDomain(List<EventEntity> entities) {
        return entities.stream().map(mapper::toDomain).toList();
    }
}
