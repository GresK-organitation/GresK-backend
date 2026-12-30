package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

/** Eventos en memoria; los filtros que se prueban contra PostgreSQL solo se anotan en {@link #lastFilter}. */
class InMemoryEvents implements EventRepository {

    private final Map<EventId, Event> byId = new LinkedHashMap<>();
    EventFilter lastFilter;
    boolean failOnSave;

    Event only() {
        assertThat(byId).hasSize(1);
        return byId.values().iterator().next();
    }

    int count() {
        return byId.size();
    }

    @Override
    public Event save(Event event) {
        if (failOnSave) throw new IllegalStateException("Sin base de datos");
        byId.put(event.getId(), event);
        return event;
    }

    @Override
    public Optional<Event> findById(EventId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Event> findAllById(Collection<EventId> ids) {
        return where(event -> ids.contains(event.getId()));
    }

    @Override
    public Optional<Event> findByIdForUpdate(EventId id) {
        return findById(id);
    }

    @Override
    public boolean tryReserveSeats(EventId id, int seats) {
        return byId.get(id).getCapacity().available() >= seats;
    }

    @Override
    public void releaseSeats(EventId id, int seats) {}

    @Override
    public boolean existsById(EventId id) {
        return byId.containsKey(id);
    }

    @Override
    public boolean existsByIdAndPromoter(EventId id, PromoterId promoterId) {
        return findById(id).filter(event -> event.getPromoterId().equals(promoterId)).isPresent();
    }

    @Override
    public PageResult<Event> search(EventFilter filter, PageQuery page) {
        return page(findLatest(filter, Integer.MAX_VALUE), page);
    }

    @Override
    public List<Event> findLatest(EventFilter filter, int limit) {
        lastFilter = filter;
        return where(event -> (filter.statuses() == null || filter.statuses().contains(event.getStatus()))
                && (filter.artistIds() == null || event.getArtistIds().stream().anyMatch(filter.artistIds()::contains)))
                .stream().limit(limit).toList();
    }

    @Override
    public PageResult<Event> findOnSaleBetween(Instant from, Instant to, PageQuery page) {
        return page(where(event -> event.getStatus() == EventStatus.PUBLISHED && isBetween(event, from, to)), page);
    }

    @Override
    public List<Event> findUpcoming(String city, Set<MusicGenre> genres, Instant now, int limit) {
        return where(event -> event.getGenres().stream().anyMatch(genres::contains)).stream().limit(limit).toList();
    }

    @Override
    public Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to) {
        return Set.copyOf(artistIds);
    }

    @Override
    public List<Event> findByPromoter(PromoterId promoterId, Instant from, Instant to) {
        return where(event -> event.getPromoterId().equals(promoterId) && isBetween(event, from, to));
    }

    @Override
    public List<Event> findAnnounced(Instant from, Instant to) {
        return where(event -> (event.getStatus() == EventStatus.PUBLISHED || event.getStatus() == EventStatus.SOLD_OUT) && isBetween(event, from, to));
    }

    @Override
    public List<EventId> findWithDiscountDue(Instant now) {
        return where(event -> event.getFlashDeal() != null && !event.getFlashDeal().applied()).stream().map(Event::getId).toList();
    }

    @Override
    public List<EventId> findWithDiscountExpired(Instant now) {
        return where(event -> event.getFlashDeal() != null && event.getFlashDeal().applied()).stream().map(Event::getId).toList();
    }

    @Override
    public List<EventId> findStartedBefore(Instant limit) {
        return where(event -> (event.getStatus() == EventStatus.PUBLISHED || event.getStatus() == EventStatus.SOLD_OUT)
                && !event.getEventDate().isAfter(limit)).stream().map(Event::getId).toList();
    }

    private static boolean isBetween(Event event, Instant from, Instant to) {
        return event.getEventDate() != null && !event.getEventDate().isBefore(from) && event.getEventDate().isBefore(to);
    }

    private static PageResult<Event> page(List<Event> found, PageQuery page) {
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }

    private List<Event> where(Predicate<Event> condition) {
        return byId.values().stream().filter(condition).toList();
    }
}
