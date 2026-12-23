package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistTractionUseCase;
import com.gresk.modules.artist.domain.exception.metrics.ArtistTractionNotFoundException;
import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistTractionService implements GetArtistTractionUseCase {

    private final ArtistTractionSnapshotRepository snapshotRepository;

    @Override
    public ArtistTractionSnapshot execute(String artistId) {
        return snapshotRepository.findLatestByArtistId(ArtistId.of(artistId))
                .orElseThrow(() -> new ArtistTractionNotFoundException(artistId));
    }
}
