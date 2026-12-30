package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;

import java.util.List;

/** Conciertos a la venta cerca de un punto. */
public interface NearbyEventPort {

    /** Una fila por artista del cartel, de más cerca a más lejos y 100 como mucho, sin los que se han ocultado de Explora. */
    List<NearbyEvent> findNearby(NearbyFilters filters);
}
