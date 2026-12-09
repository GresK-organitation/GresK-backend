package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.model.proximity.SearchRadius;
import com.gresk.modules.discovery.domain.port.out.EventGeoQueryPort;
import com.gresk.modules.discovery.domain.port.out.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.port.out.ProximityDiscoveryFilters;
import com.gresk.modules.discovery.infrastructure.persistence.EventGeoQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.NearbyEventRow;
import com.gresk.modules.discovery.infrastructure.persistence.support.EnumSetSqlFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventGeoQueryAdapter implements EventGeoQueryPort {

    private final EventGeoQueryRepository repository;

    @Override
    public List<NearbyEventGeoRow> findLiveEventsNear(ProximityDiscoveryFilters filters) {
        double boundingBoxDegrees = SearchRadius.boundingBoxDegrees(filters.radius());

        List<NearbyEventRow> rows = repository.findNearby(
                filters.userLocation().latitude(), filters.userLocation().longitude(),
                filters.radius().meters(), boundingBoxDegrees,
                filters.dateFrom(), filters.dateTo(),
                EnumSetSqlFilter.toCsv(filters.genres()),
                filters.maxPriceEur().orElse(null));

        return rows.stream().map(this::toRow).toList();
    }

    private NearbyEventGeoRow toRow(NearbyEventRow row) {
        return new NearbyEventGeoRow(
                row.getEventId(), row.getEventTitle(), row.getVenueName(), row.getEventDate(), row.getPrice(),
                row.getArtistId(), row.getArtistName(), row.getImageAssetId(), row.getSizeTier(),
                (int) Math.round(row.getDistanceMeters()));
    }
}
