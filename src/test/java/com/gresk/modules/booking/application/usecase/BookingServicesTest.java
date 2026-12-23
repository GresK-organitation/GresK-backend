package com.gresk.modules.booking.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.booking.api.BookingView;
import com.gresk.modules.booking.application.command.CancelBookingCommand;
import com.gresk.modules.booking.application.command.CompleteMilestoneCommand;
import com.gresk.modules.booking.application.command.CreateHoldCommand;
import com.gresk.modules.booking.application.command.PromoteHoldCommand;
import com.gresk.modules.booking.application.command.RescheduleBookingCommand;
import com.gresk.modules.booking.application.command.SkipMilestoneCommand;
import com.gresk.modules.booking.application.command.UpdateDaySheetCommand;
import com.gresk.modules.booking.application.dto.BookingDetails;
import com.gresk.modules.booking.application.dto.VenueSchedule;
import com.gresk.modules.booking.application.query.ArtistTimelineQuery;
import com.gresk.modules.booking.application.query.CheckExclusivityQuery;
import com.gresk.modules.booking.application.query.ListBookingsQuery;
import com.gresk.modules.booking.application.query.VenueGanttQuery;
import com.gresk.modules.booking.domain.exception.BookingNotFoundException;
import com.gresk.modules.booking.domain.exception.InvalidBookingException;
import com.gresk.modules.booking.domain.exception.TerritorialExclusivityConflictException;
import com.gresk.modules.booking.domain.model.Booking;
import com.gresk.modules.booking.domain.model.BookingId;
import com.gresk.modules.booking.domain.model.BookingStatus;
import com.gresk.modules.booking.domain.model.valueobject.DateRange;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetEntry;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.modules.booking.domain.port.out.BookingRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final Territory GIRONA = new Territory("España", null, "Girona", null);
    private static final VenueRef VENUE = new VenueRef(null, "Sala X", GIRONA);
    private static final Instant DATE = Instant.parse("2031-05-10T20:00:00Z");

    private final BookingRepository repository = mock(BookingRepository.class);
    private final ArtistApi artists = mock(ArtistApi.class);
    private final OwnedBookings owned = new OwnedBookings(repository, artists);

    @BeforeEach
    void setUp() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(artists.findAll(any())).thenReturn(List.of(new ArtistView(ARTIST, "Rosalía", null)));
    }

    private Booking stored(VenueRef venue, Instant date, TerritorialExclusivity exclusivity) {
        Booking booking = Booking.create(PromoterId.of(PROMOTER), ARTIST, venue, date, BookingStatus.HOLD_1,
                Instant.now().plus(5, ChronoUnit.DAYS), List.of(new MilestoneBlueprint(MilestoneType.PAYMENT, "Pago", -5)), exclusivity, null);
        when(repository.findByIdAndPromoter(booking.getId(), PromoterId.of(PROMOTER))).thenReturn(Optional.of(booking));
        when(repository.findById(booking.getId())).thenReturn(Optional.of(booking));
        return booking;
    }

    private CreateHoldCommand create(boolean force) {
        return new CreateHoldCommand(PROMOTER, ARTIST, VENUE, DATE.plus(3, ChronoUnit.DAYS), BookingStatus.HOLD_1,
                Instant.now().plus(5, ChronoUnit.DAYS), List.of(), null, null, force);
    }

    @Test
    @DisplayName("La exclusividad de una reserva que ya existe avisa aunque la nueva no pida ninguna")
    void createHold_chocaConOtra_falla() {
        Booking existing = stored(VENUE, DATE, new TerritorialExclusivity(GIRONA, 15, 15));
        when(repository.findActiveByArtist(ARTIST, PromoterId.of(PROMOTER))).thenReturn(List.of(existing));
        var service = new CreateHoldService(repository, owned, new CheckExclusivityService(repository), artists);

        assertThatThrownBy(() -> service.execute(create(false))).isInstanceOfSatisfying(TerritorialExclusivityConflictException.class,
                e -> assertThat(e.getDetails()).containsEntry("conflictingBookingIds", List.of(existing.getId().value())));
        verify(repository, never()).save(any());

        assertThat(service.execute(create(true)).artistName()).isEqualTo("Rosalía");
    }

    @Test
    void createHold_conArtistaAjeno_noGuarda() {
        doThrow(new BookingNotFoundException(ARTIST)).when(artists).requireOwned(ARTIST, PROMOTER);
        var service = new CreateHoldService(repository, owned, new CheckExclusivityService(repository), artists);
        assertThatThrownBy(() -> service.execute(create(true))).isInstanceOf(BookingNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void checkExclusivity_noSeComparaConsigoMisma() {
        Booking existing = stored(VENUE, DATE, null);
        when(repository.findActiveByArtist(ARTIST, PromoterId.of(PROMOTER))).thenReturn(List.of(existing));
        var service = new CheckExclusivityService(repository);
        var exclusivity = new TerritorialExclusivity(GIRONA, 1, 1);

        assertThat(service.execute(new CheckExclusivityQuery(PROMOTER, ARTIST, VENUE, DATE, exclusivity, null))).containsExactly(existing);
        assertThat(service.execute(new CheckExclusivityQuery(PROMOTER, ARTIST, VENUE, DATE, exclusivity, existing.getId().value()))).isEmpty();
    }

    @Test
    void cambiosDeEstado_guardanLaReserva() {
        Booking booking = stored(VENUE, DATE, null);
        UUID id = booking.getId().value();
        var promote = new PromoteHoldService(owned);
        assertThatThrownBy(() -> promote.execute(new PromoteHoldCommand(id, PROMOTER, BookingStatus.CANCELLED, null)))
                .isInstanceOf(InvalidBookingException.class);
        promote.execute(new PromoteHoldCommand(id, PROMOTER, BookingStatus.HOLD_2, Instant.now().plusSeconds(60)));
        promote.execute(new PromoteHoldCommand(id, PROMOTER, BookingStatus.CONFIRMED, null));
        new RescheduleBookingService(owned).execute(new RescheduleBookingCommand(id, PROMOTER, DATE.plusSeconds(60), null));
        new UpdateDaySheetService(owned).execute(new UpdateDaySheetCommand(id, PROMOTER, new DaySheet(LocalDate.EPOCH, null)));
        UUID milestone = booking.getMilestones().getFirst().id();
        new SkipMilestoneService(owned).execute(new SkipMilestoneCommand(id, milestone, PROMOTER, null));
        new CompleteMilestoneService(owned).execute(new CompleteMilestoneCommand(id, milestone, PROMOTER, null));
        BookingDetails cancelled = new CancelBookingService(owned).execute(new CancelBookingCommand(id, PROMOTER, "Lluvia"));

        assertThat(cancelled.booking().getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelled.booking().getEventDate()).isEqualTo(DATE.plusSeconds(60));
        verify(repository, times(7)).save(booking);
        assertThatThrownBy(() -> new GetBookingService(owned).execute(id, UUID.randomUUID())).isInstanceOf(BookingNotFoundException.class);
    }

    @Test
    @DisplayName("El gantt junta las fechas de una sala, tenga ficha o no")
    void venueGantt_agrupaPorSala() {
        UUID venueId = UUID.randomUUID();
        var range = new DateRange(DATE.minusSeconds(1), DATE.plusSeconds(1));
        List<Booking> found = List.of(
                stored(VENUE, DATE, null), stored(new VenueRef(venueId, "Apolo", GIRONA), DATE, null), stored(VENUE, DATE, null),
                stored(new VenueRef(null, "Sala X", new Territory("España", null, "Lugo", null)), DATE, null));
        when(repository.findByVenue(PromoterId.of(PROMOTER), null, range)).thenReturn(found);

        List<VenueSchedule> schedules = new GetVenueGanttService(repository, owned).execute(new VenueGanttQuery(PROMOTER, range, null));

        assertThat(schedules).extracting(VenueSchedule::venueName).containsExactly("Sala X", "Apolo", "Sala X");
        assertThat(schedules).extracting(schedule -> schedule.bookings().size()).containsExactly(2, 1, 1);
        verify(artists, times(1)).findAll(any());
    }

    @Test
    void listados_devuelvenLoDelRepositorio() {
        Booking booking = stored(VENUE, DATE, null);
        PromoterId promoter = PromoterId.of(PROMOTER);
        var range = new DateRange(DATE, DATE);
        var page = PageQuery.of(0, 20);
        when(repository.findPage(promoter, range, null, page)).thenReturn(new PageResult<>(List.of(booking), page, 1));
        when(repository.findByArtist(promoter, ARTIST, range)).thenReturn(List.of(booking));

        assertThat(new ListBookingsService(repository, owned).execute(new ListBookingsQuery(PROMOTER, range, null, page)).total()).isEqualTo(1);
        assertThat(new GetArtistTimelineService(repository).execute(new ArtistTimelineQuery(PROMOTER, ARTIST, range))).containsExactly(booking);
    }

    @Test
    @DisplayName("Si una opción no se puede caducar, las demás sí")
    void expireHolds_unFalloNoParaElResto() {
        Booking broken = mock(Booking.class);
        BookingId brokenId = BookingId.generate();
        when(repository.findById(brokenId)).thenReturn(Optional.of(broken));
        when(broken.hasExpiredHold(any())).thenThrow(new IllegalStateException("roto"));
        Booking expired = mock(Booking.class);
        BookingId expiredId = BookingId.generate();
        when(repository.findById(expiredId)).thenReturn(Optional.of(expired));
        when(expired.hasExpiredHold(any())).thenReturn(true);
        Booking confirmedMeanwhile = stored(VENUE, DATE, null);
        confirmedMeanwhile.confirm();
        when(repository.findWithHoldExpired(any())).thenReturn(List.of(brokenId, expiredId, confirmedMeanwhile.getId()));

        new ExpireBookingHoldsService(repository, TransactionOperations.withoutTransaction()).execute();

        verify(expired).expire();
        verify(repository).save(expired);
        verify(repository, never()).save(confirmedMeanwhile);
    }

    @Test
    void bookingApi_daLaHojaDeRuta() {
        Booking withSheet = stored(VENUE, DATE, null);
        withSheet.assignDaySheet(new DaySheet(LocalDate.EPOCH, List.of(new DaySheetEntry(LocalTime.NOON, DaySheetItemType.CATERING, "Comida", "Vegana"))));
        Booking without = stored(VENUE, DATE, null);
        List<UUID> ids = List.of(withSheet.getId().value(), without.getId().value());
        when(repository.findAllByPromoter(ids, PromoterId.of(PROMOTER))).thenReturn(List.of(withSheet, without));
        var api = new BookingApiService(repository);

        List<BookingView> views = api.findAll(ids, PROMOTER);

        assertThat(views.getFirst().daySheet()).containsExactly(new BookingView.DaySheetLine(LocalTime.NOON, "CATERING", "Comida", "Vegana"));
        assertThat(views.getLast().daySheet()).isEmpty();
        assertThat(views.getLast().venueCity()).isEqualTo("Girona");
        assertThat(api.findAll(List.of(), PROMOTER)).isEmpty();
    }
}
