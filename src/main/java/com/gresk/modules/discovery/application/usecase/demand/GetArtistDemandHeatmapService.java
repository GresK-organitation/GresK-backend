package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandHeatmapUseCase;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapPort;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDemandHeatmapService implements GetArtistDemandHeatmapUseCase {

    private static final int MAX_UNCATALOGUED = 10;

    private final DemandSignalRepository signals;
    private final DemandHeatmapPort heatmap;
    private final DemandVotePolicy policy;

    @Override
    public ArtistDemandHeatmap execute(GetArtistDemandHeatmapQuery query) {
        ArtistId artistId = query.artistId();
        int windowDays = query.windowDays() != null ? query.windowDays() : policy.heatmapWindowDays();
        List<CityDemandTally> cities = heatmap.countByCity(artistId, Instant.now().minus(windowDays, ChronoUnit.DAYS),
                query.minVotes(), PageQuery.limit(query.limit()));
        long most = cities.stream().mapToLong(CityDemandTally::activeCount).max().orElse(0);
        List<ArtistDemandHeatmap.Cell> cells = cities.stream().map(city -> new ArtistDemandHeatmap.Cell(city,
                (double) city.activeCount() / most, policy.nextThreshold(city.activeCount()).orElse(null))).toList();
        return new ArtistDemandHeatmap(artistId, signals.countActive(artistId), windowDays, cells, heatmap.countUncatalogued(artistId),
                heatmap.findTopUncatalogued(artistId, MAX_UNCATALOGUED));
    }
}
