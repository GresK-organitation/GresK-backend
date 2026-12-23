package com.gresk.modules.discovery.domain.model.search;

import com.gresk.shared.domain.PageQuery;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DiscoveryFiltersTest {

    @Test
    void unTextoEnBlancoNoFiltra() {
        DiscoveryFilters filters = new DiscoveryFilters(" ", Set.of(), " Girona ", "", Set.of(), Set.of(), null, null, false, false, false,
                false, DiscoverySortOption.FEED, PageQuery.of(0, 20));
        assertThat(filters.name()).isNull();
        assertThat(filters.city()).isEqualTo("Girona");
        assertThat(filters.country()).isNull();
    }
}
