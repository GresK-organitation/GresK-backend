package com.gresk.modules.discovery.application.usecase.nearby;

import com.gresk.modules.discovery.domain.model.nearby.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.model.nearby.ProximityDiscoveryFilters;
import com.gresk.modules.discovery.domain.port.out.EventGeoQueryPort;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Política de reintento del radar de proximidad: si la búsqueda inicial no devuelve
 * resultados, amplía el radio en cascada hasta {@link #MAX_WIDEN_ATTEMPTS} veces antes de
 * aceptar una lista vacía real (edge case: filtros combinados demasiado estrictos en
 * ciudades de baja densidad). Aislado de {@code SearchNearbyArtistsService} para que el
 * use case se limite a orquestar, no a decidir cuántas veces reintentar.
 */
@Component
public class WidenableNearbySearch {

    private static final int MAX_WIDEN_ATTEMPTS = 2;

    public Result search(EventGeoQueryPort eventGeoQueryPort, ProximityDiscoveryFilters filters) {
        ProximityDiscoveryFilters current = filters;
        boolean widened = false;

        List<NearbyEventGeoRow> rows = eventGeoQueryPort.findLiveEventsNear(current);
        for (int attempt = 0; rows.isEmpty() && attempt < MAX_WIDEN_ATTEMPTS; attempt++) {
            current = current.widenRadius();
            rows = eventGeoQueryPort.findLiveEventsNear(current);
            widened = true;
        }

        return new Result(rows, widened);
    }

    public record Result(List<NearbyEventGeoRow> rows, boolean widened) {
    }
}
