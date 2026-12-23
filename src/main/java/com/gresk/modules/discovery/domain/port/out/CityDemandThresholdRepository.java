package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.util.List;

public interface CityDemandThresholdRepository {
    boolean exists(ArtistId artistId, CitySlug citySlug, int threshold);
    CityDemandThreshold save(CityDemandThreshold threshold);
    List<CityDemandThreshold> findByArtist(ArtistId artistId);
}
