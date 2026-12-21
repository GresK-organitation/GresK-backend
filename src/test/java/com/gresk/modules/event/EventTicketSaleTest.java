package com.gresk.modules.event;

import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ConflictException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.type;

class EventTicketSaleTest {

    private static final Instant START = Instant.parse("2026-12-31T22:59:00Z");
    private static final Instant BEFORE = START.minus(Duration.ofDays(1));

    private static Event event(EventStatus status, int available, Instant date) {
        return Event.reconstitute(EventId.generate(), "Concierto", PromoterId.of(UUID.randomUUID().toString()),
                Set.of(MusicGenre.INDIE), Price.of(18), null, new Capacity(10, available), date, null, null, null,
                List.of(), status, BEFORE, null, false, null, null, false, null, null, null, null);
    }

    private static void assertRejected(Event event, Instant now, String code) {
        assertThatThrownBy(() -> event.assertCanSellTickets(now))
                .asInstanceOf(type(ConflictException.class))
                .extracting(ConflictException::getCode).isEqualTo(code);
    }

    @Test
    @DisplayName("Se vende un concierto publicado, con plazas y que no ha empezado")
    void publicado_conPlazas_seVende() {
        assertThatCode(() -> event(EventStatus.PUBLISHED, 1, START).assertCanSellTickets(START.minusSeconds(1)))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "DRAFT, EVENT_NOT_ON_SALE",
            "CANCELLED, EVENT_NOT_ON_SALE",
            "FINISHED, EVENT_NOT_ON_SALE",
            "SOLD_OUT, TICKETS_SOLD_OUT"
    })
    @DisplayName("En cualquier otro estado no se vende, aunque queden plazas")
    void otroEstado_noSeVende(EventStatus status, String code) {
        assertRejected(event(status, 5, START), BEFORE, code);
    }

    @Test
    @DisplayName("La venta se cierra a la hora de inicio, también si está agotado")
    void empezado_noSeVende() {
        assertRejected(event(EventStatus.PUBLISHED, 5, START), START, "EVENT_ALREADY_STARTED");
        assertRejected(event(EventStatus.SOLD_OUT, 0, START), START.plusSeconds(1), "EVENT_ALREADY_STARTED");
        assertRejected(event(EventStatus.PUBLISHED, 5, null), BEFORE, "EVENT_ALREADY_STARTED");
    }

    @Test
    @DisplayName("Sin plazas libres está agotado aunque siga publicado")
    void sinPlazas_estaAgotado() {
        assertRejected(event(EventStatus.PUBLISHED, 0, START), BEFORE, "TICKETS_SOLD_OUT");
    }
}
