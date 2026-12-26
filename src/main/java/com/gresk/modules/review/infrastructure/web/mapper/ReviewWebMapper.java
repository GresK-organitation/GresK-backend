package com.gresk.modules.review.infrastructure.web.mapper;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.dto.AttendedEvent;
import com.gresk.modules.review.application.dto.FollowingReview;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewContent;
import com.gresk.modules.review.infrastructure.web.dto.AttendedEventResponse;
import com.gresk.modules.review.infrastructure.web.dto.EventRatingStatsResponse;
import com.gresk.modules.review.infrastructure.web.dto.FollowingReviewResponse;
import com.gresk.modules.review.infrastructure.web.dto.ReviewResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
public class ReviewWebMapper {

    public ReviewResponse toResponse(ReviewDetails details) {
        Review review = details.review();
        ReviewContent content = review.getContent();
        DetailedRating rating = content.rating();
        return new ReviewResponse(review.getId().value(), review.getEventId().value(), review.getTicketId().value(),
                review.getAttendanceVerification().name(), rating.artist().value(), rating.sound().value(), rating.ambience().value(),
                rating.venue().value(), rating.setlist().value(), rating.overall().value(), content.comment().value(), photoOf(content),
                content.customAttributes().asMap(), review.getPointsAwarded(), review.getStatus().name(), review.getCreatedAt(),
                details.likeCount(), details.likedByViewer(), review.getUserId().value(), details.authorName());
    }

    public FollowingReviewResponse toResponse(FollowingReview following) {
        ReviewDetails details = following.details();
        EventView event = following.event();
        return new FollowingReviewResponse(toResponse(details), details.review().getUserId().value(), details.authorName(),
                event != null ? event.title() : null, event != null ? event.coverAssetId() : null);
    }

    public EventRatingStatsResponse toResponse(EventView.Ratings ratings) {
        return new EventRatingStatsResponse(ratings.count(), ratings.overall(), ratings.artist(), ratings.sound(), ratings.ambience(),
                ratings.venue(), ratings.setlist());
    }

    public AttendedEventResponse toResponse(AttendedEvent attended) {
        EventView event = attended.event();
        UUID ticketId = attended.ticket().id();
        LocalDate date = LocalDate.ofInstant(event.date(), ZoneOffset.UTC);
        double community = event.ratings().overall();
        boolean checkedIn = attended.ticket().used();
        Review review = attended.review();
        if (review == null) {
            return new AttendedEventResponse(ticketId, event.id(), event.title(), event.venueName(), event.coverAssetId(),
                    event.genresText(), date, checkedIn, null, 0, 0, 0, 0, 0, 0, null, null, 0, community, checkedIn);
        }
        ReviewContent content = review.getContent();
        DetailedRating rating = content.rating();
        return new AttendedEventResponse(ticketId, event.id(), event.title(), event.venueName(), event.coverAssetId(),
                event.genresText(), date, false, review.getId().value(), rating.overall().value(), rating.artist().value(),
                rating.sound().value(), rating.ambience().value(), rating.venue().value(), rating.setlist().value(),
                content.comment().value(), photoOf(content), review.getPointsAwarded(), community, checkedIn);
    }

    private static String photoOf(ReviewContent content) {
        return content.photoUrl() != null ? content.photoUrl().value() : null;
    }
}
