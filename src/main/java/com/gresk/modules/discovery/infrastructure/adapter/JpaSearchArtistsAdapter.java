package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.model.SizeTier;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.discovery.domain.port.out.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.port.out.DiscoveryFilters;
import com.gresk.modules.discovery.domain.port.out.SearchArtistsPort;
import com.gresk.modules.discovery.infrastructure.persistence.DiscoveryArtistQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.DiscoveryArtistRow;
import com.gresk.modules.discovery.infrastructure.persistence.support.EnumSetSqlFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaSearchArtistsAdapter implements SearchArtistsPort {

    private final DiscoveryArtistQueryRepository queryRepository;

    @Override
    public List<DiscoveryArtistSummary> search(DiscoveryFilters filters) {
        int limit = filters.size();
        long offset = (long) filters.page() * filters.size();

        List<DiscoveryArtistRow> rows = queryRepository.search(
                filters.name().orElse(null), sizeTiersCsv(filters), city(filters), country(filters), genresCsv(filters.genres()),
                genresCsv(filters.excludeGenres()), filters.onlyWithReviews(), filters.onlyWithDemandInMyCity(),
                demandCity(filters), filters.onlyNewOnPlatform(), filters.onlyWithMusicBrainz(),
                liveFilter(filters), liveCity(filters), filters.sort().name(), limit, offset);

        return rows.stream().map(this::toSummary).toList();
    }

    @Override
    public long count(DiscoveryFilters filters) {
        return queryRepository.count(
                filters.name().orElse(null), sizeTiersCsv(filters), city(filters), country(filters), genresCsv(filters.genres()),
                genresCsv(filters.excludeGenres()), filters.onlyWithReviews(), filters.onlyWithDemandInMyCity(),
                demandCity(filters), filters.onlyNewOnPlatform(), filters.onlyWithMusicBrainz(),
                liveFilter(filters), liveCity(filters));
    }

    private DiscoveryArtistSummary toSummary(DiscoveryArtistRow row) {
        List<String> genres = row.getGenres() == null || row.getGenres().isBlank()
                ? List.of() : Arrays.asList(row.getGenres().split(","));
        return new DiscoveryArtistSummary(
                row.getArtistId(), row.getName(), row.getOrigin(), genres, row.getImageAssetId(),
                SizeTier.fromDbValue(row.getSizeTier()), row.getSpotifyPopularity(), row.getGreskScore(),
                row.getAvgRating() != null ? row.getAvgRating() : 0.0,
                row.getGreskReviewCount() != null ? row.getGreskReviewCount() : 0,
                row.getGreskDemandCount() != null ? row.getGreskDemandCount() : 0,
                Boolean.TRUE.equals(row.getHasUpcomingEvents()), row.getNextEventDate(), row.getNextEventCity(),
                row.getCity(), csv(row.getStyleTags()), csv(row.getSoundsLike()),
                row.getSpotifyUrl(), row.getSpotifyImageUrl()
        );
    }

    private static List<String> csv(String value) {
        return value == null || value.isBlank() ? List.of() : Arrays.asList(value.split(","));
    }

    private String sizeTiersCsv(DiscoveryFilters filters) {
        return EnumSetSqlFilter.toCsv(filters.sizeTiers());
    }

    private String genresCsv(Set<com.gresk.shared.domain.MusicGenre> genres) {
        return EnumSetSqlFilter.toCsv(genres);
    }

    private String city(DiscoveryFilters filters) {
        return filters.city().orElse(null);
    }

    private String country(DiscoveryFilters filters) {
        return filters.country().orElse(null);
    }

    private String demandCity(DiscoveryFilters filters) {
        return filters.userCityForDemandFilter()
                .flatMap(raw -> {
                    try {
                        return Optional.of(CitySlug.fromRaw(raw).value());
                    } catch (IllegalArgumentException e) {
                        return Optional.<String>empty();
                    }
                })
                .orElse(null);
    }

    private String liveFilter(DiscoveryFilters filters) {
        return filters.liveFilter().map(Enum::name).orElse(null);
    }

    private String liveCity(DiscoveryFilters filters) {
        return filters.userCityForLiveFilter().orElse(null);
    }
}
