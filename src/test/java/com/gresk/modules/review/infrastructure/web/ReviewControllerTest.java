package com.gresk.modules.review.infrastructure.web;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.command.ReviewSheet;
import com.gresk.modules.review.application.command.SubmitReviewCommand;
import com.gresk.modules.review.application.command.UpdateReviewCommand;
import com.gresk.modules.review.application.dto.AttendedEvent;
import com.gresk.modules.review.application.dto.FollowingReview;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.AddReviewLikeUseCase;
import com.gresk.modules.review.application.port.in.GetAttendedEventsUseCase;
import com.gresk.modules.review.application.port.in.GetEventRatingStatsUseCase;
import com.gresk.modules.review.application.port.in.GetEventReviewsUseCase;
import com.gresk.modules.review.application.port.in.GetFollowingReviewsUseCase;
import com.gresk.modules.review.application.port.in.GetUserReviewsUseCase;
import com.gresk.modules.review.application.port.in.RemoveReviewLikeUseCase;
import com.gresk.modules.review.application.port.in.SubmitReviewUseCase;
import com.gresk.modules.review.application.port.in.UpdateReviewUseCase;
import com.gresk.modules.review.domain.model.AttendanceVerification;
import com.gresk.modules.review.domain.model.DetailedRating;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewComment;
import com.gresk.modules.review.domain.model.ReviewContent;
import com.gresk.modules.review.domain.model.ReviewCustomAttributes;
import com.gresk.modules.review.infrastructure.web.mapper.ReviewWebMapper;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.ImageUrl;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ReviewController.class, AttendedEventsController.class, ReviewWebMapper.class, SecurityContextService.class})
class ReviewControllerTest {

    private static final UUID USER = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final Review REVIEW = Review.create(UserId.of(USER), EventId.generate(), TicketId.generate(),
            AttendanceVerification.TICKET_VERIFIED, new ReviewContent(DetailedRating.of(5, 4, 4, 5, 4), new ReviewComment("Bien"),
                    ImageUrl.of("https://fotos.test/1.jpg"), ReviewCustomAttributes.of(Map.of("dresscode", "formal"))));
    private static final ReviewDetails DETAILS = new ReviewDetails(REVIEW, 3, true, "Ana");
    private static final UUID ID = REVIEW.getId().value();
    private static final EventView EVENT = new EventView(REVIEW.getEventId().value(), UUID.randomUUID(), "Bolo", null,
            EventView.Status.PUBLISHED, Instant.parse("2026-04-05T21:00:00Z"), Set.of(), null, null, null, 0,
            new EventView.Venue(UUID.randomUUID(), "Apolo", "Barcelona"), "portada", List.of(), new EventView.Ratings(2, 4.5, 5, 4, 4, 4, 4));
    private static final String SCORES =
            "\"artistRating\": 5, \"soundRating\": 4, \"ambienceRating\": 4, \"venueRating\": 5, \"setlistRating\": 4";

    @Autowired private MockMvc mvc;
    @MockitoBean private SubmitReviewUseCase submitReview;
    @MockitoBean private UpdateReviewUseCase updateReview;
    @MockitoBean private AddReviewLikeUseCase addLike;
    @MockitoBean private RemoveReviewLikeUseCase removeLike;
    @MockitoBean private GetUserReviewsUseCase getUserReviews;
    @MockitoBean private GetEventReviewsUseCase getEventReviews;
    @MockitoBean private GetFollowingReviewsUseCase getFollowingReviews;
    @MockitoBean private GetEventRatingStatsUseCase getEventRatingStats;
    @MockitoBean private GetAttendedEventsUseCase getAttendedEvents;

