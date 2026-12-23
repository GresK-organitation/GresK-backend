package com.gresk.modules.artist.domain.port.out.metrics;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import com.gresk.shared.domain.id.ArtistId;

import java.util.List;

/**
 * Puerto de solo lectura hacia event/ticket/contract para construir el
 * histórico de rendimiento de giras de un artista. No persiste datos propios
 * — mismo patrón que EventCatalogPort en el módulo discovery.
 */
public interface TourHistoryPort {
    List<TourPerformanceRecord> findPastPerformances(ArtistId artistId);
}
