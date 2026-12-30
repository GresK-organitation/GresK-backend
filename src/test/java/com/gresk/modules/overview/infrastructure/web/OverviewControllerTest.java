package com.gresk.modules.overview.infrastructure.web;

import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.finance.api.InstallmentView;
import com.gresk.modules.overview.application.port.in.GetArtistTourHistoryUseCase;
import com.gresk.modules.overview.application.port.in.GetShowOverviewUseCase;
import com.gresk.modules.overview.application.port.in.GetUnassignedQueueUseCase;
import com.gresk.modules.overview.application.port.in.SearchPromoterDataUseCase;
import com.gresk.modules.overview.application.port.in.SuggestShowsForEmailUseCase;
import com.gresk.modules.overview.domain.model.SearchResults;
import com.gresk.modules.overview.domain.model.ShowOverview;
import com.gresk.modules.overview.domain.model.TourPerformance;
import com.gresk.modules.overview.domain.model.UnassignedQueue;
import com.gresk.modules.overview.domain.service.ShowReadiness;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;
import com.gresk.modules.overview.infrastructure.web.mapper.OverviewWebMapper;
import com.gresk.modules.rider.api.ChecklistProgressView;
import com.gresk.modules.show.api.ShowSummaryView;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El panel lee estos campos por su nombre: si cambia uno, tiene que fallar aquí. */
@WebSliceTest({OverviewController.class, OverviewWebMapper.class, SecurityContextService.class})
class OverviewControllerTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final Instant DATE = Instant.parse("2027-05-10T20:00:00Z");
    private static final String OVERVIEW = "/api/v1/shows/" + ID + "/overview";
    private static final String SUGGESTED = "/api/v1/promoters/me/emails/" + ID + "/suggested-shows";
    private static final ContractSummaryView CONTRACT = new ContractSummaryView(ID, "GRK-1", "PERFORMANCE", "SIGNED", "Capital SL", BigDecimal.TEN, "EUR");
    private static final EmailSummaryView EMAIL = new EmailSummaryView(ID, "Horarios", "Sala", "sala@example.com", "HORARIO", "DONE", DATE);

    @Autowired private MockMvc mvc;
    @MockitoBean private GetShowOverviewUseCase getShowOverview;
    @MockitoBean private GetUnassignedQueueUseCase getUnassignedQueue;
    @MockitoBean private SearchPromoterDataUseCase search;
    @MockitoBean private SuggestShowsForEmailUseCase suggest;
    @MockitoBean private GetArtistTourHistoryUseCase getArtistTourHistory;

    @Test
    void expediente_conTodosSusCampos() throws Exception {
        when(getShowOverview.execute(ID, PROMOTER)).thenReturn(new ShowOverview(
                new ShowSummaryView(ID, "Capital Live", "CONFIRMADO", DATE, "Apolo", 300, ID, ID), List.of(CONTRACT), List.of(EMAIL),
                List.of(new InstallmentView(ID, ID, "DEPOSIT", BigDecimal.TEN, "EUR", LocalDate.parse("2027-05-01"), "PENDING")),
                new ChecklistProgressView(3, 1), List.of(new TaskView(ID, "Llamar", DATE)), List.of("Capital Boys"),
                ShowReadiness.evaluate(new ShowReadiness.Facts("CONFIRMADO", true, true, true, true, true))));

        mvc.perform(get(OVERVIEW).with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.show.scheduledDate").value(DATE.toString())).andExpect(jsonPath("$.show.confirmedCapacity").value(300))
                .andExpect(jsonPath("$.show.venueName").value("Apolo")).andExpect(jsonPath("$.show.linkedEventId").value(ID.toString()))
                .andExpect(jsonPath("$.contracts[0].partyBName").value("Capital SL")).andExpect(jsonPath("$.contracts[0].feeAmount").value(10))
                .andExpect(jsonPath("$.contracts[0].feeCurrency").value("EUR")).andExpect(jsonPath("$.contracts[0].signed").doesNotExist())
                .andExpect(jsonPath("$.emails[0].receivedAt").value(DATE.toString()))
                .andExpect(jsonPath("$.installments[0].contractId").value(ID.toString())).andExpect(jsonPath("$.installments[0].dueDate").value("2027-05-01"))
                .andExpect(jsonPath("$.rider.requiredTotal").value(3)).andExpect(jsonPath("$.rider.requiredUnconfirmed").value(1))
                .andExpect(jsonPath("$.tasks[0].startAt").value(DATE.toString())).andExpect(jsonPath("$.artists[0]").value("Capital Boys"))
                .andExpect(jsonPath("$.readiness.nextStatus").value("EN_VENTA")).andExpect(jsonPath("$.readiness.requirements[0].label").value("Recinto y aforo"));
    }

    @Test
    void expediente_deOtraPromotora_devuelve404() throws Exception {
        when(getShowOverview.execute(ID, PROMOTER)).thenThrow(new NotFoundException("SHOW_NOT_FOUND", "x") {});

        mvc.perform(get(OVERVIEW).with(promoter(PROMOTER))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("SHOW_NOT_FOUND"));
    }

    @Test
    void sinAsignarBuscarYSugerir() throws Exception {
        when(getUnassignedQueue.execute(PROMOTER)).thenReturn(new UnassignedQueue(List.of(EMAIL), List.of(CONTRACT), 240, 1));
        when(search.execute(PROMOTER, "ap")).thenReturn(new SearchResults(List.of(new SearchResults.Hit(ID, "Capital Live", "Apolo")), List.of(), List.of(), List.of()));
        when(suggest.execute(ID, PROMOTER)).thenReturn(List.of(new Suggestion(ID, "Capital Live", 85, "ALTA", List.of("Menciona la sala Apolo"))));

        mvc.perform(get("/api/v1/unassigned").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.emails[0].processingStatus").value("DONE")).andExpect(jsonPath("$.contracts[0].referenceNumber").value("GRK-1"))
                .andExpect(jsonPath("$.emailCount").value(240)).andExpect(jsonPath("$.contractCount").value(1));
        mvc.perform(get("/api/v1/search?q=ap").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$.shows[0].id").value(ID.toString())).andExpect(jsonPath("$.shows[0].detail").value("Apolo"))
                .andExpect(jsonPath("$.artists").isEmpty());
        mvc.perform(get(SUGGESTED).with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].showId").value(ID.toString())).andExpect(jsonPath("$[0].confidence").value("ALTA"))
                .andExpect(jsonPath("$[0].reasons[0]").value("Menciona la sala Apolo"));
    }

    @Test
    void historialDeUnArtista_conTodosSusCampos() throws Exception {
        when(getArtistTourHistory.execute(ID, PROMOTER)).thenReturn(List.of(new TourPerformance(ID, "Gira", LocalDate.parse("2026-12-20"), "Girona",
                "Sala", 100, 1, null, null, null, null, null, "NO_CONTRACT")));

        mvc.perform(get("/api/v1/artists/" + ID + "/tour-history").with(promoter(PROMOTER))).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventId").value(ID.toString())).andExpect(jsonPath("$[0].eventTitle").value("Gira"))
                .andExpect(jsonPath("$[0].eventDate").value("2026-12-20")).andExpect(jsonPath("$[0].city").value("Girona"))
                .andExpect(jsonPath("$[0].venue").value("Sala")).andExpect(jsonPath("$[0].capacity").value(100))
                .andExpect(jsonPath("$[0].ticketsSold").value(1)).andExpect(jsonPath("$[0].grossRevenue").isEmpty())
                .andExpect(jsonPath("$[0].contractStatus").value("NO_CONTRACT"));
    }

    @Test
    void peticionMalFormada_devuelve400() throws Exception {
        mvc.perform(get("/api/v1/search").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/shows/no-es-un-id/overview").with(promoter(PROMOTER))).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/v1/unassigned", "/api/v1/search?q=ap", "/api/v1/shows/7b1f0c1e-0000-4000-8000-000000000000/overview",
            "/api/v1/promoters/me/emails/7b1f0c1e-0000-4000-8000-000000000000/suggested-shows",
            "/api/v1/artists/7b1f0c1e-0000-4000-8000-000000000000/tour-history"})
    void soloParaPromotoras(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        mvc.perform(get(path).with(fan(PROMOTER))).andExpect(status().isForbidden());
        verifyNoInteractions(getShowOverview, getUnassignedQueue, search, suggest, getArtistTourHistory);
    }
}
