package com.gresk.modules.discovery.application.port.in.nearby;

import com.gresk.modules.discovery.application.dto.NearbyArtistsResult;
import com.gresk.modules.discovery.domain.model.nearby.NearbyFilters;

/** El radar: artistas que tocan cerca, con una canción suya. Si no hay nada, amplía el radio. */
public interface SearchNearbyArtistsUseCase {

    NearbyArtistsResult execute(NearbyFilters filters);
}
