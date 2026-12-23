package com.gresk.modules.passport.domain.port.out;

import java.time.Instant;
import java.util.UUID;

/** Lo que un fan descubrió en Explora. */
public interface EarlyDiscoveryPort {

    /** Si antes de esa fecha había descubierto a algún artista del cartel cuando aún era de los más pequeños. */
    boolean hasUndergroundDiscoveryBefore(UUID userId, UUID eventId, Instant date);
}
