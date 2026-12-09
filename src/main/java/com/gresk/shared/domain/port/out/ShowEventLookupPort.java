package com.gresk.shared.domain.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Puente de solo lectura entre producción (show) y ficha pública (event) para los módulos que
 * vinculan elementos a una producción. Devuelve datos mínimos y siempre acotados a la promotora.
 */
public interface ShowEventLookupPort {

    /** Producción de la promotora; vacío si no existe o es de otra. */
    Optional<ShowRef> findShow(UUID showId, UUID promoterId);

    /** Producción de la promotora cuya ficha pública es este evento (si la hay). */
    Optional<ShowRef> findShowByEvent(UUID eventId, UUID promoterId);

    /** ¿Existe el evento y es de la promotora? */
    boolean eventBelongsTo(UUID eventId, UUID promoterId);

    record ShowRef(UUID showId, String name, UUID linkedEventId) {
    }
}
