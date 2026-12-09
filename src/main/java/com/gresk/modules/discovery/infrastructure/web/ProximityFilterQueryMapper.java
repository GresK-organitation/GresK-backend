package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.domain.model.proximity.SearchRadius;
import com.gresk.modules.discovery.domain.port.out.ProximityDiscoveryFilters;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.Coordinates;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Traduce los query params del radar de proximidad a {@link ProximityDiscoveryFilters}. */
@Component
public class ProximityFilterQueryMapper {

    public ProximityDiscoveryFilters toFilters(double lat, double lng, int radiusMeters,
                                                Set<String> genres, BigDecimal maxPriceEur, String dateRange) {
        return new ProximityDiscoveryFilters(
                Coordinates.of(lat, lng),
                SearchRadius.ofMeters(radiusMeters),
                toGenres(genres),
                Optional.ofNullable(maxPriceEur),
                Instant.now(),
                toDateTo(dateRange)
        );
    }

    private Set<MusicGenre> toGenres(Set<String> values) {
        if (values == null) return Set.of();
        return values.stream().map(MusicGenre::valueOf).collect(Collectors.toSet());
    }

    /** "TODAY" | "THIS_WEEKEND" | "THIS_WEEK" (por defecto) — mismo espíritu que LiveFilter. */
    private Instant toDateTo(String dateRange) {
        Instant now = Instant.now();
        if ("TODAY".equalsIgnoreCase(dateRange)) return now.plus(1, ChronoUnit.DAYS);
        if ("THIS_WEEKEND".equalsIgnoreCase(dateRange)) return now.plus(4, ChronoUnit.DAYS);
        return now.plus(7, ChronoUnit.DAYS);
    }
}
