package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.review.api.event.ReviewSubmittedEvent;
import com.gresk.modules.review.application.command.SubmitReviewCommand;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.SubmitReviewUseCase;
import com.gresk.modules.review.domain.exception.ReviewAlreadyExistsException;
import com.gresk.modules.review.domain.exception.ReviewableTicketNotFoundException;
import com.gresk.modules.review.domain.model.AttendanceVerification;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SubmitReviewService implements SubmitReviewUseCase {

    private final ReviewRepository reviews;
    private final TicketApi tickets;
    private final UserApi users;
    private final EventRatingApi eventRatings;
    private final ArtistRatings artistRatings;
    private final ReviewDetailsAssembler details;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public ReviewDetails execute(SubmitReviewCommand command) {
        TicketView ticket = tickets.findSold(command.ticketId())
                .filter(found -> found.userId().equals(command.userId()) && found.eventId().equals(command.eventId()))
                .orElseThrow(ReviewableTicketNotFoundException::new);
        TicketId ticketId = new TicketId(ticket.id());
        if (reviews.existsByTicketId(ticketId)) throw new ReviewAlreadyExistsException();

        // Una entrada sin escanear deja opinar, pero no cuenta en las medias: frena las campañas contra un evento.
        AttendanceVerification verification = ticket.used() ? AttendanceVerification.TICKET_VERIFIED : AttendanceVerification.UNVERIFIED;
        EventId eventId = new EventId(ticket.eventId());
        Review review = reviews.save(Review.create(UserId.of(ticket.userId()), eventId, ticketId, verification, command.sheet().toContent()));

        users.addPoints(ticket.userId(), review.getPointsAwarded());
        if (review.isVerified()) {
            eventRatings.addRating(ticket.eventId(), ReviewScores.of(review));
            artistRatings.recalculateFor(eventId);
        }
        eventPublisher.publishEvent(new ReviewSubmittedEvent(ticket.userId()));
        return details.of(review, command.userId());
    }
}
