package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.UpcomingEventView;
import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lecturas sueltas para otros módulos: consultas directas, sin pasar por el agregado. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventCatalogQueryAdapter implements EventCatalogApi {

    private final EntityManager entityManager;

    @Override
    public List<UpcomingEventView> findUpcoming(String city, Set<MusicGenre> genres, int limit) {
        if (genres.isEmpty()) return List.of();
        return entityManager.createQuery("""
                        SELECT e FROM EventEntity e
                        WHERE e.status = com.gresk.modules.event.domain.model.EventStatus.PUBLISHED
                          AND e.eventDate >= :now
                          AND (:city IS NULL OR e.venueCitySnapshot = :city)
                          AND EXISTS (SELECT 1 FROM e.genres g WHERE g IN :genres)
                        ORDER BY e.eventDate, e.id""", EventEntity.class)
                .setParameter("now", Instant.now())
                .setParameter("city", city)
                .setParameter("genres", genres)
                .setMaxResults(limit)
                .getResultStream().map(EventCatalogQueryAdapter::toView).toList();
    }

    @Override
    public Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to) {
        if (artistIds.isEmpty()) return Set.of();
        return Set.copyOf(entityManager.createQuery("""
                        SELECT DISTINCT a FROM EventEntity e JOIN e.artistIds a
                        WHERE a IN :artistIds
                          AND e.venueCitySnapshot = :city
                          AND e.eventDate BETWEEN :from AND :to
                          AND e.status = com.gresk.modules.event.domain.model.EventStatus.PUBLISHED""", UUID.class)
                .setParameter("artistIds", artistIds)
                .setParameter("city", city)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList());
    }

    private static UpcomingEventView toView(EventEntity event) {
        return new UpcomingEventView(event.getId(), event.getTitle(), event.getVenueNameSnapshot(), event.getVenueCitySnapshot(),
                event.getEventDate(), event.getCoverImageAssetId(), Set.copyOf(event.getGenres()),
                event.getDiscountedAmount() != null ? event.getDiscountedAmount() : event.getAmount());
    }
}
