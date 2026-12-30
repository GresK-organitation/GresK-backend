package com.gresk.modules.discovery.application.port.in.demand;

import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;

/** El mapa de demanda de un artista: una celda por ciudad con votos activos. */
public interface GetArtistDemandHeatmapUseCase {

    ArtistDemandHeatmap execute(GetArtistDemandHeatmapQuery query);
}
