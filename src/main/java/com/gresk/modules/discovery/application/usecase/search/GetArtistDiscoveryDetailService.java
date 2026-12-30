package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.artist.api.ArtistCatalogApi;
import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.modules.discovery.application.port.in.search.GetArtistDiscoveryDetailUseCase;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.api.EventRatingView;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDiscoveryDetailService implements GetArtistDiscoveryDetailUseCase {

    private static final int MAX_PAST_CONCERTS = 20;

    private final ArtistCatalogApi artists;
    private final EventCatalogApi events;
    private final ReviewApi reviews;
    private final ArtistDiscoveryProfileRepository profiles;

    @Override
    public ArtistDiscoveryDetail execute(ArtistId artistId) {
        UUID id = artistId.value();
        ArtistProfileView artist = artists.find(id).orElseThrow(() -> new ArtistNotFoundException(artistId));
        ArtistDiscoveryProfile profile = profiles.findByArtistId(artistId)
                .orElseGet(() -> ArtistDiscoveryProfile.notCalculated(artistId, artist.createdAt()));
        List<EventView> past = events.findPastOfArtist(id, MAX_PAST_CONCERTS);
        Map<UUID, EventRatingView> ratings = reviews.getEventRatings(past.stream().map(EventView::id).toList());
        return new ArtistDiscoveryDetail(artist, profile, events.findNextOfArtist(id).orElse(null), reviews.getArtistRatings(id),
                past.stream().map(event -> new ArtistDiscoveryDetail.PastConcert(event, ratings.get(event.id()))).toList());
    }
}
