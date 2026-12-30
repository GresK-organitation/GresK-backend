package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistSpotifyMetricsUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.metrics.ArtistMetricsNotFoundException;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistSpotifyMetricsService implements GetArtistSpotifyMetricsUseCase {

    private final OwnedArtists artists;
    private final ArtistMetricsSnapshotRepository snapshots;

    @Override
    public ArtistMetricsSnapshot execute(UUID artistId, UUID promoterId) {
        ArtistId id = artists.require(artistId, promoterId);
        return snapshots.findLatestByArtistId(id).orElseThrow(() -> new ArtistMetricsNotFoundException(id));
    }
}
