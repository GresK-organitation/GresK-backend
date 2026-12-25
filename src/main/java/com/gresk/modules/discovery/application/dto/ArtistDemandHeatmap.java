package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.shared.domain.id.ArtistId;

import java.util.List;

/**
 * El mapa de demanda de un artista.
 *
 * @param windowDays          días que cuentan como recientes
 * @param uncataloguedVotes   votos de ciudades que no están en el catálogo y no se pueden situar en el mapa
 * @param topUncatalogued     de esas ciudades, las más votadas
 */
public record ArtistDemandHeatmap(ArtistId artistId, long totalActive, int windowDays, List<Cell> cells, long uncataloguedVotes,
                                  List<String> topUncatalogued) {

    /**
     * @param intensity     de 0 a 1 respecto a la ciudad más votada
     * @param nextThreshold el siguiente hito; {@code null} si ya los ha alcanzado todos
     */
    public record Cell(CityDemandTally city, double intensity, Integer nextThreshold) {}
}
