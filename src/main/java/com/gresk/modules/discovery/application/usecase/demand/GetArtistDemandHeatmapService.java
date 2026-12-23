package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandHeatmapUseCase;
import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.dto.DemandHeatCell;
import com.gresk.modules.discovery.application.query.GetArtistDemandHeatmapQuery;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapQueryPort;
import com.gresk.shared.domain.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/** Heatmap geográfico de demanda de un artista: una celda por ciudad con votos activos. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDemandHeatmapService implements GetArtistDemandHeatmapUseCase {

    private static final int DEFAULT_MIN_VOTES = 1;
    private static final int DEFAULT_LIMIT = 50;
    private static final int DEFAULT_UNRESOLVED_LIMIT = 10;

    private final DemandHeatmapQueryPort demandHeatmapQueryPort;
    private final DemandVotePolicy demandVotePolicy;

    @Override
    public ArtistDemandHeatmap execute(GetArtistDemandHeatmapQuery query) {
        int windowDays = query.windowDays() != null ? query.windowDays() : demandVotePolicy.heatmapWindowDays();
        int minVotes = query.minVotesPerCell() != null ? query.minVotesPerCell() : DEFAULT_MIN_VOTES;
        int limit = query.limit() != null ? PageQuery.limit(query.limit()) : DEFAULT_LIMIT;

        Instant since = Instant.now().minus(windowDays, ChronoUnit.DAYS);
        List<CityDemandTally> tallies =
                demandHeatmapQueryPort.aggregateByCity(query.artistId(), since, minVotes, limit);

        long maxActive = tallies.stream().mapToLong(CityDemandTally::activeCount).max().orElse(0L);
        long totalActive = tallies.stream().mapToLong(CityDemandTally::activeCount).sum();

        List<DemandHeatCell> cells = tallies.stream().map(tally -> toCell(tally, maxActive)).toList();

        long unresolvedCityCount = demandHeatmapQueryPort.countUnresolved(query.artistId());
        List<String> topUnresolvedSlugs =
                demandHeatmapQueryPort.topUnresolvedSlugs(query.artistId(), DEFAULT_UNRESOLVED_LIMIT);

        return new ArtistDemandHeatmap(query.artistId().toString(), totalActive, windowDays, cells,
                unresolvedCityCount, topUnresolvedSlugs);
    }

    private DemandHeatCell toCell(CityDemandTally tally, long maxActive) {
        double intensity = maxActive > 0 ? (double) tally.activeCount() / (double) maxActive : 0.0;

        Optional<Integer> nextThreshold = demandVotePolicy.cityThresholds().stream()
                .filter(threshold -> threshold > tally.activeCount())
                .min(Integer::compareTo);

        Integer votesToNextThreshold = nextThreshold.map(t -> (int) (t - tally.activeCount())).orElse(null);

        return new DemandHeatCell(
                tally.citySlug().value(), tally.displayName(), tally.countryCode(), tally.latitude(),
                tally.longitude(), tally.activeCount(), tally.recentCount(), intensity,
                nextThreshold.orElse(null), votesToNextThreshold);
    }
}
