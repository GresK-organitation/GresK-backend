package com.gresk.modules.artist.application.port.in.metrics;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;

import java.util.List;
import java.util.UUID;

/** Cómo fueron los conciertos que la promotora ha hecho con un artista propio, los más recientes primero. */
public interface GetArtistTourHistoryUseCase {

    List<TourPerformanceRecord> execute(UUID artistId, UUID promoterId);
}
