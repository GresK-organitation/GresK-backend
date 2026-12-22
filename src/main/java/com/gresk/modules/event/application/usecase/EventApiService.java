package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.event.api.UpcomingEventView;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventApiService implements EventApi, EventCatalogApi {

    private static final Set<EventStatus> ANNOUNCED = Set.of(EventStatus.PUBLISHED, EventStatus.SOLD_OUT, EventStatus.FINISHED);

    private final EventRepository events;

    @Override
    public Optional<EventView> find(UUID eventId) {
        return events.findById(new EventId(eventId)).map(EventViews::toView);
    }

    @Override
    public EventView get(UUID eventId) {
        return find(eventId).orElseThrow(() -> new EventNotFoundException(eventId));
    }

    @Override
    public EventView getOwned(UUID eventId, UUID promoterId) {
        return find(eventId).filter(event -> event.promoterId().equals(promoterId))
                .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    @Override
    public Map<UUID, EventView> findAll(Collection<UUID> eventIds) {
        return events.findAllById(eventIds.stream().distinct().map(EventId::new).toList()).stream()
                .map(EventViews::toView).collect(Collectors.toMap(EventView::id, Function.identity()));
    }

    @Override
    public boolean exists(UUID eventId) {
        return events.existsById(new EventId(eventId));
    }

    @Override
    public List<EventView> findByPromoter(UUID promoterId, Instant from, Instant to) {
        return toViews(events.findByPromoter(PromoterId.of(promoterId), from, to));
    }

    @Override
    public List<UpcomingEventView> findUpcoming(String city, Set<MusicGenre> genres, int limit) {
        if (genres.isEmpty()) return List.of();
        return events.findUpcoming(city, genres, Instant.now(), limit).stream().map(EventViews::toUpcoming).toList();
    }

    @Override
    public Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to) {
        return artistIds.isEmpty() ? Set.of() : events.findArtistsPlaying(artistIds, city, from, to);
    }

    @Override
    public Optional<EventView> findNextOfArtist(UUID artistId) {
        EventFilter filter = EventFilter.byArtist(artistId, Set.of(EventStatus.PUBLISHED), Instant.now(), null);
        return events.search(filter, PageQuery.first(1)).content().stream().findFirst().map(EventViews::toView);
    }

    @Override
    public List<EventView> findPastOfArtist(UUID artistId, int limit) {
        return toViews(events.findLatest(EventFilter.byArtist(artistId, ANNOUNCED, null, Instant.now()), limit));
    }

    @Override
    public List<EventView> findFinishedOfArtist(UUID artistId, int limit) {
        return toViews(events.findLatest(EventFilter.byArtist(artistId, Set.of(EventStatus.FINISHED), null, null), limit));
    }

    @Override
    public boolean hasEvents(UUID artistId) {
        return events.exists(EventFilter.byArtist(artistId, null, null, null));
    }

    private static List<EventView> toViews(List<Event> events) {
        return events.stream().map(EventViews::toView).toList();
    }
}
