package com.gresk.modules.discovery.infrastructure.web.mapper;

import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.dto.ArtistDemandSummary;
import com.gresk.modules.discovery.application.dto.MyDemand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.infrastructure.web.dto.DemandHeatmapResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.DemandSummaryResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.MyDemandResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.RaiseDemandResponse;
import org.springframework.stereotype.Component;

@Component
public class DemandWebMapper {

    public RaiseDemandResponse toResponse(RaiseDemandSignalResult result) {
        return new RaiseDemandResponse(true, result.totalActive(), result.activeInCity(), result.cityName());
    }

    public DemandHeatmapResponse toResponse(ArtistDemandHeatmap heatmap) {
        return new DemandHeatmapResponse(heatmap.artistId().value(), heatmap.totalActive(), heatmap.windowDays(),
                heatmap.cells().stream().map(DemandWebMapper::toResponse).toList(), heatmap.uncataloguedVotes(), heatmap.topUncatalogued());
    }

    public DemandSummaryResponse toResponse(ArtistDemandSummary summary) {
        return new DemandSummaryResponse(summary.artistId().value(), summary.totalActive());
    }

    public MyDemandResponse toResponse(MyDemand demand) {
        return new MyDemandResponse(demand.demandedByMe(), demand.citySlug(), demand.cityVotes(), demand.cityRank());
    }

    private static DemandHeatmapResponse.CellResponse toResponse(ArtistDemandHeatmap.Cell cell) {
        CityDemandTally city = cell.city();
        Integer missing = cell.nextThreshold() == null ? null : (int) (cell.nextThreshold() - city.activeCount());
        return new DemandHeatmapResponse.CellResponse(city.citySlug(), city.displayName(), city.countryCode(), city.latitude(),
                city.longitude(), city.activeCount(), city.recentCount(), cell.intensity(), cell.nextThreshold(), missing);
    }
}
