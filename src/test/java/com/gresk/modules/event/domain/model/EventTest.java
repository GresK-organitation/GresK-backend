package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.CapacityBelowSoldException;
import com.gresk.modules.event.domain.exception.EventDoorsClosedException;
import com.gresk.modules.event.domain.exception.IncompleteEventException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventTest {

    private static final Instant DATE = Instant.parse("2027-03-12T20:30:00Z");

    private static Event draft() {
        Event event = Event.create("Concierto", PromoterId.of(UUID.randomUUID()));
        event.changeGenres(Set.of(MusicGenre.INDIE));
        event.changePrice(new Price(BigDecimal.valueOf(18), "EUR"));
        event.changeTotalCapacity(10);
        event.reschedule(DATE);
        return event;
    }

    private static Event in(EventStatus status, int available) {
        return Event.reconstitute(EventId.generate(), PromoterId.of(UUID.randomUUID()), Instant.EPOCH, "Concierto", null, status,
                Set.of(MusicGenre.INDIE), new Price(BigDecimal.valueOf(18), "EUR"), BigDecimal.TEN, null, null, new Capacity(10, available), DATE,
                null, null, null, List.of(), EventRatingStats.empty());
    }

    @Test
    @DisplayName("El IVA de la entrada es el 10 % y se corrige aunque el concierto haya terminado")
    void changeTicketVatRate() {
        Event event = in(EventStatus.FINISHED, 0);
        assertThat(Event.create("Concierto", PromoterId.of(UUID.randomUUID())).getTicketVatRate()).isEqualByComparingTo("10");
        event.changeTicketVatRate(new BigDecimal("21"));
        assertThat(event.getTicketVatRate()).isEqualTo(new BigDecimal("21.00"));
        for (String invalid : List.of("-1", "100.01", "10.123")) {
            assertThatThrownBy(() -> event.changeTicketVatRate(new BigDecimal(invalid))).isInstanceOf(ValidationException.class);
        }
        assertThatThrownBy(() -> event.changeTicketVatRate(null)).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Un evento nace en borrador y necesita título")
    void create() {
        assertThat(Event.create("Concierto", PromoterId.of(UUID.randomUUID())).getStatus()).isEqualTo(EventStatus.DRAFT);
        assertThatThrownBy(() -> Event.create(" ", PromoterId.of(UUID.randomUUID()))).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> draft().rename(null)).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Para publicar hacen falta género, precio, aforo y fecha")
    void publish_necesitaLaFicha() {
        Event event = Event.create("Concierto", PromoterId.of(UUID.randomUUID()));
        assertThatThrownBy(event::publish).isInstanceOf(IncompleteEventException.class).hasMessageContaining("género");
        event.changeGenres(Set.of(MusicGenre.INDIE));
        assertThatThrownBy(event::publish).isInstanceOf(IncompleteEventException.class).hasMessageContaining("precio");
        event.changePrice(new Price(BigDecimal.TEN, "EUR"));
        assertThatThrownBy(event::publish).isInstanceOf(IncompleteEventException.class).hasMessageContaining("aforo");
        event.changeTotalCapacity(10);
        assertThatThrownBy(event::publish).isInstanceOf(IncompleteEventException.class).hasMessageContaining("fecha");
        event.reschedule(DATE);
        event.publish();
        assertThat(event.getStatus()).isEqualTo(EventStatus.PUBLISHED);
    }

    @ParameterizedTest
    @EnumSource(value = EventStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "DRAFT")
    @DisplayName("Solo se publica un borrador, tampoco uno agotado")
    void publish_soloBorradores(EventStatus status) {
        assertThatThrownBy(() -> in(status, 5).publish()).isInstanceOf(InvalidEventTransitionException.class);
    }

    @Test
    @DisplayName("Terminar y cancelar cierran el evento: ya no se edita ni se vuelve a cerrar")
    void cerrar() {
        Event finished = in(EventStatus.PUBLISHED, 5);
        finished.finish();
        Event cancelled = draft();
        cancelled.assertEditable();
        cancelled.cancel();
        for (Event closed : List.of(finished, cancelled)) {
            assertThatThrownBy(closed::assertEditable).isInstanceOf(InvalidEventTransitionException.class);
        }
        assertThatThrownBy(cancelled::cancel).isInstanceOf(InvalidEventTransitionException.class);
        assertThatThrownBy(() -> draft().finish()).isInstanceOf(InvalidEventTransitionException.class);
    }

    @Test
    @DisplayName("Las entradas pasan en la puerta desde 6 horas antes del concierto hasta 8 después, salvo si está cancelado")
    void assertDoorsOpen() {
        Event event = in(EventStatus.PUBLISHED, 5);
        for (Duration ok : List.of(Duration.ofHours(-6), Duration.ZERO, Duration.ofHours(8))) event.assertDoorsOpen(DATE.plus(ok));
        for (Duration wrong : List.of(Duration.ofMinutes(-361), Duration.ofMinutes(481))) {
            assertThatThrownBy(() -> event.assertDoorsOpen(DATE.plus(wrong))).isInstanceOf(EventDoorsClosedException.class);
        }
        event.cancel();
        assertThatThrownBy(() -> event.assertDoorsOpen(DATE)).isInstanceOf(EventDoorsClosedException.class);
    }

    @Test
    @DisplayName("Ampliar el aforo de un evento agotado lo devuelve a la venta; dejarlo en lo vendido lo agota")
    void changeTotalCapacity_ajustaElEstado() {
        Event event = in(EventStatus.SOLD_OUT, 0);
        event.changeTotalCapacity(12);
        assertThat(event.getStatus()).isEqualTo(EventStatus.PUBLISHED);
        assertThat(event.getCapacity()).isEqualTo(new Capacity(12, 2));

        event.changeTotalCapacity(10);
        assertThat(event.getStatus()).isEqualTo(EventStatus.SOLD_OUT);
        assertThatThrownBy(() -> event.changeTotalCapacity(9)).isInstanceOf(CapacityBelowSoldException.class);
    }

    @Test
    void capacity_plazasYPorcentaje() {
        assertThat(new Capacity(3, 1).sold()).isEqualTo(2);
        assertThat(new Capacity(3, 1).soldPercentage()).isEqualTo(67);
        assertThatThrownBy(() -> Capacity.of(0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new Capacity(5, 6)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new Capacity(5, -1)).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("El precio es positivo, con moneda, y se redondea al par más cercano")
    void price() {
        assertThat(new Price(new BigDecimal("10.125"), "EUR").amount()).isEqualTo(new BigDecimal("10.12"));
        assertThatThrownBy(() -> new Price(BigDecimal.ZERO, "EUR")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new Price(null, "EUR")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new Price(BigDecimal.ONE, " ")).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Las medias se suman y se corrigen de una en una")
    void ratings() {
        Event event = in(EventStatus.PUBLISHED, 5);
        EventScores first = new EventScores(4, 5, 4, 3, 4, 4);
        event.addRating(first);
        event.addRating(new EventScores(2, 3, 2, 1, 2, 2));
        assertThat(event.getRatingStats()).isEqualTo(new EventRatingStats(2, 3, 4, 3, 2, 3, 3));

        event.changeRating(first, new EventScores(2, 3, 2, 1, 2, 2));
        assertThat(event.getRatingStats()).isEqualTo(new EventRatingStats(2, 2, 3, 2, 1, 2, 2));
    }

    @Test
    @DisplayName("Corregir una valoración que no estaba contada la cuenta")
    void changeRating_sinContar() {
        Event event = in(EventStatus.PUBLISHED, 5);
        event.changeRating(new EventScores(1, 1, 1, 1, 1, 1), new EventScores(5, 5, 5, 5, 5, 5));
        assertThat(event.getRatingStats()).isEqualTo(new EventRatingStats(1, 5, 5, 5, 5, 5, 5));
    }
}
