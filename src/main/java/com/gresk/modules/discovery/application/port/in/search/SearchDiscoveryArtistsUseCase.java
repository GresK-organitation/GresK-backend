package com.gresk.modules.discovery.application.port.in.search;

import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.shared.domain.PageResult;

/** Busca artistas con los filtros de Explora. */
public interface SearchDiscoveryArtistsUseCase {

    PageResult<DiscoveryArtistSummary> execute(DiscoveryFilters filters);
}
