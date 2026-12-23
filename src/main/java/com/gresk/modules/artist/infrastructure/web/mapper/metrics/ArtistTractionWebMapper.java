package com.gresk.modules.artist.infrastructure.web.mapper.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.ArtistTractionResponse;
import com.gresk.modules.artist.infrastructure.web.dto.metrics.CityAudienceResponse;
import org.springframework.stereotype.Component;

@Component
public class ArtistTractionWebMapper {

    public ArtistTractionResponse toResponse(ArtistTractionSnapshot s) {
        var entries = s.geographicTraction().entries().stream()
                .map(c -> new CityAudienceResponse(c.city(), c.country(), c.audienceScore(), c.source().name()))
                .toList();

        return new ArtistTractionResponse(
                s.artistId().value().toString(),
                s.snapshotDate(),
                s.bandsintownFollowers(),
                s.bandsintownUpcomingShows(),
                entries,
                s.createdAt()
        );
    }
}
