package com.gresk.modules.trends.infrastructure.web;

import com.gresk.modules.trends.application.command.RegisterFeedSourceCommand;
import com.gresk.modules.trends.application.port.in.GetHighestSellThroughUseCase;
import com.gresk.modules.trends.application.port.in.GetMostDiscussedEventsUseCase;
import com.gresk.modules.trends.application.port.in.GetMostReviewedArtistsUseCase;
import com.gresk.modules.trends.application.port.in.GetMostVisitedVenuesUseCase;
import com.gresk.modules.trends.application.port.in.GetTopRatedArtistsUseCase;
import com.gresk.modules.trends.application.port.in.GetTrendingGenresUseCase;
import com.gresk.modules.trends.application.port.in.HideChronicleUseCase;
import com.gresk.modules.trends.application.port.in.ListFeedSourcesUseCase;
import com.gresk.modules.trends.application.port.in.ListPublishedChroniclesUseCase;
import com.gresk.modules.trends.application.port.in.RegisterFeedSourceUseCase;
import com.gresk.modules.trends.application.port.in.ReviewFeedSourceUseCase;
import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.domain.exception.ChronicleNotFoundException;
import com.gresk.modules.trends.domain.exception.DuplicateFeedSourceException;
import com.gresk.modules.trends.domain.exception.InvalidFeedSourceTransitionException;
import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.DiscussedEvent;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.GenreTrend;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.domain.model.RatedArtist;
import com.gresk.modules.trends.domain.model.ReviewedArtist;
import com.gresk.modules.trends.domain.model.SoldEvent;
import com.gresk.modules.trends.domain.model.VisitedVenue;
import com.gresk.modules.trends.infrastructure.web.mapper.TrendsWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.admin;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Las clasificaciones y las crónicas son públicas; los medios, solo de los admins. */
@WebSliceTest({TrendsController.class, ChronicleController.class, FeedSourceAdminController.class, TrendsWebMapper.class, SecurityContextService.class})
class TrendsControllersTest {

    private static final String BASE = "/api/v1/tendencias";
    private static final String SOURCES = BASE + "/admin/feed-sources";
    private static final String PERIOD = "from=2026-11-01T00:00:00Z&to=2026-12-01T00:00:00Z";
    private static final Instant NOW = Instant.parse("2026-12-01T00:00:00Z");
    private static final RankingQuery MONTH = new RankingQuery(new Period(Instant.parse("2026-11-01T00:00:00Z"), NOW), 10);
    private static final UUID ID = UUID.randomUUID();

    @Autowired private MockMvc mvc;
    @MockitoBean private GetTopRatedArtistsUseCase topRated;
    @MockitoBean private GetMostReviewedArtistsUseCase mostReviewed;
    @MockitoBean private GetMostVisitedVenuesUseCase mostVisited;
    @MockitoBean private GetMostDiscussedEventsUseCase mostDiscussed;
    @MockitoBean private GetHighestSellThroughUseCase sellThrough;
    @MockitoBean private GetTrendingGenresUseCase genres;
    @MockitoBean private ListPublishedChroniclesUseCase chronicles;
    @MockitoBean private RegisterFeedSourceUseCase register;
    @MockitoBean private ListFeedSourcesUseCase sources;
    @MockitoBean private ReviewFeedSourceUseCase review;
    @MockitoBean private HideChronicleUseCase hide;

    private final FeedSource source = FeedSource.register("Medio", "https://medio.example/feed", null, NOW);

    @Test
    void clasificaciones_sinSesion_devuelvenSusCampos() throws Exception {
        when(topRated.execute(new TopRatedArtistsQuery(5, 10))).thenReturn(List.of(new RatedArtist(ID, "Banda", 4.5, 9)));
        when(mostReviewed.execute(MONTH)).thenReturn(List.of(new ReviewedArtist(ID, "Banda", 9)));
        when(mostVisited.execute(MONTH)).thenReturn(List.of(new VisitedVenue("Sala", 100, 2)));
        when(mostDiscussed.execute(MONTH)).thenReturn(List.of(new DiscussedEvent(ID, "Bolo", 7)));
        when(sellThrough.execute(MONTH)).thenReturn(List.of(new SoldEvent(ID, "Bolo", 98.5)));
        when(genres.execute(any())).thenReturn(List.of(new GenreTrend("ROCK", 3, 2)));

        mvc.perform(get(BASE + "/artists/top-rated")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].artistId").value(ID.toString())).andExpect(jsonPath("$[0].avgRating").value(4.5));
        mvc.perform(get(BASE + "/artists/most-reviewed?" + PERIOD)).andExpect(jsonPath("$[0].artistName").value("Banda")).andExpect(jsonPath("$[0].reviewCount").value(9));
        mvc.perform(get(BASE + "/venues/most-visited?" + PERIOD)).andExpect(jsonPath("$[0].venueName").value("Sala"))
                .andExpect(jsonPath("$[0].attendeeCount").value(100)).andExpect(jsonPath("$[0].eventCount").value(2));
        mvc.perform(get(BASE + "/events/most-discussed?" + PERIOD)).andExpect(jsonPath("$[0].eventTitle").value("Bolo")).andExpect(jsonPath("$[0].reviewCount").value(7));
        mvc.perform(get(BASE + "/events/highest-sell-through?" + PERIOD)).andExpect(jsonPath("$[0].sellThroughPercent").value(98.5));
        mvc.perform(get(BASE + "/genres/trending?currentFrom=2026-11-01T00:00:00Z&currentTo=2026-12-01T00:00:00Z&previousFrom=2026-10-01T00:00:00Z&previousTo=2026-11-01T00:00:00Z"))
                .andExpect(jsonPath("$[0].genre").value("ROCK")).andExpect(jsonPath("$[0].currentCount").value(3))
                .andExpect(jsonPath("$[0].previousCount").value(2)).andExpect(jsonPath("$[0].growthPercent").value(50.0));
    }

