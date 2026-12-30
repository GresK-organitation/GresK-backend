package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.discovery.application.port.in.search.SearchDiscoveryArtistsUseCase;
import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.modules.discovery.domain.port.out.ArtistSearchPort;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchDiscoveryArtistsService implements SearchDiscoveryArtistsUseCase {

    private final ArtistSearchPort artists;

    @Override
    public PageResult<DiscoveryArtistSummary> execute(DiscoveryFilters filters) {
        return artists.search(filters);
    }
}
