package com.gresk.modules.discovery.application.usecase;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.discovery.domain.port.out.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.port.out.DiscoveryFilters;
import com.gresk.modules.discovery.domain.port.out.SearchArtistsPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchDiscoveryArtistsUseCase {

    private final SearchArtistsPort searchArtistsPort;

    public PageResult<DiscoveryArtistSummary> execute(DiscoveryFilters filters) {
        PageQuery query = PageQuery.of(filters.page(), filters.size());
        return new PageResult<>(searchArtistsPort.search(filters), query, searchArtistsPort.count(filters));
    }
}
