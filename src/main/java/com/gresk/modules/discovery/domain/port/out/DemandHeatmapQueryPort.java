package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.CityDemandTally;

import java.time.Instant;
import java.util.List;

/** Agregación de señales de demanda activas por ciudad, para el heatmap geográfico de un artista. */
public interface DemandHeatmapQueryPort {
    List<CityDemandTally> aggregateByCity(ArtistId artistId, Instant since, int minVotes, int limit);
    long countUnresolved(ArtistId artistId);
    List<String> topUnresolvedSlugs(ArtistId artistId, int limit);
}
