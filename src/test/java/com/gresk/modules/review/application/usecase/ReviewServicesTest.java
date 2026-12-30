package com.gresk.modules.review.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.api.ArtistRatingsView;
import com.gresk.modules.review.api.EventRatingView;
import com.gresk.modules.review.api.event.ReviewSubmittedEvent;
import com.gresk.modules.review.application.command.ReviewSheet;
import com.gresk.modules.review.application.command.SubmitReviewCommand;
import com.gresk.modules.review.application.command.UpdateReviewCommand;
import com.gresk.modules.review.application.dto.AttendedEvent;
import com.gresk.modules.review.application.dto.FollowingReview;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.domain.exception.ReviewAlreadyExistsException;
import com.gresk.modules.review.domain.exception.ReviewAlreadyLikedException;
import com.gresk.modules.review.domain.exception.ReviewNotFoundException;
import com.gresk.modules.review.domain.exception.ReviewableTicketNotFoundException;
import com.gresk.modules.review.domain.exception.TicketNotScannedException;
import com.gresk.modules.review.domain.model.AttendanceVerification;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.modules.review.domain.model.ReviewRatings;
import com.gresk.modules.review.domain.model.ReviewStatus;
import com.gresk.modules.review.domain.port.out.ReviewRatingsQueryPort;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.modules.ticket.api.TicketApi;
import com.gresk.modules.ticket.api.TicketView;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Quién puede valorar, qué cuenta en las medias y lo que se ve en las listas. */
class ReviewServicesTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final EventView.Ratings NO_RATINGS = new EventView.Ratings(0, 0, 0, 0, 0, 0, 0);

    private final UUID user = UUID.randomUUID();
    private final UUID artist = UUID.randomUUID();
    private final InMemoryReviews reviews = new InMemoryReviews();
    private final TicketApi tickets = mock(TicketApi.class);
    private final UserApi users = mock(UserApi.class);
    private final EventApi events = mock(EventApi.class);
    private final EventRatingApi eventRatings = mock(EventRatingApi.class);
    private final ArtistApi artists = mock(ArtistApi.class);
    private final SocialApi social = mock(SocialApi.class);
    private final ReviewRatingsQueryPort ratings = mock(ReviewRatingsQueryPort.class);
    private final List<Object> published = new ArrayList<>();
    private final ReviewDetailsAssembler details = new ReviewDetailsAssembler(reviews, users);
    private final ArtistRatings artistRatings = new ArtistRatings(events, artists, ratings);
    private final SubmitReviewService submit =
            new SubmitReviewService(reviews, tickets, users, eventRatings, artistRatings, details, published::add);
    private final UpdateReviewService update = new UpdateReviewService(reviews, eventRatings, artistRatings, details);
    private final ReviewLikesService likes = new ReviewLikesService(reviews, details);

    private EventView event(String title, Instant date) {
        EventView event = new EventView(UUID.randomUUID(), UUID.randomUUID(), title, null, EventView.Status.PUBLISHED, date, Set.of(), null,
                null, new BigDecimal("10.00"), null, 0, null, "portada", List.of(artist), NO_RATINGS);
        when(events.get(event.id())).thenReturn(event);
        return event;
    }

    private TicketView ticket(UUID owner, EventView event, boolean used) {
        TicketView ticket = new TicketView(UUID.randomUUID(), owner, event.id(), used);
        when(tickets.findSold(ticket.id())).thenReturn(Optional.of(ticket));
        return ticket;
    }

    private static ReviewSheet sheet(int score) {
        return new ReviewSheet(score, score, score, score, score, "Bien", null, null);
    }

    private static EventRatingApi.Scores scores(int score) {
        return new EventRatingApi.Scores(score, score, score, score, score, score);
    }

    private ReviewDetails submit(TicketView ticket, int score) {
        return submit.execute(new SubmitReviewCommand(ticket.userId(), ticket.id(), ticket.eventId(), sheet(score)));
    }

    @Test
    @DisplayName("Con la entrada escaneada, la reseña es verificada y cuenta en el evento y en sus artistas")
    void entradaUsada_cuentaEnLasMedias() {
        TicketView ticket = ticket(user, event("Bolo", Instant.now()), true);
        Review review = submit(ticket, 4).review();

        assertThat(review.isVerified()).isTrue();
        verify(eventRatings).addRating(ticket.eventId(), scores(4));
        verify(artists).updateRating(eq(artist), any());
        verify(users).addPoints(user, 75);
        assertThat(published).containsExactly(new ReviewSubmittedEvent(user));
    }

    @Test
    @DisplayName("Con la entrada sin escanear no se puede valorar")
    void entradaSinUsar_seRechaza() {
        assertThatThrownBy(() -> submit(ticket(user, event("Bolo", Instant.now()), false), 1)).isInstanceOf(TicketNotScannedException.class);
        verifyNoInteractions(users, eventRatings, artists);
    }

    @Test
    @DisplayName("Una reseña antigua sin verificar se puede corregir, pero sigue sin contar en las medias")
    void resenaSinVerificar_noCuentaAlCorregirla() {
        Review old = reviews.save(Review.reconstitute(ReviewId.generate(), UserId.of(user), EventId.generate(), TicketId.generate(),
                AttendanceVerification.UNVERIFIED, sheet(1).toContent(), 50, ReviewStatus.PUBLISHED, Instant.now(), Instant.now()));
        update.execute(new UpdateReviewCommand(old.getId().value(), user, sheet(5)));
        verifyNoInteractions(eventRatings, artists);
    }

    @Test
    @DisplayName("No hay plazo para valorar")
    void sinPlazoParaValorar() {
        assertThat(submit(ticket(user, event("Antiguo", Instant.now().minus(Duration.ofDays(400))), true), 3)).isNotNull();
    }

    @Test
    @DisplayName("Una valoración por entrada")
    void segundaValoracion_seRechaza() {
        TicketView ticket = ticket(user, event("Bolo", Instant.now()), true);
        submit(ticket, 4);
        assertThatThrownBy(() -> submit(ticket, 5)).isInstanceOf(ReviewAlreadyExistsException.class);
        verify(users, times(1)).addPoints(any(), anyInt());
    }

    @Test
    @DisplayName("Sin una entrada propia, vendida y de ese evento no se puede valorar")
    void entradaQueNoVale_seRechaza() {
        TicketView ticket = ticket(user, event("Bolo", Instant.now()), true);
        List<SubmitReviewCommand> invalid = List.of(
                new SubmitReviewCommand(user, UUID.randomUUID(), ticket.eventId(), sheet(3)),
                new SubmitReviewCommand(UUID.randomUUID(), ticket.id(), ticket.eventId(), sheet(3)),
                new SubmitReviewCommand(user, ticket.id(), UUID.randomUUID(), sheet(3)));
        assertThat(invalid).allSatisfy(command ->
                assertThatThrownBy(() -> submit.execute(command)).isInstanceOf(ReviewableTicketNotFoundException.class));
        verifyNoInteractions(users, eventRatings);
    }

    @Test
    void corregirUnaVerificada_cambiaLaNotaQueYaContaba() {
        Review review = submit(ticket(user, event("Bolo", Instant.now()), true), 2).review();
        UUID id = review.getId().value();
        update.execute(new UpdateReviewCommand(id, user, sheet(5)));

        verify(eventRatings).changeRating(review.getEventId().value(), scores(2), scores(5));
        assertThatThrownBy(() -> update.execute(new UpdateReviewCommand(id, UUID.randomUUID(), sheet(1))))
                .isInstanceOf(ReviewNotFoundException.class);
    }

    @Test
    void unMeGustaPorPersona_yQuitarloDosVecesNoFalla() {
        UUID id = submit(ticket(user, event("Bolo", Instant.now()), true), 4).review().getId().value();
        UUID fan = UUID.randomUUID();

        assertThat(likes.like(id, fan)).extracting(ReviewDetails::likeCount, ReviewDetails::likedByViewer).containsExactly(1, true);
        assertThatThrownBy(() -> likes.like(id, fan)).isInstanceOf(ReviewAlreadyLikedException.class);
        likes.unlike(id, fan);
        assertThat(likes.unlike(id, fan)).extracting(ReviewDetails::likeCount, ReviewDetails::likedByViewer).containsExactly(0, false);
        assertThatThrownBy(() -> likes.like(UUID.randomUUID(), fan)).isInstanceOf(ReviewNotFoundException.class);
    }

    @Test
    void lasListasLlevanAutorYEventoSinLasOcultas() {
        EventView event = event("Bolo", Instant.now());
        Review review = submit(ticket(user, event, true), 4).review();
        UUID other = UUID.randomUUID();
        Review hidden = submit(ticket(other, event, true), 1).review();
        hidden.hide();
        UUID viewer = UUID.randomUUID();
        when(users.findAll(Set.of(user))).thenReturn(List.of(new UserView(user, "Ana", null, null, Set.of(), Instant.now())));
        when(events.findAll(List.of(event.id()))).thenReturn(Map.of(event.id(), event));
        when(social.findFollowing(eq(viewer), anyInt())).thenReturn(List.of(user, other));

        assertThat(new GetEventReviewsService(reviews, details).execute(event.id(), viewer, PAGE).content())
                .containsExactly(new ReviewDetails(review, 0, false, "Ana"));
        var following = new GetFollowingReviewsService(social, events, reviews, details);
        assertThat(following.execute(viewer, PAGE).content())
                .containsExactly(new FollowingReview(new ReviewDetails(review, 0, false, "Ana"), event));
        assertThat(following.execute(user, PAGE).content()).isEmpty();
        assertThat(new GetUserReviewsService(reviews, details).execute(other, PAGE).content())
                .containsExactly(new ReviewDetails(hidden, 0, false, null));
        assertThat(new GetEventRatingStatsService(events).execute(event.id())).isEqualTo(NO_RATINGS);
    }

    @Test
    void misConciertos_soloLosEmpezadosYElMasRecientePrimero() {
        EventView old = event("Antiguo", Instant.now().minus(Duration.ofDays(9)));
        EventView recent = event("Reciente", Instant.now().minus(Duration.ofDays(1)));
        EventView future = event("Futuro", Instant.now().plus(Duration.ofDays(1)));
        TicketView oldTicket = ticket(user, old, true);
        TicketView recentTicket = ticket(user, recent, false);
        TicketView futureTicket = ticket(user, future, false);
        when(tickets.findSoldTo(user)).thenReturn(List.of(oldTicket, futureTicket, recentTicket));
        when(events.findAll(any())).thenReturn(Map.of(old.id(), old, recent.id(), recent, future.id(), future));
        Review review = submit(oldTicket, 5).review();
        var attended = new GetAttendedEventsService(tickets, events, reviews);

        assertThat(attended.execute(user, PAGE).content())
                .containsExactly(new AttendedEvent(recentTicket, recent, null), new AttendedEvent(oldTicket, old, review));
        PageResult<AttendedEvent> second = attended.execute(user, PageQuery.of(1, 1));
        assertThat(second.content()).extracting(AttendedEvent::event).containsExactly(old);
        assertThat(second.total()).isEqualTo(2);
        assertThat(attended.execute(user, PageQuery.of(5, 1)).content()).isEmpty();
    }

    @Test
    void loQueConsultanOtrosModulos() {
        ReviewApiService api = new ReviewApiService(reviews, ratings);
        EventId event = EventId.generate();
        when(ratings.ofArtist(ArtistId.of(artist))).thenReturn(new ReviewRatings(2, 1, 2, 3, 4, 5, 3));
        when(ratings.ofEvents(List.of(event))).thenReturn(Map.of(event, new ReviewRatings(2, 1, 2, 3, 4, 5, 3)));

        assertThat(api.getArtistRatings(artist)).isEqualTo(new ArtistRatingsView(2, 1, 2, 3, 4, 5, 3));
        assertThat(api.getEventRatings(List.of(event.value()))).containsExactly(Map.entry(event.value(), new EventRatingView(3, 2)));
        assertThat(api.getEventRatings(List.of())).isEmpty();
        assertThat(api.exists(UUID.randomUUID())).isFalse();
    }
}
