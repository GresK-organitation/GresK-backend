package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.artist.api.SpotifyArtistView;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.metrics.SpotifyTrend;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistCatalogApiService implements ArtistCatalogApi {

    private static final int MAX_ON_SPOTIFY = 200;

    private final ArtistRepository artists;
    private final ArtistMetricsSnapshotRepository snapshots;

    @Override
    public Optional<ArtistProfileView> find(UUID artistId) {
        return artists.findById(ArtistId.of(artistId)).map(ArtistCatalogApiService::toView);
    }

    @Override
    public List<UUID> findAllIds() {
        return artists.findAllIds().stream().map(ArtistId::value).toList();
    }

    @Override
    public List<SpotifyArtistView> findOnSpotify(Set<MusicGenre> genres) {
        return genres.isEmpty() ? List.of()
                : snapshots.findTrends(genres, MAX_ON_SPOTIFY).stream().map(ArtistCatalogApiService::toView).toList();
    }

    @Override
    public Optional<Integer> findLatestPopularity(UUID artistId) {
        return snapshots.findLatestByArtistId(ArtistId.of(artistId)).map(ArtistMetricsSnapshot::spotifyPopularity);
    }

    private static ArtistProfileView toView(Artist artist) {
        return new ArtistProfileView(artist.getId().value(), artist.getName().value(), artist.getOrigin().value(), artist.getGenres(),
                artist.getImageAssetId().isEmpty() ? null : artist.getImageAssetId().value(), artist.getBio().value(),
                artist.getAvgRating(), artist.getSpotifyProfile().artistId(), artist.getSocialLinks().spotifyUrl(),
                artist.getCreatedAt());
    }

    private static SpotifyArtistView toView(SpotifyTrend trend) {
        return new SpotifyArtistView(trend.artistId().value(), trend.spotifyArtistId(), trend.name(), trend.lastRelease(),
                trend.popularity(), trend.previousPopularity());
    }
}
