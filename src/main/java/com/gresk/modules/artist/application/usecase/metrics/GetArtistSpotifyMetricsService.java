package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistSpotifyMetricsUseCase;
import com.gresk.modules.artist.domain.exception.metrics.ArtistMetricsNotFoundException;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.metrics.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistMetricsSnapshotRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistSpotifyMetricsService implements GetArtistSpotifyMetricsUseCase {

    private final ArtistRepository                artistRepository;
    private final ArtistMetricsSnapshotRepository  snapshotRepository;

    @Override
    public ArtistMetricsSnapshot execute(String artistId, String promoterId) {
        ArtistId id = ArtistId.of(artistId);

        // Verifica pertenencia al promotor autenticado, mismo criterio que GetArtistByIdService.
        artistRepository.findByIdAndPromoterId(id, PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(ArtistId.of(artistId)));

        return snapshotRepository.findLatestByArtistId(id)
                .orElseThrow(() -> new ArtistMetricsNotFoundException(artistId));
    }
}
