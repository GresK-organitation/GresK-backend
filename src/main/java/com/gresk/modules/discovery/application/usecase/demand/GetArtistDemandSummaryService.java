package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.dto.ArtistDemandSummary;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandSummaryUseCase;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDemandSummaryService implements GetArtistDemandSummaryUseCase {

    private final DemandSignalRepository signals;

    @Override
    public ArtistDemandSummary execute(ArtistId artistId) {
        return new ArtistDemandSummary(artistId, signals.countActive(artistId));
    }
}
