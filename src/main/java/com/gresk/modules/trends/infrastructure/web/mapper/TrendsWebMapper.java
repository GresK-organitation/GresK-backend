package com.gresk.modules.trends.infrastructure.web.mapper;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.GenreTrend;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.model.VisitedVenue;
import com.gresk.modules.trends.infrastructure.web.dto.ChronicleResponse;
import com.gresk.modules.trends.infrastructure.web.dto.FeedSourceResponse;
import com.gresk.modules.trends.infrastructure.web.dto.HighestSellThroughResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostDiscussedEventResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostReviewedArtistResponse;
import com.gresk.modules.trends.infrastructure.web.dto.MostVisitedVenueResponse;
import com.gresk.modules.trends.infrastructure.web.dto.TopRatedArtistResponse;
import com.gresk.modules.trends.infrastructure.web.dto.TrendingGenreResponse;
import org.springframework.stereotype.Component;

@Component
public class TrendsWebMapper {

    public ChronicleResponse toResponse(Chronicle chronicle) {
        return new ChronicleResponse(chronicle.getId().value(), chronicle.getTitle(), chronicle.getExcerpt().value(), chronicle.getLink(),
                chronicle.getSource().sourceName(), chronicle.getSource().sourceUrl(), chronicle.getOriginalPublishedAt(),
                chronicle.getIngestedAt());
    }

    public FeedSourceResponse toResponse(FeedSource source) {
        return new FeedSourceResponse(source.getId().value(), source.getName(), source.getFeedUrl(), source.getSourceUrl(),
                source.getStatus().name(), source.getRequestedAt(), source.getReviewedAt(), source.getLastFetchedAt());
    }

    public TopRatedArtistResponse toResponse(RatedArtist artist) {
        return new TopRatedArtistResponse(artist.artistId(), artist.artistName(), artist.avgRating(), artist.reviewCount());
    }

    public MostReviewedArtistResponse toResponse(ReviewedArtist artist) {
        return new MostReviewedArtistResponse(artist.artistId(), artist.artistName(), artist.reviewCount());
    }

    public MostVisitedVenueResponse toResponse(VisitedVenue venue) {
        return new MostVisitedVenueResponse(venue.venueName(), venue.attendeeCount(), venue.eventCount());
    }

    public MostDiscussedEventResponse toResponse(DiscussedEvent event) {
        return new MostDiscussedEventResponse(event.eventId(), event.eventTitle(), event.reviewCount());
    }

    public HighestSellThroughResponse toResponse(SoldEvent event) {
        return new HighestSellThroughResponse(event.eventId(), event.eventTitle(), event.sellThroughPercent());
    }

    public TrendingGenreResponse toResponse(GenreTrend trend) {
        return new TrendingGenreResponse(trend.genre(), trend.currentCount(), trend.previousCount(), trend.growthPercent());
    }
}
