package com.gresk.modules.discovery.infrastructure.web.mapper;

import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.application.dto.ArtistDiscoveryDetail;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.NextConcert;
import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.infrastructure.web.dto.ArtistDiscoveryDetailResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.DiscoveryArtistSummaryResponse;
import com.gresk.modules.discovery.infrastructure.web.dto.UserDiscoveryResponse;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.api.ArtistRatingsView;
import com.gresk.modules.review.api.EventRatingView;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class DiscoveryWebMapper {

    public DiscoveryArtistSummaryResponse toResponse(DiscoveryArtistSummary artist) {
        NextConcert next = artist.nextConcert();
        return new DiscoveryArtistSummaryResponse(artist.artistId().value(), artist.name(), artist.origin(), artist.genres(),
                artist.imageAssetId(), artist.sizeTier(), artist.spotifyPopularity(), artist.greskScore(), artist.avgRating(),
                artist.reviews(), artist.demand(), next != null, next == null ? null : next.date(), next == null ? null : next.city(),
                artist.city(), artist.styleTags(), artist.soundsLike(), artist.spotifyUrl(), artist.spotifyImageUrl());
    }

    public ArtistDiscoveryDetailResponse toResponse(ArtistDiscoveryDetail detail) {
        ArtistProfileView artist = detail.artist();
        ArtistDiscoveryProfile profile = detail.profile();
        return new ArtistDiscoveryDetailResponse(artist.id(), artist.name(), artist.origin(), List.copyOf(artist.genres()),
                artist.imageAssetId() == null ? "" : artist.imageAssetId(), artist.bio(), artist.avgRating(), artist.spotifyUrl(), null,
                profile.sizeTier(), profile.spotifyPopularity(), profile.greskScore(), profile.community().reviews(), profile.demand(),
                profile.community().verifiedAttendees(), profile.community().knownBy(), toUpcoming(detail.nextEvent()),
                toResponse(detail.ratings()), detail.pastConcerts().stream().map(DiscoveryWebMapper::toResponse).toList());
    }

    public UserDiscoveryResponse toResponse(UserDiscoveryView view) {
        UserArtistDiscovery discovery = view.discovery();
        return new UserDiscoveryResponse(discovery.getArtistId().value(), view.artistName(), discovery.getSizeTierAtDiscovery(),
                view.sizeTierNow(), discovery.getSizeTierAtDiscovery().depthLevel(), discovery.getDiscoveredAt(),
                discovery.getSources().stream().sorted(Comparator.comparing(Enum::name)).toList(), view.earlyStamp());
    }

    private static ArtistDiscoveryDetailResponse.UpcomingEventResponse toUpcoming(EventView event) {
        return event == null ? null : new ArtistDiscoveryDetailResponse.UpcomingEventResponse(event.id(), event.title(), event.date(),
                event.city(), event.venueName());
    }

    private static ArtistDiscoveryDetailResponse.RatingBreakdownResponse toResponse(ArtistRatingsView ratings) {
        return new ArtistDiscoveryDetailResponse.RatingBreakdownResponse(ratings.reviewCount(), ratings.avgArtist(), ratings.avgSound(),
                ratings.avgAmbience(), ratings.avgVenue(), ratings.avgSetlist(), ratings.avgOverall());
    }

    private static ArtistDiscoveryDetailResponse.PastEventResponse toResponse(ArtistDiscoveryDetail.PastConcert concert) {
        EventView event = concert.event();
        EventRatingView rating = concert.rating();
        return new ArtistDiscoveryDetailResponse.PastEventResponse(event.id(), event.title(), event.date(), event.city(),
                event.venueName(), rating == null ? null : rating.avgOverall(), rating == null ? 0 : rating.reviewCount());
    }
}