    @Test
    void valorar_devuelve201ConSuDireccion() throws Exception {
        UUID ticket = UUID.randomUUID();
        UUID event = UUID.randomUUID();
        when(submitReview.execute(new SubmitReviewCommand(USER, ticket, event, new ReviewSheet(5, 4, 4, 5, 4, null, null, null))))
                .thenReturn(DETAILS);

        mvc.perform(post("/api/v1/reviews").with(fan(USER)).contentType("application/json")
                        .content("{\"ticketId\": \"" + ticket + "\", \"eventId\": \"" + event + "\", " + SCORES + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/reviews/" + ID))
                .andExpect(jsonPath("$.overallRating").value(4))
                .andExpect(jsonPath("$.customAttributes.dresscode").value("formal"))
                .andExpect(jsonPath("$.likeCount").value(3));
    }

    @Test
    void valorar_validaLosDatosYExigeSesion() throws Exception {
        for (String body : List.of("{}", "{\"ticketId\": \"" + ID + "\", \"eventId\": \"" + ID + "\", " + SCORES.replace("5", "6") + "}")) {
            mvc.perform(post("/api/v1/reviews").with(fan(USER)).contentType("application/json").content(body)).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/v1/reviews/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void corregirYMeGusta() throws Exception {
        when(updateReview.execute(any())).thenReturn(DETAILS);
        when(addLike.like(ID, USER)).thenReturn(DETAILS);
        when(removeLike.unlike(ID, USER)).thenReturn(DETAILS);

        mvc.perform(put("/api/v1/reviews/" + ID).with(fan(USER)).contentType("application/json").content("{" + SCORES + "}"))
                .andExpect(status().isOk());
        verify(updateReview).execute(new UpdateReviewCommand(ID, USER, new ReviewSheet(5, 4, 4, 5, 4, null, null, null)));
        mvc.perform(post("/api/v1/reviews/" + ID + "/likes").with(fan(USER))).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/reviews/" + ID + "/likes").with(fan(USER))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/reviews/no-es-un-id/likes").with(fan(USER))).andExpect(status().isBadRequest());
    }

    @Test
    void lasListasVanPorPaginas() throws Exception {
        when(getUserReviews.execute(USER, PAGE)).thenReturn(new PageResult<>(List.of(DETAILS), PAGE, 1));
        when(getEventReviews.execute(EVENT.id(), USER, PAGE)).thenReturn(new PageResult<>(List.of(DETAILS), PAGE, 1));
        when(getFollowingReviews.execute(USER, PAGE)).thenReturn(new PageResult<>(
                List.of(new FollowingReview(DETAILS, EVENT), new FollowingReview(DETAILS, null)), PAGE, 2));

        mvc.perform(get("/api/v1/reviews/users/me").with(fan(USER))).andExpect(jsonPath("$.content[0].reviewId").value(ID.toString()));
        mvc.perform(get("/api/v1/reviews/events/" + EVENT.id()).with(fan(USER))).andExpect(jsonPath("$.content[0].authorName").value("Ana"));
        mvc.perform(get("/api/v1/reviews/following").with(fan(USER)))
                .andExpect(jsonPath("$.content[0].eventTitle").value("Bolo"))
                .andExpect(jsonPath("$.content[0].eventCoverImage").value("portada"))
                .andExpect(jsonPath("$.content[1].eventTitle").isEmpty())
                .andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void mediasYConciertosALosQueHeIdo() throws Exception {
        when(getEventRatingStats.execute(EVENT.id())).thenReturn(EVENT.ratings());
        TicketView ticket = new TicketView(UUID.randomUUID(), USER, EVENT.id(), true);
        when(getAttendedEvents.execute(USER, PAGE)).thenReturn(new PageResult<>(
                List.of(new AttendedEvent(ticket, EVENT, REVIEW), new AttendedEvent(ticket, EVENT, null)), PAGE, 2));

        mvc.perform(get("/api/v1/reviews/events/" + EVENT.id() + "/stats").with(fan(USER)))
                .andExpect(jsonPath("$.avgOverallRating").value(4.5)).andExpect(jsonPath("$.reviewCount").value(2));
        mvc.perform(get("/api/v1/users/me/events").with(fan(USER)))
                .andExpect(jsonPath("$.content[0].date").value("2026-04-05"))
                .andExpect(jsonPath("$.content[0].pending").value(false))
                .andExpect(jsonPath("$.content[0].venue").value("Apolo"))
                .andExpect(jsonPath("$.content[1].pending").value(true))
                .andExpect(jsonPath("$.content[1].overallRating").value(0))
                .andExpect(jsonPath("$.content[1].checkedIn").value(true));
    }
}
