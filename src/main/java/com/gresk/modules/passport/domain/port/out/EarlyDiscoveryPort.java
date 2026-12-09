package com.gresk.modules.passport.domain.port.out;

import java.time.Instant;
import java.util.UUID;

/** Consulta de solo lectura al registro de descubrimientos de Explora ("El Descenso"). */
public interface EarlyDiscoveryPort {

    /**
     * {@code true} si el usuario había descubierto, antes de {@code eventDate}, a algún artista
     * del cartel del evento que entonces estaba en el nivel más profundo (Subsuelo).
     */
    boolean hasUndergroundDiscoveryBefore(UUID userId, UUID eventId, Instant eventDate);
}
