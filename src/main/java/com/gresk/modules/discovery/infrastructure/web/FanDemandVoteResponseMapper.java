package com.gresk.modules.discovery.infrastructure.web;

import com.gresk.modules.discovery.application.dto.ArtistDemandHeatmap;
import com.gresk.modules.discovery.application.dto.ArtistDemandSummary;
import com.gresk.modules.discovery.application.dto.DemandHeatCell;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;
import org.springframework.stereotype.Component;

@Component
public class FanDemandVoteResponseMapper {

    public RaiseDemandResponse toResponse(RaiseDemandSignalResult result) {
        return new RaiseDemandResponse(result.active(), result.totalActiveCount(), result.myCityActiveCount(),
                result.cityDisplayName());
    }

    public DemandHeatmapResponse toResponse(ArtistDemandHeatmap heatmap) {
        return new DemandHeatmapResponse(
                heatmap.artistId(), heatmap.totalActive(), heatmap.windowDays(),
                heatmap.cells().stream().map(this::toCellResponse).toList(),
                heatmap.unresolvedCityCount(), heatmap.topUnresolvedSlugs());
    }

    public DemandSummaryResponse toResponse(ArtistDemandSummary summary) {
        return new DemandSummaryResponse(summary.artistId(), summary.totalActive());
    }

    public MyDemandResponse toMyDemandResponse(ArtistDemandSummary summary) {
        return new MyDemandResponse(summary.demandedByMe(), summary.myCitySlug(), summary.myCityActiveCount(),
                summary.myCityRank());
    }

    private DemandHeatmapResponse.CellResponse toCellResponse(DemandHeatCell cell) {
        return new DemandHeatmapResponse.CellResponse(
                cell.citySlug(), cell.displayName(), cell.countryCode(), cell.latitude(), cell.longitude(),
                cell.activeCount(), cell.recentCount(), cell.intensity(), cell.nextThreshold(),
                cell.votesToNextThreshold());
    }
}
