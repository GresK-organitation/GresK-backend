package com.gresk.modules.discovery.domain.model.nearby;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

/**
 * Qué se busca en el radar. A propósito no filtra por tamaño del artista: solo recomienda por cercanía.
 *
 * @param genres      vacío para no filtrar
 * @param maxPriceEur {@code null} para no filtrar
 */
public record NearbyFilters(Coordinates location, SearchRadius radius, Set<MusicGenre> genres, BigDecimal maxPriceEur,
                            Instant from, Instant to) {

    public NearbyFilters {
        genres = Set.copyOf(genres);
    }

    public NearbyFilters widened() {
        return new NearbyFilters(location, radius.widened(), genres, maxPriceEur, from, to);
    }
}
