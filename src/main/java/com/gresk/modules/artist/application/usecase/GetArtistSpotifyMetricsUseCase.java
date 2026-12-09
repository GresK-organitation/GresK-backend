package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.application.port.in.GetArtistSpotifyMetricsPort;
import com.gresk.modules.artist.domain.exception.ArtistMetricsNotFoundException;
import com.gresk.modules.artist.domain.exception.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.ArtistMetricsSnapshot;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistMetricsSnapshotRepositoryPort;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistSpotifyMetricsUseCase implements GetArtistSpotifyMetricsPort {

    private final ArtistRepositoryPort                artistRepository;
    private final ArtistMetricsSnapshotRepositoryPort  snapshotRepository;

    @Override
    public ArtistMetricsSnapshot execute(String artistId, String promoterId) {
        ArtistId id = ArtistId.of(artistId);

        // Verifica pertenencia al promotor autenticado, mismo criterio que GetArtistByIdUseCase.
        artistRepository.findByIdAndPromoterId(id, PromoterId.of(promoterId))
                .orElseThrow(() -> new ArtistNotFoundException(artistId));

        return snapshotRepository.findLatestByArtistId(id)
                .orElseThrow(() -> new ArtistMetricsNotFoundException(artistId));
    }
}
