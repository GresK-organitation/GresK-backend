package com.gresk.modules.discovery.domain.model.search;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;

import java.util.Set;

/**
 * Qué artistas se buscan. Un texto {@code null} o un conjunto vacío no filtran.
 *
 * @param name    parte del nombre o de una etiqueta de estilo
 * @param city    parte de la ciudad del artista
 * @param country país según MusicBrainz
 * @param myCity  la ciudad que usan {@link LiveFilter#IN_MY_CITY} y {@code onlyWithDemandInMyCity}
 */
public record DiscoveryFilters(String name, Set<SizeTier> sizeTiers, String city, String country, Set<MusicGenre> genres,
                               Set<MusicGenre> excludeGenres, LiveFilter liveFilter, String myCity, boolean onlyWithReviews,
                               boolean onlyWithDemandInMyCity, boolean onlyNewOnPlatform, boolean onlyWithMusicBrainz,
                               DiscoverySortOption sort, PageQuery page) {

    public DiscoveryFilters {
        name = trimToNull(name);
        city = trimToNull(city);
        country = trimToNull(country);
        myCity = trimToNull(myCity);
        sizeTiers = Set.copyOf(sizeTiers);
        genres = Set.copyOf(genres);
        excludeGenres = Set.copyOf(excludeGenres);
    }

    private static String trimToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
