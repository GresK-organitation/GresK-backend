package com.gresk.modules.discovery.domain.port.out;

import java.util.List;

/** Consulta geoespacial de eventos en vivo, propiedad de `discovery` (lee `event` en solo lectura). */
public interface EventGeoQueryPort {
    List<NearbyEventGeoRow> findLiveEventsNear(ProximityDiscoveryFilters filters);
}
