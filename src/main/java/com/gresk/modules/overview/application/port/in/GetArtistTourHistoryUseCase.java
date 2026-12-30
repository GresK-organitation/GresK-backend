package com.gresk.modules.overview.application.port.in;

import com.gresk.modules.overview.domain.model.TourPerformance;

import java.util.List;
import java.util.UUID;

/** Cómo fueron los conciertos que la promotora ha hecho con un artista propio, los más recientes primero. */
public interface GetArtistTourHistoryUseCase {

    List<TourPerformance> execute(UUID artistId, UUID promoterId);
}
