package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.shared.domain.id.ArtistId;

import java.time.Instant;
import java.util.List;

/** Los votos activos de un artista, sumados por ciudad. */
public interface DemandHeatmapPort {

    /** De la ciudad con más votos a la que menos. {@code recentSince} solo afecta al recuento de votos recientes. */
    List<CityDemandTally> countByCity(ArtistId artistId, Instant recentSince, int minVotes, int limit);

    /** Votos de ciudades que no están en el catálogo y no se pueden situar en el mapa. */
    long countUncatalogued(ArtistId artistId);

    /** De esas ciudades, las más votadas. */
    List<String> findTopUncatalogued(ArtistId artistId, int limit);
}
