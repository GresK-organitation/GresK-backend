package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;

import java.util.List;

public interface SearchArtistsPort {
    List<DiscoveryArtistSummary> search(DiscoveryFilters filters);
    long count(DiscoveryFilters filters);
}
