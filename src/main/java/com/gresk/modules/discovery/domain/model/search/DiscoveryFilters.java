package com.gresk.modules.discovery.domain.model.search;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;

import java.util.Optional;
import java.util.Set;

/**
 * Filtros de búsqueda de Discovery. Los filtros geográficos ("mi ciudad",
 * "mi país") son de coincidencia de texto — no hay lat/long ni distancia
 * real, consistente con {@code users.city} (texto libre).
 */
public record DiscoveryFilters(
        Optional<String> name,
        Set<SizeTier> sizeTiers,
        Optional<String> city,
        Optional<String> country,
        Set<MusicGenre> genres,
        Set<MusicGenre> excludeGenres,
        Optional<LiveFilter> liveFilter,
        Optional<String> userCityForLiveFilter,
        boolean onlyWithReviews,
        boolean onlyWithDemandInMyCity,
        Optional<String> userCityForDemandFilter,
        boolean onlyNewOnPlatform,
        boolean onlyWithMusicBrainz,
        DiscoverySortOption sort,
        PageQuery page
) {
    public static DiscoveryFilters defaults() {
        return new DiscoveryFilters(
                Optional.empty(), Set.of(), Optional.empty(), Optional.empty(), Set.of(), Set.of(),
                Optional.empty(), Optional.empty(), false, false, Optional.empty(),
                false, false, DiscoverySortOption.GRESK_SCORE, PageQuery.of(0, 20)
        );
    }
}
