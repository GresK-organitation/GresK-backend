package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.CityDemandThreshold;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;

import java.util.List;

public interface CityDemandThresholdRepository {
    boolean exists(ArtistId artistId, CitySlug citySlug, int threshold);
    CityDemandThreshold save(CityDemandThreshold threshold);
    List<CityDemandThreshold> findByArtist(ArtistId artistId);
}
