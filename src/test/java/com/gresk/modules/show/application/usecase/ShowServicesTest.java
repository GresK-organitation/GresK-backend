package com.gresk.modules.show.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import com.gresk.modules.show.application.command.AddLogEntryCommand;
import com.gresk.modules.show.application.command.CancelShowCommand;
import com.gresk.modules.show.application.command.CreateShowCommand;
import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.application.command.PlaceHoldCommand;
import com.gresk.modules.show.application.command.RunViabilitySimulationCommand;
import com.gresk.modules.show.application.command.SelectVenueCommand;
import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.modules.show.application.command.UpdateShowDetailsCommand;
import com.gresk.modules.show.application.query.ListShowsQuery;
import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.exception.ShowNotFoundException;
import com.gresk.modules.show.domain.exception.VenueCapacityExceededException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import com.gresk.modules.show.domain.model.valueobject.RevenueAssumptions;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueCapacityView;
import com.gresk.modules.venue.api.VenueView;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Percentage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Los casos de uso con los puertos en memoria. */
class ShowServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID VENUE = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final Instant DATE = Instant.parse("2030-05-01T20:00:00Z");
    private static final FinancialSimulation SIMULATION = new FinancialSimulation(List.of(),
            new RevenueAssumptions(BigDecimal.TEN, Percentage.of(80), "EUR"));

    private final InMemoryShows shows = new InMemoryShows();
    private final List<ShowLogEntry> entries = new ArrayList<>();
    private final ShowLogRepository log = new ShowLogRepository() {
        @Override
        public ShowLogEntry save(ShowLogEntry entry) {
            entries.add(entry);
            return entry;
        }

        @Override
        public PageResult<ShowLogEntry> findByShow(ShowId showId, PageQuery page) {
            return new PageResult<>(entries.stream().filter(entry -> entry.showId().equals(showId)).toList(), page, entries.size());
        }
    };
    private final VenueApi venues = mock(VenueApi.class);
    private final EventApi events = mock(EventApi.class);
    private final EventListingApi listings = mock(EventListingApi.class);
    private final OwnedShows owned = new OwnedShows(shows, log);

    @BeforeEach
    void catalogo() {
        venue(true);
        when(venues.getCapacity(VENUE, "PISTA")).thenReturn(new VenueCapacityView("PISTA", "Pista", 500));
        when(listings.create(any())).thenReturn(EVENT);
    }

    private void venue(boolean verified) {
        VenueView venue = mock(VenueView.class);
        when(venue.id()).thenReturn(VENUE);
        when(venue.name()).thenReturn("Sala");
        when(venue.verified()).thenReturn(verified);
        when(venues.get(VENUE)).thenReturn(venue);
        when(venues.find(VENUE)).thenReturn(Optional.of(venue));
    }

    private UUID create(String name) {
        return new CreateShowService(shows).execute(new CreateShowCommand(PROMOTER, name, DATE)).getId().value();
    }

    /** Con recinto y simulación. */
    private UUID prepared(String name) {
        UUID id = create(name);
        new SelectVenueService(owned, shows, venues).execute(new SelectVenueCommand(id, PROMOTER, VENUE, "PISTA"));
        new RunViabilitySimulationService(owned, shows).execute(new RunViabilitySimulationCommand(id, PROMOTER, SIMULATION));
        return id;
    }

    private Show get(UUID id) {
        return new GetShowService(owned).execute(id, PROMOTER);
    }

    private SetListingDraftCommand listing(UUID id, int capacity, FileUpload cover) {
        return new SetListingDraftCommand(id, PROMOTER, Set.of(MusicGenre.INDIE), BigDecimal.TEN, "EUR", capacity, "Gira", cover, null);
    }

    private SetListingDraftService setListing() {
        return new SetListingDraftService(owned, shows, listings, TransactionOperations.withoutTransaction());
    }

    @Test
    void recorrido_apuntaCadaCambioDeEstado() {
        UUID id = prepared("Gira");
        setListing().execute(listing(id, 300, null));
        new PlaceHoldService(owned).execute(new PlaceHoldCommand(id, PROMOTER, Duration.ofHours(24)));
        new ConfirmShowService(owned, venues).execute(id, PROMOTER);
        new OpenSalesService(owned, listings).execute(id, PROMOTER);
        new StartExecutionService(owned).execute(id, PROMOTER);
        new FinishShowService(owned).execute(id, PROMOTER);
        api().settle(id, PROMOTER, 320, new BigDecimal("6400"), new BigDecimal("3000"));

        verify(listings).publish(EVENT, PROMOTER);
        assertThat(get(id).getStatus()).isEqualTo(ShowStatus.LIQUIDADO);
        assertThat(get(id).getVenueBooking().confirmedCapacity()).isEqualTo(500);
        assertThat(new GetShowTimelineService(owned, log).execute(id, PROMOTER, new PageQuery(0, 20)).content())
                .hasSize(6).allMatch(entry -> entry.actor().equals(PROMOTER.toString()));
    }

    @Test
    void deOtraPromotora_esComoSiNoExistiera() {
        UUID id = create("Mía");
        UUID other = UUID.randomUUID();
        assertThatThrownBy(() -> new GetShowService(owned).execute(id, other)).isInstanceOf(ShowNotFoundException.class);
        assertThatThrownBy(() -> new CancelShowService(owned, log, listings).execute(new CancelShowCommand(id, other, null)))
                .isInstanceOf(ShowNotFoundException.class);
        assertThat(api().find(id, other)).isEmpty();
        assertThatThrownBy(() -> api().get(id, other)).isInstanceOf(ShowNotFoundException.class);
    }

    @Test
    void confirmar_necesitaUnaSalaVerificada() {
        venue(false);
        UUID id = prepared("Pendiente");

        assertThatThrownBy(() -> new ConfirmShowService(owned, venues).execute(id, PROMOTER)).isInstanceOf(IncompleteShowException.class);
        assertThat(entries).isEmpty();
    }

    @Test
    void fichaDeVenta_seCreaUnaVezYLaPortadaVaAparte() {
        UUID id = prepared("Gira");
        setListing().execute(listing(id, 300, null));
        verify(listings).create(argThat(sheet -> sheet.title().equals("Gira") && sheet.venueId().equals(VENUE)
                && sheet.eventDate().equals(DATE) && sheet.artistIds().isEmpty() && sheet.coverImage() == null));

        FileUpload cover = mock(FileUpload.class);
        setListing().execute(listing(id, 350, cover));

        verify(listings, times(1)).create(any());
        verify(listings).update(eq(EVENT), argThat(sheet -> Integer.valueOf(350).equals(sheet.totalCapacity()) && sheet.coverImage() == null));
        verify(listings).update(eq(EVENT), argThat(sheet -> sheet.title() == null && sheet.artistIds() == null && sheet.coverImage() == cover));
        assertThat(api().findByEvent(EVENT, PROMOTER)).contains(new ShowView(id, "Gira", EVENT));
    }

    @Test
    void fichaDeVenta_siNoSePuedeGuardarNoSeTocaElEvento() {
        UUID id = prepared("Gira");
        assertThatThrownBy(() -> setListing().execute(listing(id, 501, mock(FileUpload.class))))
                .isInstanceOf(VenueCapacityExceededException.class);
        verifyNoInteractions(listings);
    }

    @Test
    void duplicar_copiaLoQueNoEsDeEsaNoche() {
        UUID id = prepared("Residencia");
        setListing().execute(listing(id, 300, null));
        EventView event = new EventView(EVENT, PROMOTER, "Residencia", "Cada jueves", EventView.Status.DRAFT, DATE, Set.of(MusicGenre.JAZZ),
                BigDecimal.TEN, "EUR", new BigDecimal("10.00"), 300, 0, null, null, List.of(), null);
        when(events.find(EVENT)).thenReturn(Optional.of(event));
        UUID copiedEvent = UUID.randomUUID();
        when(listings.create(any())).thenReturn(copiedEvent);

        Show copy = duplicate(id, "Residencia 2");

        assertThat(copy.getScheduledDate()).isNull();
        assertThat(copy.getVenueBooking()).isEqualTo(get(id).getVenueBooking());
        assertThat(copy.getFinancialSimulation()).isEqualTo(SIMULATION);
        assertThat(copy.getLinkedMarketplaceEventId()).isEqualTo(copiedEvent);
        verify(listings).create(argThat(sheet -> sheet.title().equals("Residencia 2") && sheet.eventDate() == null
                && "Cada jueves".equals(sheet.description()) && sheet.genres().equals(List.of("JAZZ"))));
    }

    @Test
    void duplicar_unBorradorVacioTambienSePuede() {
        Show copy = duplicate(create("Vacía"), "Copia");
        assertThat(copy.getVenueBooking()).isNull();
        assertThat(copy.getLinkedMarketplaceEventId()).isNull();
    }

    private Show duplicate(UUID id, String name) {
        return new DuplicateShowService(owned, shows, events, listings).execute(new DuplicateShowCommand(id, PROMOTER, name));
    }

    @Test
    void cancelar_apuntaElMotivoSiLoHay() {
        var service = new CancelShowService(owned, log, listings);
        service.execute(new CancelShowCommand(create("Uno"), PROMOTER, " "));
        assertThat(entries).extracting(ShowLogEntry::type).containsExactly(LogEntryType.STATUS_CHANGE);
        service.execute(new CancelShowCommand(create("Dos"), PROMOTER, "Lluvia"));
        assertThat(entries.getLast().description()).isEqualTo("Motivo de cancelación: Lluvia");
        verify(listings, never()).cancel(any(), any());
    }

    @Test
    void cancelar_cancelaTambienSuConcierto() {
        UUID id = prepared("Gira");
        setListing().execute(listing(id, 300, null));
        new CancelShowService(owned, log, listings).execute(new CancelShowCommand(id, PROMOTER, null));
        verify(listings).cancel(EVENT, PROMOTER);
    }

    @Test
    void editarYApuntar() {
        UUID id = create("Gira");
        new UpdateShowDetailsService(owned, shows).execute(new UpdateShowDetailsCommand(id, PROMOTER, "Otra", null));
        assertThat(get(id).getName()).isEqualTo("Otra");

        var service = new AddLogEntryService(owned, log);
        assertThat(service.execute(new AddLogEntryCommand(id, PROMOTER, LogEntryType.NOTE, "Marta", "Nota", null, null)).attachments()).isEmpty();
        assertThat(service.execute(new AddLogEntryCommand(id, PROMOTER, LogEntryType.NOTE, "Marta", "Nota", null, List.of("doc"))).attachments())
                .containsExactly(AssetId.of("doc"));
        assertThat(new ListShowsService(shows).execute(new ListShowsQuery(PROMOTER, null, new PageQuery(0, 20))).total()).isEqualTo(1);
    }

    @Test
    void caducarOpciones_siUnaFallaLasDemasSiguen() {
        UUID broken = hold("Falla", Duration.ofMillis(1));
        UUID expired = hold("Caducada", Duration.ofMillis(1));
        UUID current = hold("Vigente", Duration.ofHours(1));
        UUID confirmedMeanwhile = prepared("Confirmada");
        shows.expired = List.of(broken, expired, current, confirmedMeanwhile);
        shows.failing = broken;
        entries.clear();
        while (!Instant.now().isAfter(get(expired).getHoldWindow().expiresAt())) Thread.onSpinWait();

        new ExpireShowHoldsService(shows, owned, TransactionOperations.withoutTransaction()).execute();

        assertThat(get(expired).getStatus()).isEqualTo(ShowStatus.BORRADOR);
        assertThat(get(current).getStatus()).isEqualTo(ShowStatus.OPCION_HOLD);
        assertThat(entries).extracting(ShowLogEntry::actor).containsExactly(ShowLogEntry.SYSTEM);
    }

    private UUID hold(String name, Duration duration) {
        UUID id = prepared(name);
        new PlaceHoldService(owned).execute(new PlaceHoldCommand(id, PROMOTER, duration));
        return id;
    }

    private ShowApi api() {
        return new ShowApiService(shows, owned, new SettleShowService(owned));
    }

    private static class InMemoryShows implements ShowRepository {

        private final Map<ShowId, Show> saved = new LinkedHashMap<>();
        private List<UUID> expired = List.of();
        private UUID failing;

        @Override
        public Show save(Show show) {
            if (show.getId().value().equals(failing)) throw new IllegalStateException("Falla a propósito");
            saved.put(show.getId(), show);
            return show;
        }

        @Override
        public Optional<Show> findById(ShowId id) {
            return Optional.ofNullable(saved.get(id));
        }

        @Override
        public Optional<Show> findByIdAndPromoter(ShowId id, PromoterId promoterId) {
            return findById(id).filter(show -> show.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<Show> findByEventAndPromoter(UUID eventId, PromoterId promoterId) {
            return saved.values().stream().filter(show -> eventId.equals(show.getLinkedMarketplaceEventId())
                    && show.getPromoterId().equals(promoterId)).findFirst();
        }

        @Override
        public PageResult<Show> findByPromoter(PromoterId promoterId, ShowStatus status, PageQuery page) {
            List<Show> found = saved.values().stream().filter(show -> show.getPromoterId().equals(promoterId)
                    && (status == null || show.getStatus() == status)).toList();
            return new PageResult<>(found, page, found.size());
        }

        @Override
        public List<ShowId> findWithHoldExpired(Instant now) {
            return expired.stream().map(ShowId::new).toList();
        }
    }
}
