package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;

/** Los conciertos pasados de un artista. */
public interface TourHistoryPort {

    /** Los que organizó esa promotora, los más recientes primero. */
    List<TourPerformanceRecord> findPastPerformances(ArtistId artistId, PromoterId promoterId);
}
