package com.gresk.modules.review.application.usecase;

import com.gresk.modules.review.api.ArtistRatingsView;
import com.gresk.modules.review.api.EventRatingView;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.modules.review.domain.model.ReviewRatings;
import com.gresk.modules.review.domain.port.out.ReviewRatingsQueryPort;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewApiService implements ReviewApi {

    private final ReviewRepository reviews;
    private final ReviewRatingsQueryPort ratings;

    @Override
    public boolean exists(UUID reviewId) {
        return reviews.existsById(new ReviewId(reviewId));
    }

    @Override
    public ArtistRatingsView getArtistRatings(UUID artistId) {
        ReviewRatings average = ratings.ofArtist(ArtistId.of(artistId));
        return new ArtistRatingsView(average.reviewCount(), average.artist(), average.sound(), average.ambience(), average.venue(),
                average.setlist(), average.overall());
    }

    @Override
    public Map<UUID, EventRatingView> getEventRatings(Collection<UUID> eventIds) {
        if (eventIds.isEmpty()) return Map.of();
        return ratings.ofEvents(eventIds.stream().map(EventId::new).toList()).entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().value(),
                entry -> new EventRatingView(entry.getValue().overall(), entry.getValue().reviewCount())));
    }
}