    @Test
    void clasificaciones_conUnPeriodoQueNoVale_devuelven400() throws Exception {
        mvc.perform(get(BASE + "/venues/most-visited?from=2026-12-01T00:00:00Z&to=2026-11-01T00:00:00Z"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PERIOD"));
        mvc.perform(get(BASE + "/venues/most-visited?from=2026-12-01T00:00:00Z")).andExpect(status().isBadRequest());
        mvc.perform(get(BASE + "/venues/most-visited?from=ayer&to=hoy")).andExpect(status().isBadRequest());
        verifyNoInteractions(mostVisited);
    }

    @Test
    void cronicas_sinSesion_salenPorPaginas() throws Exception {
        Chronicle chronicle = Chronicle.publish(new FeedEntry("g", "Título", "Resumen", "https://medio.example/a", NOW), source, NOW);
        when(chronicles.execute(PageQuery.of(1, 100))).thenReturn(new PageResult<>(List.of(chronicle), PageQuery.of(1, 100), 101));

        mvc.perform(get(BASE + "/chronicles?page=1&size=500")).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(101)).andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.content[0].title").value("Título")).andExpect(jsonPath("$.content[0].excerpt").value("Resumen"))
                .andExpect(jsonPath("$.content[0].link").value("https://medio.example/a")).andExpect(jsonPath("$.content[0].sourceName").value("Medio"));
        mvc.perform(get(BASE + "/chronicles?page=-1")).andExpect(status().isBadRequest());
    }

    @Test
    void registrar_devuelve201YSinLosHuecosDeAlrededor() throws Exception {
        when(register.execute(new RegisterFeedSourceCommand("Medio", "https://medio.example/feed", null))).thenReturn(source);

        mvc.perform(post(SOURCES).with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \" Medio \", \"feedUrl\": \" https://medio.example/feed\", \"sourceUrl\": \"\"}"))
                .andExpect(status().isCreated()).andExpect(header().string("Location", SOURCES))
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL")).andExpect(jsonPath("$.id").value(source.getId().value().toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\": \"Medio\"}", "{\"name\": \" \", \"feedUrl\": \"https://m.example\"}"})
    void registrar_sinLosDatosObligatorios_devuelve400(String body) throws Exception {
        mvc.perform(post(SOURCES).with(admin()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        verifyNoInteractions(register);
    }

    @Test
    void registrar_unFeedRepetido_devuelve409() throws Exception {
        when(register.execute(any())).thenThrow(new DuplicateFeedSourceException("x"));

        mvc.perform(post(SOURCES).with(admin()).contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Medio\", \"feedUrl\": \"https://m.example\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("DUPLICATE_FEED_SOURCE"));
    }

    @Test
    void medios_listarAprobarYRechazar() throws Exception {
        when(sources.execute(PageQuery.of(0, 20))).thenReturn(new PageResult<>(List.of(source), PageQuery.of(0, 20), 1));
        when(review.approve(eq(source.getId()), any())).thenReturn(source);
        when(review.reject(eq(source.getId()), any())).thenThrow(new InvalidFeedSourceTransitionException("Este medio ya está rechazado."));

        mvc.perform(get(SOURCES).with(admin())).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].feedUrl").value("https://medio.example/feed"));
        mvc.perform(put(SOURCES + "/" + source.getId().value() + "/approve").with(admin())).andExpect(status().isOk());
        mvc.perform(put(SOURCES + "/" + source.getId().value() + "/reject").with(admin())).andExpect(status().isConflict());
    }

    @Test
    void ocultar_devuelve204O404() throws Exception {
        mvc.perform(put(BASE + "/admin/chronicles/" + ID + "/hide").with(admin())).andExpect(status().isNoContent());
        doThrow(new ChronicleNotFoundException(ChronicleId.of(ID))).when(hide).execute(ChronicleId.of(ID));
        mvc.perform(put(BASE + "/admin/chronicles/" + ID + "/hide").with(admin())).andExpect(status().isNotFound());
    }

    @Test
    void losMedios_soloLosVeUnAdmin() throws Exception {
        mvc.perform(get(SOURCES)).andExpect(status().isUnauthorized());
        mvc.perform(get(SOURCES).with(promoter(ID))).andExpect(status().isForbidden());
        mvc.perform(put(BASE + "/admin/chronicles/" + ID + "/hide").with(promoter(ID))).andExpect(status().isForbidden());
        verifyNoInteractions(sources, hide);
    }
}
