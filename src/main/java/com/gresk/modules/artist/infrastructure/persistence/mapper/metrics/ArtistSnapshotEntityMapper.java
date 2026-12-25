package com.gresk.modules.artist.infrastructure.persistence.mapper.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.model.metrics.CityAudience;
import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.ArtistMetricsSnapshotEntity;
import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.ArtistTractionSnapshotEntity;
import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.CityAudienceEmbeddable;
import com.gresk.shared.domain.id.ArtistId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class ArtistSnapshotEntityMapper {

    public ArtistMetricsSnapshot toDomain(ArtistMetricsSnapshotEntity entity) {
        return new ArtistMetricsSnapshot(entity.getId(), ArtistId.of(entity.getArtistId()), entity.getSnapshotDate(),
                entity.getSpotifyPopularity(), entity.getSpotifyFollowers(), entity.getLastReleaseDate(), entity.getTotalReleases(),
                entity.getCreatedAt());
    }

    public ArtistMetricsSnapshotEntity toEntity(ArtistMetricsSnapshot snapshot) {
        return ArtistMetricsSnapshotEntity.builder()
                .id(snapshot.id())
                .artistId(snapshot.artistId().value())
                .snapshotDate(snapshot.snapshotDate())
                .spotifyPopularity(snapshot.spotifyPopularity())
                .spotifyFollowers(snapshot.spotifyFollowers())
                .lastReleaseDate(snapshot.lastReleaseDate())
                .totalReleases(snapshot.totalReleases())
                .createdAt(snapshot.createdAt())
                .build();
    }

    public ArtistTractionSnapshot toDomain(ArtistTractionSnapshotEntity entity) {
        return new ArtistTractionSnapshot(entity.getId(), ArtistId.of(entity.getArtistId()), entity.getSnapshotDate(),
                entity.getBandsintownFollowers(), entity.getBandsintownUpcomingShows(), entity.getCityAudience().stream()
                .map(city -> new CityAudience(city.getCity(), city.getCountry(), city.getAudienceScore(), city.getSource())).toList(),
                entity.getCreatedAt());
    }

    public ArtistTractionSnapshotEntity toEntity(ArtistTractionSnapshot snapshot) {
        return ArtistTractionSnapshotEntity.builder()
                .id(snapshot.id())
                .artistId(snapshot.artistId().value())
                .snapshotDate(snapshot.snapshotDate())
                .bandsintownFollowers(snapshot.bandsintownFollowers())
                .bandsintownUpcomingShows(snapshot.bandsintownUpcomingShows())
                .cityAudience(snapshot.cityAudience().stream().map(ArtistSnapshotEntityMapper::toEmbeddable)
                        .collect(Collectors.toCollection(ArrayList::new)))
                .createdAt(snapshot.createdAt())
                .build();
    }

    private static CityAudienceEmbeddable toEmbeddable(CityAudience audience) {
        return CityAudienceEmbeddable.builder()
                .city(audience.city())
                .country(audience.country())
                .audienceScore(audience.audienceScore())
                .source(audience.source())
                .build();
    }
}
