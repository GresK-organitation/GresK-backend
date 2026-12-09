package com.gresk.modules.event.infrastructure.persistence;

import com.gresk.modules.artist.infrastructure.persistence.ArtistEntity;
import com.gresk.modules.event.domain.port.out.EventFilter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@UtilityClass
public class EventSpecifications {

    public static Specification<EventEntity> fromFilter(EventFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // género (enum MusicGenre) -- isMember evita duplicar filas al paginar
            // (un join normal contra el @ElementCollection rompería el conteo/paginación
            // si el evento tiene más de un género).
            filter.genre().ifPresent(g ->
                    predicates.add(cb.isMember(g, root.get("genres"))));

            // ciudad (case-insensitive LIKE, sobre el snapshot congelado del recinto)
            filter.city().ifPresent(c ->
                    predicates.add(cb.like(cb.lower(root.get("venueCitySnapshot")),
                            "%" + c.toLowerCase() + "%")));

            // estado
            filter.status().ifPresent(s ->
                    predicates.add(cb.equal(root.get("status"), s)));

            // rango de fechas (Instant)
            filter.dateFrom().ifPresent(d ->
                    predicates.add(cb.greaterThanOrEqualTo(root.get("eventDate"), d)));

            filter.dateTo().ifPresent(d ->
                    predicates.add(cb.lessThan(root.get("eventDate"), d)));

            // rango de precio (sobre el precio original)
            filter.minPrice().ifPresent(min ->
                    predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), min)));

            filter.maxPrice().ifPresent(max ->
                    predicates.add(cb.lessThanOrEqualTo(root.get("amount"), max)));

            // artista (case-insensitive LIKE sobre el nombre de cualquier artista del cartel)
            filter.artistName().ifPresent(a ->
                    predicates.add(anyArtistNameLike(root, query, cb, likePattern(a))));

            // texto libre del buscador: título, artista del cartel, sala o ciudad
            filter.text().ifPresent(t -> {
                String pattern = likePattern(t);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("venueNameSnapshot")), pattern),
                        cb.like(cb.lower(root.get("venueCitySnapshot")), pattern),
                        anyArtistNameLike(root, query, cb, pattern)));
            });

            // artista (FK exacta, usado por Discovery para el próximo evento de un artista)
            filter.artistId().ifPresent(id ->
                    predicates.add(cb.isMember(id, root.get("artistIds"))));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static String likePattern(String raw) {
        return "%" + raw.toLowerCase() + "%";
    }

    // EXISTS en vez de join para no duplicar filas al paginar (mismo motivo que isMember con géneros).
    private static Predicate anyArtistNameLike(Root<EventEntity> root, CriteriaQuery<?> query,
                                               CriteriaBuilder cb, String pattern) {
        Subquery<Integer> sq = query.subquery(Integer.class);
        Root<EventEntity> event = sq.correlate(root);
        Join<EventEntity, UUID> artistId = event.join("artistIds");
        Root<ArtistEntity> artist = sq.from(ArtistEntity.class);
        sq.select(cb.literal(1)).where(
                cb.equal(artist.get("id"), artistId),
                cb.like(cb.lower(artist.get("name")), pattern));
        return cb.exists(sq);
    }
}
