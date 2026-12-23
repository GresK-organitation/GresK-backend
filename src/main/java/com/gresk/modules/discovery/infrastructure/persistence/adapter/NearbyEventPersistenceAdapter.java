package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.nearby.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.model.nearby.ProximityDiscoveryFilters;
import com.gresk.modules.discovery.domain.model.nearby.SearchRadius;
import com.gresk.modules.discovery.domain.port.out.EventGeoQueryPort;
import com.gresk.modules.discovery.infrastructure.persistence.repository.EventGeoQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.repository.NearbyEventRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NearbyEventPersistenceAdapter implements EventGeoQueryPort {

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
                row.eventId(), row.eventTitle(), row.venueName(), row.eventDate(), row.price(),
                row.artistId(), row.artistName(), row.imageAssetId(), row.sizeTier(),
                (int) Math.round(row.distanceMeters()));
    }
}
