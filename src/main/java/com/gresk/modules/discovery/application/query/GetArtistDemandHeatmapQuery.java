package com.gresk.modules.discovery.application.query;

import com.gresk.shared.domain.id.ArtistId;

/**
 * @param windowDays días que cuentan como recientes; {@code null} para los de la configuración
 * @param minVotes   votos mínimos de una ciudad para salir en el mapa
 */
public record GetArtistDemandHeatmapQuery(ArtistId artistId, Integer windowDays, int minVotes, int limit) {}
