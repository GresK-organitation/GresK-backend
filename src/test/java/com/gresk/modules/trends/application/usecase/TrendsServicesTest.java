package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.command.RegisterFeedSourceCommand;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.application.query.TrendingGenresQuery;
import com.gresk.modules.trends.domain.exception.ChronicleNotFoundException;
import com.gresk.modules.trends.domain.exception.DuplicateFeedSourceException;
import com.gresk.modules.trends.domain.exception.FeedSourceNotFoundException;
import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.model.FeedSourceStatus;
import com.gresk.modules.trends.domain.model.GenreCount;
import com.gresk.modules.trends.domain.model.GenreTrend;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.model.VisitedVenue;
import com.gresk.modules.trends.domain.port.out.TrendsQueryPort;
import com.gresk.shared.domain.PageQuery;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TrendsServicesTest {

    private static final Instant NOW = Instant.parse("2026-12-24T10:00:00Z");
    private static final PageQuery PAGE = PageQuery.of(0, 20);
    private static final UUID ADMIN = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final RegisterFeedSourceCommand COMMAND = new RegisterFeedSourceCommand("Medio", "https://medio.example/feed", null);

    private final InMemoryTrends store = new InMemoryTrends();
    private final RegisterFeedSourceService register = new RegisterFeedSourceService(store.sources);
    private final ReviewFeedSourceService review = new ReviewFeedSourceService(store.sources);
    private final TrendsQueryPort trends = mock(TrendsQueryPort.class);

    @Test
    void registrar_saleEnElListadoYNoSeRepite() {
        FeedSource source = register.execute(COMMAND);

        assertThat(new ListFeedSourcesService(store.sources).execute(PAGE).content()).containsExactly(source);
        assertThatThrownBy(() -> register.execute(COMMAND)).isInstanceOf(DuplicateFeedSourceException.class);
    }

    @Test
    void revisar_apruebaRechazaYFallaSiNoExiste() {
        FeedSourceId id = register.execute(COMMAND).getId();

        assertThat(review.approve(id, ADMIN).getStatus()).isEqualTo(FeedSourceStatus.APPROVED);
        assertThat(review.reject(id, ADMIN).getStatus()).isEqualTo(FeedSourceStatus.REJECTED);
        assertThatThrownBy(() -> review.approve(FeedSourceId.generate(), ADMIN)).isInstanceOf(FeedSourceNotFoundException.class);
    }

    @Test
    void ocultar_laQuitaDelListado() {
        FeedSource source = register.execute(COMMAND);
        Chronicle chronicle = Chronicle.publish(new FeedEntry("g", "Título", "", "https://medio.example/a", NOW), source, NOW);
        store.chronicles.save(chronicle);
        ListPublishedChroniclesService list = new ListPublishedChroniclesService(store.chronicles);
        HideChronicleService hide = new HideChronicleService(store.chronicles);
        assertThat(list.execute(PAGE).content()).containsExactly(chronicle);

        hide.execute(chronicle.getId());

        assertThat(list.execute(PAGE).total()).isZero();
        assertThatThrownBy(() -> hide.execute(ChronicleId.generate())).isInstanceOf(ChronicleNotFoundException.class);
    }

    @Test
    void clasificaciones_pidenSuPeriodoYSuLimite() {
        Period period = new Period(NOW.minusSeconds(86_400), NOW);
        Period previous = new Period(NOW.minusSeconds(172_800), NOW.minusSeconds(86_400));
        RankingQuery query = new RankingQuery(period, 3);
        when(trends.findTopRatedArtists(5, 3)).thenReturn(List.of(new RatedArtist(ID, "Banda", 4.5, 9)));
        when(trends.findMostReviewedArtists(period, 3)).thenReturn(List.of(new ReviewedArtist(ID, "Banda", 9)));
        when(trends.findMostVisitedVenues(period, 3)).thenReturn(List.of(new VisitedVenue("Sala", 100, 2)));
        when(trends.findMostDiscussedEvents(period, 3)).thenReturn(List.of(new DiscussedEvent(ID, "Bolo", 9)));
        when(trends.findHighestSellThrough(period, 3)).thenReturn(List.of(new SoldEvent(ID, "Bolo", 100)));
        when(trends.countEventsByGenre(period)).thenReturn(List.of(new GenreCount("ROCK", 3)));
        when(trends.countEventsByGenre(previous)).thenReturn(List.of(new GenreCount("ROCK", 2)));

        assertThat(new GetTopRatedArtistsService(trends).execute(new TopRatedArtistsQuery(5, 3))).hasSize(1);
        assertThat(new GetMostReviewedArtistsService(trends).execute(query)).hasSize(1);
        assertThat(new GetMostVisitedVenuesService(trends).execute(query)).hasSize(1);
        assertThat(new GetMostDiscussedEventsService(trends).execute(query)).hasSize(1);
        assertThat(new GetHighestSellThroughService(trends).execute(query)).hasSize(1);
        assertThat(new GetTrendingGenresService(trends).execute(new TrendingGenresQuery(period, previous, 3)))
                .containsExactly(new GenreTrend("ROCK", 3, 2));
    }
}
