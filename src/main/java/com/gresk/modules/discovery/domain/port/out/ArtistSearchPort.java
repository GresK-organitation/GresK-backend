package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.shared.domain.PageResult;

/** Búsqueda de artistas, que cruza su catálogo, cómo se presentan en Explora y su perfil de descubrimiento. */
public interface ArtistSearchPort {

    /** Sin los que se han ocultado de Explora. */
    PageResult<DiscoveryArtistSummary> search(DiscoveryFilters filters);
}
