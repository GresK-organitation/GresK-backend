package com.gresk.modules.discovery.domain.model.nearby;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Fila de lectura cruda devuelta por la consulta geoespacial (evento + artista + distancia).
 * No es un DTO de dominio final — {@code EventGeoQueryPort} la usa como resultado intermedio
 * antes de resolver la canción vinculada y construir {@code NearbyArtistResult}.
 */
public record NearbyEventGeoRow(
        String eventId,
        String eventTitle,
        String venueName,
        Instant eventDate,
        BigDecimal price,
        String artistId,
        String artistName,
        String imageAssetId,
        String sizeTier,
        int distanceMeters
) {
}
