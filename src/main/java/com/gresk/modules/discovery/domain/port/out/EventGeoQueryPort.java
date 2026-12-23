package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.nearby.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.model.nearby.ProximityDiscoveryFilters;

import java.util.List;

/** Consulta geoespacial de eventos en vivo, propiedad de `discovery` (lee `event` en solo lectura). */
public interface EventGeoQueryPort {
    List<NearbyEventGeoRow> findLiveEventsNear(ProximityDiscoveryFilters filters);
}
