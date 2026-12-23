package com.gresk.modules.discovery.infrastructure.web.mapper;

import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.port.out.UpcomingEventInfo;
import com.gresk.modules.discovery.infrastructure.web.dto.ArtistDiscoveryDetailResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.DiscoveryArtistSummaryResponse;
import org.springframework.stereotype.Component;

@Component
public class DiscoveryWebMapper {

    public DiscoveryArtistSummaryResponse toResponse(DiscoveryArtistSummary summary) {
        return new DiscoveryArtistSummaryResponse(
                summary.artistId(), summary.name(), summary.origin(), summary.genres(), summary.imageAssetId(),
                summary.sizeTier().name(), summary.spotifyPopularity(), summary.greskScore(), summary.avgRating(),
                summary.greskReviewCount(), summary.greskDemandCount(), summary.hasUpcomingEvents(),
                summary.nextEventDate(), summary.nextEventCity(),
                summary.city(), summary.styleTags(), summary.soundsLike(),
                summary.spotifyUrl(), summary.spotifyImageUrl()
        );
    }

    public ArtistDiscoveryDetailResponse toResponse(ArtistDiscoveryDetail detail) {
        ArtistDiscoveryDetailResponse.UpcomingEventResponse nextEvent = detail.nextEvent()
                .map(this::toEventResponse)
                .orElse(null);

        return new ArtistDiscoveryDetailResponse(
                detail.artistId(), detail.name(), detail.origin(), detail.genres(), detail.imageAssetId(),
                detail.bio(), detail.avgRating(), detail.spotifyUrl(), detail.bandcampUrl(),
                detail.sizeTier().name(), detail.spotifyPopularity(), detail.greskScore(),
                detail.greskReviewCount(), detail.greskDemandCount(), detail.greskVerifiedAttendees(),
                detail.knownByCount(), nextEvent,
                toBreakdownResponse(detail), detail.pastEvents().stream().map(this::toPastResponse).toList()
        );
    }

    private ArtistDiscoveryDetailResponse.UpcomingEventResponse toEventResponse(UpcomingEventInfo info) {
        return new ArtistDiscoveryDetailResponse.UpcomingEventResponse(
                info.eventId(), info.title(), info.eventDate().toString(), info.city(), info.venue());
    }

    private ArtistDiscoveryDetailResponse.RatingBreakdownResponse toBreakdownResponse(ArtistDiscoveryDetail detail) {
        var b = detail.ratingBreakdown();
        return new ArtistDiscoveryDetailResponse.RatingBreakdownResponse(
                b.reviewCount(), b.avgArtist(), b.avgSound(), b.avgAmbience(),
                b.avgVenue(), b.avgSetlist(), b.avgOverall());
    }

    private ArtistDiscoveryDetailResponse.PastEventResponse toPastResponse(
            ArtistDiscoveryDetail.PastEventWithRating p) {
        var e = p.event();
        return new ArtistDiscoveryDetailResponse.PastEventResponse(
                e.eventId(), e.title(), e.eventDate().toString(), e.city(), e.venue(),
                p.rating().map(r -> r.avgOverall()).orElse(null),
                p.rating().map(r -> r.reviewCount()).orElse(0));
    }
}
