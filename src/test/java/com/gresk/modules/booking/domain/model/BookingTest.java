package com.gresk.modules.booking.domain.model;

import com.gresk.modules.booking.domain.exception.HoldExpirationRequiredException;
import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;
import com.gresk.modules.booking.domain.exception.InvalidBookingException;
import com.gresk.modules.booking.domain.exception.InvalidBookingStatusTransitionException;
import com.gresk.modules.booking.domain.exception.MilestoneAlreadyCompletedException;
import com.gresk.modules.booking.domain.exception.MilestoneNotFoundException;
import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.Milestone;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneBlueprint;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import com.gresk.modules.booking.domain.model.valueobject.TerritorialExclusivity;
import com.gresk.modules.booking.domain.model.valueobject.Territory;
import com.gresk.modules.booking.domain.model.valueobject.VenueRef;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingTest {

    private static final Territory GIRONA = new Territory("España", "Cataluña", "Girona", null);
    private static final Instant DATE = Instant.parse("2031-05-10T20:00:00Z");

    private static Instant inDays(int days) {
        return Instant.now().plus(days, ChronoUnit.DAYS);
    }

    private static Booking hold(TerritorialExclusivity exclusivity, MilestoneBlueprint... milestones) {
        return Booking.create(PromoterId.generate(), UUID.randomUUID(), new VenueRef(null, "Sala X", GIRONA), DATE, BookingStatus.HOLD_1,
                inDays(7), List.of(milestones), exclusivity, null);
    }

    private static MilestoneBlueprint payment(int offsetDays) {
        return new MilestoneBlueprint(MilestoneType.PAYMENT, "Depósito", offsetDays);
    }

    @Test
    @DisplayName("Los hitos caen a sus días del concierto")
    void create_conHitos_calculaSusFechas() {
        Booking booking = hold(null, payment(-30), payment(2));

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HOLD_1);
        assertThat(booking.getMilestones()).extracting(Milestone::dueDate)
                .containsExactly(Instant.parse("2031-04-10T20:00:00Z"), Instant.parse("2031-05-12T20:00:00Z"));
    }

    @Test
    @DisplayName("Una opción necesita una caducidad futura y una reserva no nace confirmada")
    void create_sinCaducidadOSinSerOpcion_falla() {
        for (Instant expiry : new Instant[]{null, inDays(-1)}) {
            assertThatThrownBy(() -> create(DATE, BookingStatus.HOLD_1, expiry)).isInstanceOf(HoldExpirationRequiredException.class);
        }
        assertThatThrownBy(() -> create(DATE, BookingStatus.CONFIRMED, inDays(1))).isInstanceOf(InvalidBookingException.class);
        assertThatThrownBy(() -> create(DATE, null, inDays(1))).isInstanceOf(InvalidBookingException.class);
        assertThatThrownBy(() -> create(null, BookingStatus.HOLD_1, inDays(1))).isInstanceOf(InvalidBookingDataException.class);
    }

    private static Booking create(Instant date, BookingStatus status, Instant expiry) {
        return Booking.create(PromoterId.generate(), UUID.randomUUID(), new VenueRef(null, "Sala X", GIRONA), date, status, expiry,
                List.of(), null, null);
    }

    @Test
    void promoteToSecondHold_yConfirm_recorrenLosEstados() {
        Booking booking = hold(null);
        assertThatThrownBy(() -> booking.promoteToSecondHold(null)).isInstanceOf(HoldExpirationRequiredException.class);
        Instant expiry = inDays(14);
        booking.promoteToSecondHold(expiry);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.HOLD_2);
        assertThat(booking.getHoldExpiresAt()).isEqualTo(expiry);
        booking.confirm();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.getHoldExpiresAt()).isNull();
        assertThatThrownBy(() -> booking.promoteToSecondHold(expiry)).isInstanceOf(InvalidBookingStatusTransitionException.class);
        assertThatThrownBy(booking::expire).isInstanceOf(InvalidBookingStatusTransitionException.class);
    }

    @Test
    void canTransitionTo_soloLosPasosDelRecorrido() {
        assertThat(targets(BookingStatus.HOLD_1)).containsExactly(BookingStatus.HOLD_2, BookingStatus.CONFIRMED, BookingStatus.CANCELLED, BookingStatus.EXPIRED);
        assertThat(targets(BookingStatus.HOLD_2)).containsExactly(BookingStatus.CONFIRMED, BookingStatus.CANCELLED, BookingStatus.EXPIRED);
        assertThat(targets(BookingStatus.CONFIRMED)).containsExactly(BookingStatus.CANCELLED);
        assertThat(targets(BookingStatus.CANCELLED)).isEmpty();
        assertThat(targets(BookingStatus.EXPIRED)).isEmpty();
    }

    private static List<BookingStatus> targets(BookingStatus from) {
        return Stream.of(BookingStatus.values()).filter(from::canTransitionTo).toList();
    }

    @Test
    @DisplayName("Al cambiar de fecha se mueven la hoja de ruta y los hitos por hacer, y el motivo queda en las notas")
    void reschedule_mueveLoPendiente() {
        Booking booking = hold(null, payment(-30), payment(-14));
        booking.completeMilestone(booking.getMilestones().getFirst().id(), "Pagado");
        booking.assignDaySheet(new DaySheet(LocalDate.of(2031, 5, 10), List.of()));

        booking.reschedule(Instant.parse("2031-06-10T22:30:00Z"), "Coincide con fiestas");

        assertThat(booking.getMilestones()).extracting(Milestone::dueDate)
                .containsExactly(Instant.parse("2031-04-10T20:00:00Z"), Instant.parse("2031-05-27T22:30:00Z"));
        assertThat(booking.getDaySheet().showDate()).as("las 22:30 UTC ya son del 11 en el recinto").isEqualTo("2031-06-11");
        assertThat(booking.getNotes()).isEqualTo("Coincide con fiestas");
        assertThatThrownBy(() -> booking.reschedule(null, null)).isInstanceOf(InvalidBookingDataException.class);
    }

    @Test
    void cancel_cierraLaReserva() {
        Booking booking = hold(null);
        booking.cancel(" ");
        assertThat(booking.getNotes()).isNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThatThrownBy(() -> booking.reschedule(DATE, null)).isInstanceOf(InvalidBookingException.class);
        assertThatThrownBy(() -> booking.assignDaySheet(new DaySheet(LocalDate.EPOCH, null))).isInstanceOf(InvalidBookingException.class);
    }

    @Test
    void hasExpiredHold_soloLasOpcionesVencidas() {
        Booking booking = hold(null);
        assertThat(booking.hasExpiredHold(Instant.now())).isFalse();
        assertThat(booking.hasExpiredHold(inDays(8))).isTrue();
        booking.confirm();
        assertThat(booking.hasExpiredHold(inDays(8))).isFalse();
    }

    @Test
    @DisplayName("Un hito hecho no se repite ni se omite; uno omitido sí se puede completar")
    void hitos_completarYOmitir() {
        Booking booking = hold(null, payment(-30));
        UUID id = booking.getMilestones().getFirst().id();
        booking.skipMilestone(id, "No hace falta");
        assertThat(booking.getMilestones().getFirst().status()).isEqualTo(MilestoneStatus.SKIPPED);
        booking.completeMilestone(id, null);
        assertThat(booking.getMilestones().getFirst().completedAt()).isNotNull();
        assertThatThrownBy(() -> booking.completeMilestone(id, null)).isInstanceOf(MilestoneAlreadyCompletedException.class);
        assertThatThrownBy(() -> booking.skipMilestone(id, null)).isInstanceOf(MilestoneAlreadyCompletedException.class);
        assertThatThrownBy(() -> booking.skipMilestone(UUID.randomUUID(), null)).isInstanceOf(MilestoneNotFoundException.class);
    }

    @Test
    @DisplayName("La exclusividad vale en los dos sentidos y solo dentro de sus días y su zona")
    void conflictsWith_enAmbosSentidos() {
        TerritorialExclusivity fifteenDays = new TerritorialExclusivity(GIRONA, 15, 15);
        VenueRef girona = new VenueRef(null, "Otra", GIRONA);
        VenueRef lugo = new VenueRef(null, "Otra", new Territory("España", "Galicia", "Lugo", null));
        Instant soon = DATE.plus(10, ChronoUnit.DAYS);

        assertThat(hold(fifteenDays).conflictsWith(girona, soon, null)).as("la de la que ya existe").isTrue();
        assertThat(hold(null).conflictsWith(girona, soon, fifteenDays)).as("la de la nueva").isTrue();
        assertThat(hold(null).conflictsWith(girona, soon, null)).isFalse();
        assertThat(hold(fifteenDays).conflictsWith(girona, DATE.plus(16, ChronoUnit.DAYS), fifteenDays)).isFalse();
        assertThat(hold(fifteenDays).conflictsWith(girona, DATE.minus(16, ChronoUnit.DAYS), fifteenDays)).isFalse();
        assertThat(hold(fifteenDays).conflictsWith(lugo, soon, null)).isFalse();
    }
}
