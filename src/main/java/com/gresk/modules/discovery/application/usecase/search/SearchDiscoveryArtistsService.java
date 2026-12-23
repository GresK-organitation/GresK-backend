package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.discovery.application.port.in.search.SearchDiscoveryArtistsUseCase;
import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.modules.discovery.domain.port.out.SearchArtistsPort;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchDiscoveryArtistsService implements SearchDiscoveryArtistsUseCase {

    private final SearchArtistsPort searchArtistsPort;

    @Override
    public PageResult<DiscoveryArtistSummary> execute(DiscoveryFilters filters) {
        return new PageResult<>(searchArtistsPort.search(filters), filters.page(), searchArtistsPort.count(filters));
    }
}
