package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapQueryPort;
import com.gresk.modules.discovery.infrastructure.persistence.repository.CityDemandRow;
import com.gresk.modules.discovery.infrastructure.persistence.repository.DemandHeatmapQueryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemandHeatmapPersistenceAdapter implements DemandHeatmapQueryPort {

    private final DemandHeatmapQueryRepository queryRepository;

    @Override
    public List<CityDemandTally> aggregateByCity(ArtistId artistId, Instant since, int minVotes, int limit) {
        return queryRepository.aggregateByCity(artistId.value(), since, minVotes, limit).stream()
                .map(this::toTally)
                .toList();
    }

    @Override
    public long countUnresolved(ArtistId artistId) {
        return queryRepository.countUnresolved(artistId.value());
    }

    @Override
    public List<String> topUnresolvedSlugs(ArtistId artistId, int limit) {
        return queryRepository.topUnresolvedSlugs(artistId.value(), limit);
    }

    private CityDemandTally toTally(CityDemandRow row) {
        return new CityDemandTally(
                new CitySlug(row.getCitySlug()),
                row.getDisplayName(),
                row.getCountryCode(),
                row.getLatitude(),
                row.getLongitude(),
                row.getActiveCount() != null ? row.getActiveCount() : 0,
                row.getRecentCount() != null ? row.getRecentCount() : 0
        );
    }
}
