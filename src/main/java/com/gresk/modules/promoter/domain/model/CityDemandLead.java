package com.gresk.modules.promoter.domain.model;

import java.util.UUID;

/**
 * Un artista pedido por los fans de una ciudad.
 *
 * @param activeCount           votos activos
 * @param verifiedAttendeeCount de esos fans, cuántos ya han ido a verlo con entrada: vale más que un voto suelto
 */
public record CityDemandLead(UUID artistId, String artistName, String imageUrl, String citySlug, String cityDisplayName,
                             long activeCount, long verifiedAttendeeCount) {

    /** De 0 a 1. */
    public double verifiedAttendeeShare() {
        return activeCount == 0 ? 0 : (double) verifiedAttendeeCount / activeCount;
    }
}
