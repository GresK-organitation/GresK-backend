package com.gresk.modules.event.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.api.EventListingApi;
import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.event.api.event.EventCancelledEvent;
import com.gresk.modules.event.application.command.CreateEventCommand;
import com.gresk.modules.event.application.command.EventSheet;
import com.gresk.modules.event.application.command.SetDiscountCommand;
import com.gresk.modules.event.application.command.UpdateEventCommand;
import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.application.query.ListEventsQuery;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.model.FlashDeal;
import com.gresk.modules.event.domain.model.HeatmapDay;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueView;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.exception.ForbiddenException;
import com.gresk.shared.domain.exception.ImageStorageException;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID VENUE = UUID.randomUUID();
    private static final ArtistView HEADLINER = new ArtistView(UUID.randomUUID(), "Cabeza", "foto");
    private static final ArtistView SUPPORT = new ArtistView(UUID.randomUUID(), "Telonero", null);
    private static final FileUpload IMAGE = new FileUpload("cartel.png", "image/png", new byte[]{1});

    private final InMemoryEvents events = new InMemoryEvents();
    private final FakeImageStorage images = new FakeImageStorage();
    private final PromoterApi promoters = mock(PromoterApi.class);
    private final VenueApi venues = mock(VenueApi.class);
    private final ArtistApi artists = mock(ArtistApi.class);
    private final TransactionOperations transaction = TransactionOperations.withoutTransaction();
    private final EventLineups lineups = new EventLineups(artists);
    private final EventSheets sheets = new EventSheets(images, venues);
    private final List<Object> published = new ArrayList<>();
    private final OwnedEvents owned = new OwnedEvents(events);
    private final CreateEventService create = new CreateEventService(events, promoters, sheets, lineups, transaction);
    private final UpdateEventService update = new UpdateEventService(events, owned, promoters, sheets, lineups, transaction);
    private final PublishEventService publish = new PublishEventService(events, owned, promoters, artists, lineups);
    private final ManageDiscountService discounts = new ManageDiscountService(events, owned, lineups);
    private final EventListingApi listings = new EventListingService(create, update, publish,
            new CancelEventService(events, owned, published::add));
    private final EventApiService api = new EventApiService(events);

    @BeforeEach
    void catalogo() {
        when(venues.get(VENUE)).thenReturn(new VenueView(VENUE, "Sidecar", "Plaça Reial 7", "Barcelona", "España", 41.38, 2.17, true, true));
        when(artists.findAll(any())).thenReturn(List.of(SUPPORT, HEADLINER));
    }

    private static EventSheet sheet(FileUpload cover) {
        return new EventSheet("Mourn", "Presentan disco", List.of("INDIE", "PUNK"), new BigDecimal("18"), null, 100,
                Instant.now().plus(Duration.ofDays(1)), VENUE, List.of(HEADLINER.id(), SUPPORT.id()), cover);
    }

    private static EventSheet onlyCapacity(int total, FileUpload cover) {
        return new EventSheet(null, null, null, null, null, total, null, null, null, cover);
    }

    private Event created() {
        return create.execute(new CreateEventCommand(PROMOTER, sheet(null), null, null)).event();
    }

    private Event published() {
        return publish.execute(created().getId().value(), PROMOTER).event();
    }

    @Test
    @DisplayName("Crear guarda la ficha con la foto fija de la sala, el cartel en orden y la rebaja preparada")
    void crear() {
        EventDetails details = create.execute(new CreateEventCommand(PROMOTER, sheet(IMAGE), Instant.EPOCH,
                new CreateEventCommand.FlashDealCommand(48, 20)));

        Event event = events.only();
        assertThat(event.getStatus()).isEqualTo(EventStatus.DRAFT);
        assertThat(event.getPrice()).isEqualTo(new Price(new BigDecimal("18"), "EUR"));
        assertThat(event.getVenue().street()).isEqualTo("Plaça Reial 7");
        assertThat(event.getRevealAt()).isEqualTo(Instant.EPOCH);
        assertThat(event.getFlashDeal().percent()).isEqualTo(20);
        assertThat(images.stored()).containsExactly(event.getCoverImage().value());
        assertThat(details.artists()).containsExactly(HEADLINER, SUPPORT);
    }

    @Test
    @DisplayName("Solo su promotora cambia el IVA de la entrada, y los demás módulos lo ven")
    void ivaDeLaEntrada() {
        ChangeTicketVatRateService changeVat = new ChangeTicketVatRateService(events, owned, lineups);
        UUID id = created().getId().value();
        changeVat.execute(id, PROMOTER, new BigDecimal("21"));
        assertThat(api.get(id).ticketVatRate()).isEqualByComparingTo("21");
        assertThatThrownBy(() -> changeVat.execute(id, OTHER, BigDecimal.TEN)).isInstanceOf(EventNotFoundException.class);
    }

    @Test
    @DisplayName("Una promotora sin aprobar no crea eventos ni sube imágenes")
    void crear_sinAprobar() {
        doThrow(new ForbiddenException("PROMOTER_NOT_ACTIVE", "Sin aprobar")).when(promoters).requireActive(PROMOTER);

        assertThatThrownBy(() -> create.execute(new CreateEventCommand(PROMOTER, sheet(IMAGE), null, null)))
                .isInstanceOf(ForbiddenException.class);
        assertThat(events.count()).isZero();
        assertThat(images.uploads()).isZero();
    }

    @Test
    @DisplayName("Si guardar falla, la portada subida se borra; si falla el almacén, el evento se guarda sin ella")
    void portada() {
        events.failOnSave = true;
        assertThatThrownBy(() -> create.execute(new CreateEventCommand(PROMOTER, sheet(IMAGE), null, null)))
                .isInstanceOf(IllegalStateException.class);
        assertThat(images.uploads()).isEqualTo(1);
        assertThat(images.stored()).isEmpty();
        events.failOnSave = false;

        ImageStoragePort broken = mock(ImageStoragePort.class);
        when(broken.uploadThen(any(), any(), any())).thenThrow(new ImageStorageException("Caído", null));
        new CreateEventService(events, promoters, new EventSheets(broken, venues), lineups, transaction)
                .execute(new CreateEventCommand(PROMOTER, sheet(IMAGE), null, null));
        assertThat(events.only().getCoverImage()).isNull();
    }

    @Test
    @DisplayName("Editar solo cambia lo que se envía")
    void editar() {
        Event event = created();
        update.execute(new UpdateEventCommand(event.getId().value(), PROMOTER, onlyCapacity(150, null)));

        assertThat(event.getCapacity().total()).isEqualTo(150);
        assertThat(event.getTitle()).isEqualTo("Mourn");
        assertThat(event.getArtistIds()).containsExactly(HEADLINER.id(), SUPPORT.id());
        assertThat(event.getVenue().venueName()).isEqualTo("Sidecar");
    }

    @Test
    @DisplayName("El evento de otra promotora no existe para quien pregunta, y no se sube nada")
    void ajeno() {
        UUID id = created().getId().value();
        SetDiscountCommand discount = new SetDiscountCommand(id, OTHER, BigDecimal.ONE, null, null);

        assertThatThrownBy(() -> update.execute(new UpdateEventCommand(id, OTHER, onlyCapacity(1, IMAGE))))
                .isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> publish.execute(id, OTHER)).isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> discounts.execute(discount)).isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> discounts.execute(id, OTHER)).isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> api.getOwned(id, OTHER)).isInstanceOf(EventNotFoundException.class);
        assertThat(images.uploads()).isZero();
    }

    @Test
    @DisplayName("Publicar suma un concierto a cada artista una sola vez")
    void publicar() {
        Event event = published();

        assertThat(event.getStatus()).isEqualTo(EventStatus.PUBLISHED);
        assertThatThrownBy(() -> publish.execute(event.getId().value(), PROMOTER)).isInstanceOf(InvalidEventTransitionException.class);
        verify(artists, times(1)).countEvent(List.of(HEADLINER.id(), SUPPORT.id()));
    }

    @Test
    @DisplayName("Cancelar avisa una sola vez, y solo lo hace su promotora")
    void cancelar() {
        Event event = published();
        UUID id = event.getId().value();

        assertThatThrownBy(() -> listings.cancel(id, OTHER)).isInstanceOf(EventNotFoundException.class);
        listings.cancel(id, PROMOTER);
        listings.cancel(id, PROMOTER);

        assertThat(event.getStatus()).isEqualTo(EventStatus.CANCELLED);
        assertThat(published).containsExactly(new EventCancelledEvent(id, PROMOTER));
    }

    @Test
    @DisplayName("A las 8 horas de empezar el concierto se da por terminado; si uno falla, los demás siguen")
    void terminarLosPasados() {
        FinishPastEventsService finish = new FinishPastEventsService(events, transaction);
        Event running = published();
        running.reschedule(Instant.now().minus(Duration.ofHours(7)));
        Event over = published();
        over.reschedule(Instant.now().minus(Duration.ofHours(9)));
        Event draft = created();
        draft.reschedule(Instant.now().minus(Duration.ofHours(9)));

        events.failOnSave = true;
        assertThatCode(finish::execute).doesNotThrowAnyException();
        events.failOnSave = false;
        finish.execute();

        assertThat(List.of(running, over, draft)).extracting(Event::getStatus)
                .containsExactly(EventStatus.PUBLISHED, EventStatus.FINISHED, EventStatus.DRAFT);
        listings.cancel(over.getId().value(), PROMOTER);   // al final no se hizo
        assertThat(over.getStatus()).isEqualTo(EventStatus.CANCELLED);
    }

    @Test
    void rebajar_yQuitarLaRebaja() {
        UUID id = published().getId().value();

        discounts.execute(new SetDiscountCommand(id, PROMOTER, new BigDecimal("9"), null, null));
        assertThat(events.only().effectivePrice().amount()).isEqualByComparingTo("9");
        discounts.execute(id, PROMOTER);
        assertThat(events.only().effectivePrice().amount()).isEqualByComparingTo("18");
    }

    @Test
    @DisplayName("El job activa la rebaja a la que le toca y termina la caducada; un fallo no para a los demás")
    void jobDeRebajas() {
        ApplyFlashDealsService job = new ApplyFlashDealsService(events, transaction);
        Event due = published();
        due.scheduleDiscount(FlashDeal.ofPercent(50, 48));

        events.failOnSave = true;
        assertThatCode(job::execute).doesNotThrowAnyException();
        events.failOnSave = false;
        due.scheduleDiscount(FlashDeal.ofPercent(50, 48));
        job.execute();
        assertThat(due.effectivePrice().amount()).isEqualByComparingTo("9");

        due.endDiscount();
        due.setDiscount(new BigDecimal("5"), null, 1, Instant.now().minus(Duration.ofHours(2)));
        job.execute();
        assertThat(due.getFlashDeal()).isNull();
    }

    @Test
    @DisplayName("Un borrador solo lo ve su promotora")
    void ficha() {
        GetEventService getEvent = new GetEventService(events, lineups);
        Event draft = created();
        UUID id = draft.getId().value();

        assertThat(getEvent.execute(new GetEventQuery(id, PROMOTER)).event()).isSameAs(draft);
        assertThatThrownBy(() -> getEvent.execute(new GetEventQuery(id, null))).isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> getEvent.execute(new GetEventQuery(id, OTHER))).isInstanceOf(EventNotFoundException.class);
        publish.execute(id, PROMOTER);
        assertThat(getEvent.execute(new GetEventQuery(id, null)).event()).isSameAs(draft);
    }

    @Test
    @DisplayName("El buscador solo mira publicados y resuelve los nombres de artista antes")
    void buscar() {
        ListEventsService list = new ListEventsService(events, artists, lineups);
        when(artists.findIdsByName("mourn", 1000)).thenReturn(Set.of(HEADLINER.id()));
        created();
        Event onSale = published();

        PageResult<EventDetails> page = list.execute(new ListEventsQuery("INDIE", null, null, null, null, null, " ", " mourn ",
                PageQuery.of(0, 20)));
        assertThat(page.content()).extracting(EventDetails::event).containsExactly(onSale);
        assertThat(events.lastFilter.text()).isEqualTo("mourn");
        assertThat(events.lastFilter.textArtistIds()).containsExactly(HEADLINER.id());
        assertThat(events.lastFilter.artistIds()).isNull();
        assertThatThrownBy(() -> list.execute(new ListEventsQuery("NADA", null, null, null, null, null, null, null, PageQuery.of(0, 20))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void ultimaHoraYCalendario() {
        created();
        Event event = published();
        assertThat(new GetLastMinuteEventsService(events, lineups).execute(PageQuery.of(0, 20)).content())
                .extracting(EventDetails::event).containsExactly(event);

        event.reschedule(Instant.parse("2027-02-10T20:00:00Z"));
        List<HeatmapDay> days = new GetHeatmapService(events).execute(new HeatmapQuery(PROMOTER, YearMonth.of(2027, 2)));
        assertThat(days).hasSize(28);
        assertThat(days.get(9)).isEqualTo(new HeatmapDay(LocalDate.of(2027, 2, 10), 1, 0));
        assertThat(days.get(10).eventCount()).isZero();
        assertThat(new GetCalendarEventsService(events).execute(new CalendarEventsQuery(PROMOTER,
                Instant.parse("2027-02-10T00:00:00Z"), Instant.parse("2027-02-11T00:00:00Z")))).containsExactly(event);
    }

    @Test
    @DisplayName("Show crea, edita y publica la ficha por la api")
    void fichaDesdeShow() {
        EventListingApi.EventListing listing = new EventListingApi.EventListing(PROMOTER, "Mourn", null, List.of("INDIE"),
                BigDecimal.TEN, "EUR", 50, Instant.now().plus(Duration.ofDays(3)), VENUE, List.of(HEADLINER.id()), null);
        UUID id = listings.create(listing);
        listings.update(id, listing);
        listings.publish(id, PROMOTER);

        EventView view = api.getOwned(id, PROMOTER);
        assertThat(view.status()).isEqualTo(EventView.Status.PUBLISHED);
        assertThat(view.venueName()).isEqualTo("Sidecar");
        assertThat(view.price()).isEqualByComparingTo("10");
    }

    @Test
    void api_consultas() {
        Event event = published();
        UUID id = event.getId().value();
        Instant now = Instant.now();

        assertThat(api.find(UUID.randomUUID())).isEmpty();
        assertThatThrownBy(() -> api.get(UUID.randomUUID())).isInstanceOf(EventNotFoundException.class);
        assertThat(api.exists(id)).isTrue();
        assertThat(api.findAll(List.of(id, id, UUID.randomUUID()))).containsOnlyKeys(id);
        assertThat(api.findByPromoter(PROMOTER, now, now.plus(Duration.ofDays(2)))).hasSize(1);
        assertThat(api.findUpcoming(null, Set.of(), 5)).isEmpty();
        assertThat(api.findUpcoming(null, Set.of(MusicGenre.PUNK), 5)).singleElement()
                .satisfies(view -> assertThat(view.price()).isEqualByComparingTo("18"));
        assertThat(api.findArtistsPlaying(List.of(), "Barcelona", now, now)).isEmpty();
        assertThat(api.findNextOfArtist(HEADLINER.id())).isPresent();
        assertThat(api.findPastOfArtist(HEADLINER.id(), 5)).hasSize(1);
        assertThat(api.findFinishedOfArtist(HEADLINER.id(), 5)).isEmpty();
    }

    @Test
    void api_ventaYValoraciones() {
        EventTicketingService ticketing = new EventTicketingService(events);
        EventRatingService ratings = new EventRatingService(events);
        Event event = published();
        UUID id = event.getId().value();
        EventRatingApi.Scores four = new EventRatingApi.Scores(4, 4, 4, 4, 4, 4);

        assertThat(ticketing.reserveSeat(id).price()).isEqualByComparingTo("18");
        assertThat(ticketing.isOwnedBy(id, PROMOTER)).isTrue();
        assertThat(ticketing.isOwnedBy(id, OTHER)).isFalse();
        assertThatThrownBy(() -> ticketing.reserveSeat(UUID.randomUUID())).isInstanceOf(EventNotFoundException.class);

        ratings.addRating(id, four);
        ratings.changeRating(id, four, new EventRatingApi.Scores(2, 2, 2, 2, 2, 2));
        assertThat(api.get(id).ratings().overall()).isEqualTo(2);
        assertThatThrownBy(() -> ratings.addRating(UUID.randomUUID(), four)).isInstanceOf(EventNotFoundException.class);
    }
}
