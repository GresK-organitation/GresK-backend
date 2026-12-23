package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;

import java.util.List;

public interface GetArtistTourHistoryUseCase {
    List<TourPerformanceRecord> execute(String artistId);
}
