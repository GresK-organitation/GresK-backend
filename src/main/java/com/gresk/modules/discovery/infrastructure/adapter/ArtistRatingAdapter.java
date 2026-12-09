package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.port.out.ArtistRatingBreakdown;
import com.gresk.modules.discovery.domain.port.out.ArtistRatingPort;
import com.gresk.modules.discovery.domain.port.out.EventRatingSummary;
import com.gresk.modules.discovery.infrastructure.persistence.ArtistRatingBreakdownQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.ArtistRatingBreakdownRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component("discoveryArtistRatingAdapter")
@RequiredArgsConstructor
public class ArtistRatingAdapter implements ArtistRatingPort {

    private final ArtistRatingBreakdownQueryRepository queryRepository;

    @Override
    public ArtistRatingBreakdown findBreakdown(ArtistId artistId) {
        ArtistRatingBreakdownRow row = queryRepository.findBreakdown(artistId.value());
        if (row == null || row.getReviewCount() == null || row.getReviewCount() == 0) {
            return ArtistRatingBreakdown.empty();
        }
        return new ArtistRatingBreakdown(
                row.getReviewCount().intValue(),
                orZero(row.getAvgArtist()), orZero(row.getAvgSound()), orZero(row.getAvgAmbience()),
                orZero(row.getAvgVenue()), orZero(row.getAvgSetlist()), orZero(row.getAvgOverall()));
    }

    @Override
    public Map<String, EventRatingSummary> findEventRatings(Collection<String> eventIds) {
        Map<String, EventRatingSummary> result = new HashMap<>();
        if (eventIds.isEmpty()) {
            return result;
        }
        var ids = eventIds.stream().map(UUID::fromString).toList();
        queryRepository.findEventRatings(ids).forEach(row -> result.put(
                row.getEventId(),
                new EventRatingSummary(orZero(row.getAvgOverall()),
                        row.getReviewCount() != null ? row.getReviewCount().intValue() : 0)));
        return result;
    }

    private static double orZero(Double v) {
        return v != null ? v : 0.0;
    }
}
