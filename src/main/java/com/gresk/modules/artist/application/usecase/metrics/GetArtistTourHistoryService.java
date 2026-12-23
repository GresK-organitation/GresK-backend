package com.gresk.modules.artist.application.usecase.metrics;

import com.gresk.modules.artist.application.port.in.metrics.GetArtistTourHistoryUseCase;
import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.modules.artist.domain.port.out.metrics.TourHistoryPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistTourHistoryService implements GetArtistTourHistoryUseCase {

    private final TourHistoryPort tourHistoryPort;

    @Override
    public List<TourPerformanceRecord> execute(String artistId) {
        return tourHistoryPort.findPastPerformances(ArtistId.of(artistId));
    }
}
