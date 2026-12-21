package com.gresk.modules.event;

import com.gresk.modules.event.domain.exception.EventNotPublishedException;
import com.gresk.modules.event.domain.exception.EventSoldOutException;
import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.MusicGenre;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventOnSaleTest {

    private static final Instant START = Instant.parse("2026-12-31T22:59:00Z");

    private static Event draft(int capacity) {
        return Event.create("Concierto", PromoterId.of(UUID.randomUUID().toString()))
                .withGenres(Set.of(MusicGenre.INDIE))
                .withPrice(Price.of(18))
                .withCapacity(Capacity.of(capacity))
                .withEventDate(START);
    }

    private static Event onSale(int capacity) {
        Event e = draft(capacity);
        e.publish();
        return e;
    }

    @Test
    void seVendeHastaQueTerminaElConcierto() {
        Event e = onSale(10);
        assertThatCode(() -> e.ensureOnSale(START.minus(Duration.ofDays(1)))).doesNotThrowAnyException();
        assertThatCode(() -> e.ensureOnSale(START.plus(Duration.ofHours(1)))).doesNotThrowAnyException();
        assertThatThrownBy(() -> e.ensureOnSale(START.plus(Duration.ofHours(9))))
                .isInstanceOf(EventNotPublishedException.class).hasMessageContaining("terminado");
    }

    @Test
    void noSeVendeEnBorradorTerminadoCanceladoNiAgotado() {
        Instant before = START.minus(Duration.ofDays(1));

        assertThatThrownBy(() -> draft(10).ensureOnSale(before)).isInstanceOf(EventNotPublishedException.class);

        Event finished = onSale(10);
        finished.finish();
        assertThatThrownBy(() -> finished.ensureOnSale(before)).isInstanceOf(EventNotPublishedException.class);

        Event cancelled = onSale(10);
        cancelled.cancel();
        assertThatThrownBy(() -> cancelled.ensureOnSale(before))
                .isInstanceOf(EventNotPublishedException.class).hasMessageContaining("cancelado");

        Event soldOut = onSale(1);
        soldOut.decrementCapacity();
        assertThatThrownBy(() -> soldOut.ensureOnSale(before)).isInstanceOf(EventSoldOutException.class);
    }
}
