package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistTourHistoryUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.modules.artist.domain.port.out.metrics.TourHistoryPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistTourHistoryService implements GetArtistTourHistoryUseCase {

    private final OwnedArtists artists;
    private final TourHistoryPort history;

    @Override
    public List<TourPerformanceRecord> execute(UUID artistId, UUID promoterId) {
        return history.findPastPerformances(artists.require(artistId, promoterId), PromoterId.of(promoterId));
    }
}
