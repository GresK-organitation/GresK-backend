package com.gresk.modules.event.infrastructure.persistence.repository;

import com.gresk.modules.event.domain.port.out.EventFilter;
import com.gresk.modules.event.infrastructure.persistence.entity.EventEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Traduce un {@link EventFilter} a condiciones de consulta. */
public final class EventSpecifications {

    private EventSpecifications() {}

    public static Specification<EventEntity> matching(EventFilter filter) {
        return (event, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (filter.statuses() != null)  conditions.add(event.get("status").in(filter.statuses()));
            if (filter.genre() != null)     conditions.add(cb.isMember(filter.genre(), event.get("genres")));
            if (filter.city() != null)      conditions.add(contains(cb, event, "venueCitySnapshot", filter.city()));
            if (filter.dateFrom() != null)  conditions.add(cb.greaterThanOrEqualTo(event.get("eventDate"), filter.dateFrom()));
            if (filter.dateTo() != null)    conditions.add(cb.lessThan(event.get("eventDate"), filter.dateTo()));
            if (filter.minPrice() != null)  conditions.add(cb.greaterThanOrEqualTo(event.get("amount"), filter.minPrice()));
            if (filter.maxPrice() != null)  conditions.add(cb.lessThanOrEqualTo(event.get("amount"), filter.maxPrice()));
            if (filter.artistIds() != null) conditions.add(playsAny(filter.artistIds(), event, query, cb));
            if (filter.text() != null) {
                conditions.add(cb.or(
                        contains(cb, event, "title", filter.text()),
                        contains(cb, event, "venueNameSnapshot", filter.text()),
                        contains(cb, event, "venueCitySnapshot", filter.text()),
                        playsAny(filter.textArtistIds(), event, query, cb)));
            }
            return cb.and(conditions.toArray(Predicate[]::new));
        };
    }

    private static Predicate contains(CriteriaBuilder cb, Root<EventEntity> event, String field, String text) {
        return cb.like(cb.lower(event.get(field)), "%" + text.toLowerCase(Locale.ROOT) + "%");
    }

    /** Con EXISTS y no con un join, que repetiría filas y descuadraría las páginas. */
    private static Predicate playsAny(Collection<UUID> artistIds, Root<EventEntity> event, CriteriaQuery<?> query, CriteriaBuilder cb) {
        if (artistIds.isEmpty()) return cb.disjunction();
        Subquery<Integer> lineup = query.subquery(Integer.class);
        Join<EventEntity, UUID> artistId = lineup.correlate(event).join("artistIds");
        return cb.exists(lineup.select(cb.literal(1)).where(artistId.in(artistIds)));
    }
}
