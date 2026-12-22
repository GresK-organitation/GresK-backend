package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.domain.model.TicketStatus;
import org.springframework.stereotype.Component;

@Component
public class AttendedEventResponseMapper {

    public AttendedEventResponse toResponse(Ticket ticket, EventView event, Review review) {
        boolean pending = review == null;

        String venue = event.venueName();
        String coverImageUrl = event.coverAssetId();
        String genre = event.genresText();
        String date = event.date() != null ? event.date().toString().substring(0, 10) : null;

        if (pending) {
            return new AttendedEventResponse(
                    ticket.getId().value().toString(),
                    event.id().toString(),
                    event.title(),
                    venue, coverImageUrl, genre, date,
                    true, null,
                    0, 0, 0, 0, 0, 0,
                    null, null, 0,
                    event.ratings().overall(),
                    ticket.getStatus() == TicketStatus.USED
            );
        }

        String comment  = review.getComment() != null ? review.getComment().value() : null;
        String photoUrl = review.getPhotoUrl() != null && !review.getPhotoUrl().isEmpty()
                ? review.getPhotoUrl().value() : null;

        return new AttendedEventResponse(
                ticket.getId().value().toString(),
                event.id().toString(),
                event.title(),
                venue, coverImageUrl, genre, date,
                false,
                review.getId().value().toString(),
                review.getOverallRating().value(),
                review.getDetailedRating().artistRating().value(),
                review.getDetailedRating().soundRating().value(),
                review.getDetailedRating().ambienceRating().value(),
                review.getDetailedRating().venueRating().value(),
                review.getDetailedRating().setlistRating().value(),
                comment, photoUrl,
                review.getPointsAwarded(),
                event.ratings().overall(),
                    ticket.getStatus() == TicketStatus.USED
        );
    }
}
