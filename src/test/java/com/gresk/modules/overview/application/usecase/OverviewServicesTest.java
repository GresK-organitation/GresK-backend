package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.artist.api.OwnedArtistView;
import com.gresk.modules.contract.api.ContractDirectoryApi;
import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.email.api.EmailTextView;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.api.InstallmentApi;
import com.gresk.modules.finance.api.InstallmentView;
import com.gresk.modules.overview.domain.model.SearchResults;
import com.gresk.modules.overview.domain.model.SearchResults.Hit;
import com.gresk.modules.overview.domain.model.ShowOverview;
import com.gresk.modules.overview.domain.model.UnassignedQueue;
import com.gresk.modules.overview.domain.service.ShowReadiness.Requirement;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;
import com.gresk.modules.rider.api.ChecklistProgressView;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.show.api.ShowDirectoryApi;
import com.gresk.modules.show.api.ShowSummaryView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OverviewServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID SHOW = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID HEADLINER = UUID.randomUUID();
    private static final UUID SUPPORT = UUID.randomUUID();
    private static final Instant DATE = Instant.parse("2027-05-10T20:00:00Z");
    private static final ContractSummaryView CONTRACT = new ContractSummaryView(UUID.randomUUID(), "GRK-1", "PERFORMANCE", "SIGNED", "Capital SL",
            new BigDecimal("1800"), "EUR");
    private static final EmailSummaryView EMAIL = new EmailSummaryView(UUID.randomUUID(), "Horarios", null, "sala@example.com", null, "PENDING", DATE);

    private final ShowDirectoryApi shows = mock(ShowDirectoryApi.class);
    private final ContractDirectoryApi contracts = mock(ContractDirectoryApi.class);
    private final EmailDirectoryApi emails = mock(EmailDirectoryApi.class);
    private final InstallmentApi installments = mock(InstallmentApi.class);
    private final RiderApi riders = mock(RiderApi.class);
    private final AgendaApi agenda = mock(AgendaApi.class);
    private final EventApi events = mock(EventApi.class);
    private final ArtistApi artists = mock(ArtistApi.class);
    private final LineUps lineUps = new LineUps(events, artists);
    private final GetShowOverviewService overview = new GetShowOverviewService(shows, contracts, emails, installments, riders, agenda, lineUps);
    private final SearchPromoterDataService search = new SearchPromoterDataService(shows, artists, contracts, emails);

    @Test
    void expediente_reuneLoDeLaProduccionYLoDeSuFicha() {
        InstallmentView installment = new InstallmentView(UUID.randomUUID(), CONTRACT.id(), "DEPOSIT", BigDecimal.TEN, "EUR", LocalDate.EPOCH, "PENDING");
        TaskView task = new TaskView(UUID.randomUUID(), "Llamar", DATE);
        when(shows.get(SHOW, PROMOTER)).thenReturn(show(SHOW, "Capital Live", EVENT));
        when(contracts.findByShow(SHOW, EVENT, PROMOTER)).thenReturn(List.of(CONTRACT));
        when(emails.findByShow(SHOW, EVENT, PROMOTER, 50)).thenReturn(List.of(EMAIL));
        when(installments.findByContracts(List.of(CONTRACT.id()), PROMOTER)).thenReturn(List.of(installment));
        when(riders.findChecklistProgress(EVENT)).thenReturn(Optional.of(new ChecklistProgressView(3, 1)));
        when(agenda.findOpenTasks(EVENT, PROMOTER, 50)).thenReturn(List.of(task));
        lineUp(EVENT, HEADLINER, SUPPORT);

        ShowOverview result = overview.execute(SHOW, PROMOTER);

        assertThat(result.contracts()).containsExactly(CONTRACT);
        assertThat(result.emails()).containsExactly(EMAIL);
        assertThat(result.installments()).containsExactly(installment);
        assertThat(result.rider()).isEqualTo(new ChecklistProgressView(3, 1));
        assertThat(result.tasks()).containsExactly(task);
        assertThat(result.artists()).containsExactly("Capital Boys", "Teloneros");
        assertThat(result.readiness().nextStatus()).isEqualTo("EN_VENTA");
        assertThat(result.readiness().requirements()).allMatch(Requirement::done);
    }

    @Test
    void expediente_sinFichaDeVenta_noPreguntaPorLoQueCuelgaDeElla() {
        when(shows.get(SHOW, PROMOTER)).thenReturn(show(SHOW, "Capital Live", null));

        ShowOverview result = overview.execute(SHOW, PROMOTER);

        assertThat(result.rider()).isNull();
        assertThat(result.tasks()).isEmpty();
        assertThat(result.artists()).isEmpty();
        assertThat(result.readiness().requirements()).filteredOn(need -> !need.done()).extracting(Requirement::key).containsExactly("listing", "signedContract", "rider");
        verifyNoInteractions(riders, agenda, events, artists);
    }

    @Test
    void sinAsignar_daLaListaRecortadaYElTotal() {
        when(emails.findUnassigned(PROMOTER, 100)).thenReturn(List.of(EMAIL));
        when(contracts.findUnassigned(PROMOTER, 100)).thenReturn(List.of(CONTRACT));
        when(emails.countUnassigned(PROMOTER)).thenReturn(240);
        when(contracts.countUnassigned(PROMOTER)).thenReturn(1);

        assertThat(new GetUnassignedQueueService(emails, contracts).execute(PROMOTER))
                .isEqualTo(new UnassignedQueue(List.of(EMAIL), List.of(CONTRACT), 240, 1));
    }

    @Test
    void buscar_miraEnLosCuatroSitiosSinLosEspaciosDeAlrededor() {
        when(shows.search(PROMOTER, "capital", 5)).thenReturn(List.of(show(SHOW, "Capital Live", null)));
        when(artists.searchOwned(PROMOTER, "capital", 5)).thenReturn(List.of(new OwnedArtistView(HEADLINER, "Capital Boys", "Madrid")));
        when(contracts.search(PROMOTER, "capital", 5)).thenReturn(List.of(CONTRACT));
        when(emails.search(PROMOTER, "capital", 5)).thenReturn(List.of(EMAIL));

        assertThat(search.execute(PROMOTER, " capital ")).isEqualTo(new SearchResults(
                List.of(new Hit(SHOW, "Capital Live", "Sala Lejana")),
                List.of(new Hit(HEADLINER, "Capital Boys", "Madrid")),
                List.of(new Hit(CONTRACT.id(), "GRK-1", "Capital SL")),
                List.of(new Hit(EMAIL.id(), "Horarios", "sala@example.com"))));
    }

    @Test
    void buscar_conUnaSolaLetra_noPreguntaANadie() {
        assertThat(search.execute(PROMOTER, " a ")).isEqualTo(SearchResults.NONE);
        verifyNoInteractions(shows, artists, contracts, emails);
    }

    @Test
    void sugerir_comparaElCorreoConLasProduccionesAbiertasYPideLosCartelesDeUnaVez() {
        UUID other = UUID.randomUUID();
        when(emails.getText(EMAIL.id(), PROMOTER)).thenReturn(new EmailTextView("Horarios Capital Live", "Llegan los Capital Boys", null));
        when(shows.findOpen(PROMOTER, 200)).thenReturn(List.of(show(other, "Otra noche", null), show(SHOW, "Capital Live", EVENT)));
        lineUp(EVENT, HEADLINER, SUPPORT);

        List<Suggestion> suggestions = new SuggestShowsForEmailService(emails, shows, lineUps).execute(EMAIL.id(), PROMOTER);

        assertThat(suggestions).singleElement().satisfies(suggestion -> {
            assertThat(suggestion.showId()).isEqualTo(SHOW);
            assertThat(suggestion.confidence()).isEqualTo("ALTA");
        });
        verify(events).findAll(List.of(EVENT));
        verify(shows).findOpen(eq(PROMOTER), anyInt());
    }

    private void lineUp(UUID event, UUID... artistIds) {
        when(events.findAll(List.of(event))).thenReturn(Map.of(event, new EventView(event, PROMOTER, "Capital Live", null, EventView.Status.DRAFT, DATE,
                Set.of(), null, null, new BigDecimal("10.00"), null, 0, null, null, List.of(artistIds), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0))));
        // Sin un orden concreto: el del cartel lo pone el evento
        when(artists.findAll(any())).thenReturn(List.of(new ArtistView(SUPPORT, "Teloneros", null), new ArtistView(HEADLINER, "Capital Boys", null)));
    }

    private static ShowSummaryView show(UUID id, String name, UUID eventId) {
        return new ShowSummaryView(id, name, "CONFIRMADO", DATE, "Sala Lejana", 300, null, eventId);
    }
}
