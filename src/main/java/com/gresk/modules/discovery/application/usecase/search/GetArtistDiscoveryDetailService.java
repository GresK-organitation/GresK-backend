package com.gresk.modules.discovery.application.usecase.search;

import com.gresk.modules.discovery.application.port.in.search.GetArtistDiscoveryDetailUseCase;
import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.modules.discovery.domain.exception.ArtistDiscoveryProfileNotFoundException;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogInfo;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.EventCatalogPort;
import com.gresk.modules.discovery.domain.port.out.PastEventInfo;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDiscoveryDetailService implements GetArtistDiscoveryDetailUseCase {

    private final ArtistCatalogPort artistCatalogPort;
    private final ArtistDiscoveryProfileRepository profileRepository;
    private final EventCatalogPort eventCatalogPort;
    private final ReviewApi reviews;

    private static final int PAST_EVENTS_LIMIT = 20;

    @Override
    public ArtistDiscoveryDetail execute(ArtistId artistId) {
        ArtistCatalogInfo catalogInfo = artistCatalogPort.findById(artistId)
                .orElseThrow(() -> new ArtistDiscoveryProfileNotFoundException(
                        "Artist not found in catalog: " + artistId));

        ArtistDiscoveryProfile profile = profileRepository.findByArtistId(artistId)
                .orElseGet(() -> emptyProfile(artistId));

        List<PastEventInfo> past = eventCatalogPort.findPastEvents(artistId, PAST_EVENTS_LIMIT);
        var ratings = reviews.getEventRatings(past.stream().map(event -> UUID.fromString(event.eventId())).toList());
        List<ArtistDiscoveryDetail.PastEventWithRating> pastEvents = past.stream()
                .map(e -> new ArtistDiscoveryDetail.PastEventWithRating(e, Optional.ofNullable(ratings.get(UUID.fromString(e.eventId())))))
                .toList();

        return new ArtistDiscoveryDetail(
                catalogInfo.artistId(),
                catalogInfo.name(),
                catalogInfo.origin(),
                catalogInfo.genres(),
                catalogInfo.imageAssetId(),
                catalogInfo.bio(),
                catalogInfo.avgRating(),
                catalogInfo.spotifyUrl(),
                catalogInfo.bandcampUrl(),
                profile.getSizeTier(),
                profile.getSpotifyPopularity(),
                profile.getGreskScore(),
                profile.getGreskReviewCount(),
                profile.getGreskDemandCount(),
                profile.getGreskVerifiedAttendees(),
                profile.getKnownByCount(),
                eventCatalogPort.findNextUpcomingEvent(artistId),
                reviews.getArtistRatings(artistId.value()),
                pastEvents
        );
    }

    /** El artista aún no tiene perfil calculado (job semanal todavía no ha corrido). */
    private ArtistDiscoveryProfile emptyProfile(ArtistId artistId) {
        return ArtistDiscoveryProfile.reconstitute(
                com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfileId.generate(),
                artistId, SizeTier.NO_SPOTIFY, null, null, null, null, null,
                0, 0, 0, 0, BigDecimal.ZERO, false, null, null,
                java.time.Instant.now(), java.time.Instant.now()
        );
    }
}
