package com.gresk.modules.review.infrastructure.persistence.mapper;

import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewComment;
import com.gresk.modules.review.domain.model.ReviewContent;
import com.gresk.modules.review.domain.model.ReviewCustomAttributes;
import com.gresk.modules.review.infrastructure.persistence.entity.ReviewEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.ImageUrl;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;

@Component
public class ReviewEntityMapper {

    public Review toDomain(ReviewEntity entity) {
        ReviewContent content = new ReviewContent(
                DetailedRating.of(entity.getArtistRating(), entity.getSoundRating(), entity.getAmbienceRating(),
                        entity.getVenueRating(), entity.getSetlistRating()),
                new ReviewComment(entity.getComment()), ImageUrl.reconstitute(entity.getPhotoUrl()),
                ReviewCustomAttributes.reconstitute(entity.getCustomAttributes()));
        return Review.reconstitute(new ReviewId(entity.getId()), UserId.of(entity.getUserId()), new EventId(entity.getEventId()),
                new TicketId(entity.getTicketId()), entity.getAttendanceVerification(), content, entity.getPointsAwarded(),
                entity.getStatus(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public ReviewEntity toEntity(Review review) {
        ReviewContent content = review.getContent();
        DetailedRating rating = content.rating();
        return ReviewEntity.builder()
                .id(review.getId().value())
                .userId(review.getUserId().value())
                .eventId(review.getEventId().value())
                .ticketId(review.getTicketId().value())
                .attendanceVerification(review.getAttendanceVerification())
                .artistRating(rating.artist().value())
                .soundRating(rating.sound().value())
                .ambienceRating(rating.ambience().value())
                .venueRating(rating.venue().value())
                .setlistRating(rating.setlist().value())
                .overallRating(rating.overall().value())
                .comment(content.comment().value())
                .photoUrl(content.photoUrl() != null ? content.photoUrl().value() : null)
                .customAttributes(new LinkedHashMap<>(content.customAttributes().asMap()))
                .pointsAwarded(review.getPointsAwarded())
                .status(review.getStatus())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
