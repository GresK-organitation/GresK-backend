package com.gresk.modules.event;

import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.MusicGenre;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventDiscountTest {

    private static final Instant NOW = Instant.parse("2026-12-15T12:00:00Z");

    private static Event draft() {
        return Event.create("Concierto", PromoterId.of(UUID.randomUUID().toString()))
                .withGenres(Set.of(MusicGenre.INDIE))
                .withPrice(Price.of(18))
                .withCapacity(Capacity.of(100))
                .withEventDate(NOW.plus(Duration.ofDays(20)));
    }

    private static Event onSale() {
        Event e = draft();
        e.publish();
        return e;
    }

    private static BigDecimal eur(String amount) {
        return new BigDecimal(amount);
    }

    @Test
    void immediateDiscount_appliesAtOnce_farFromTheEvent() {
        Event e = onSale();
        e.setDiscount(eur("11.34"), null, null, NOW);

        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("11.34");
        assertThat(e.getPrice().amount()).isEqualByComparingTo("18");
        assertThat(e.getFlashDealDiscountPercent()).isEqualTo(37);
        assertThat(e.getFlashDealEndsAt()).isNull();
    }

    @Test
    void discountWithDuration_goesBackToOriginalPrice() {
        Event e = onSale();
        e.setDiscount(eur("14"), null, 24, NOW);

        assertThat(e.endDiscountIfExpired(NOW.plus(Duration.ofHours(23)))).isFalse();
        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("14");
        assertThat(e.endDiscountIfExpired(NOW.plus(Duration.ofHours(24)))).isTrue();
        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("18");
        assertThat(e.isFlashDealEnabled()).isFalse();
    }

    @Test
    void scheduledDiscount_waitsForItsWindow() {
        Event e = onSale();
        e.setDiscount(eur("9"), 48, null, NOW);
        Instant start = e.getEventDate().minus(Duration.ofHours(48));

        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("18");
        assertThat(e.applyDiscountIfDue(start.minusSeconds(1))).isFalse();
        assertThat(e.applyDiscountIfDue(start)).isTrue();
        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("9");
    }

    @Test
    void schedulingReplacesTheActiveDiscount() {
        Event e = onSale();
        e.setDiscount(eur("9"), null, null, NOW);
        e.setDiscount(eur("12"), 24, null, NOW);

        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("18");
    }

    @Test
    void draftKeepsTheDiscountReadyUntilSalesOpen() {
        Event e = draft();
        e.setDiscount(eur("13"), null, 24, NOW);
        assertThat(e.isFlashDealApplied()).isFalse();

        e.publish();
        Instant opening = NOW.plus(Duration.ofDays(2));
        assertThat(e.applyDiscountIfDue(opening)).isTrue();
        assertThat(e.getFlashDealEndsAt()).isEqualTo(opening.plus(Duration.ofHours(24)));
    }

    @Test
    void endDiscount_restoresTheOriginalPrice() {
        Event e = onSale();
        e.setDiscount(eur("9"), null, null, NOW);
        e.endDiscount();

        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("18");
    }

    @Test
    void changingTheBasePriceBelowTheDiscount_dropsTheDiscount() {
        Event e = onSale();
        e.setDiscount(eur("14"), null, null, NOW);
        e.withPrice(Price.of(12));

        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("12");
    }

    @Test
    void rejectsPricesOutOfRange_andEventsAlreadyStarted() {
        Event e = onSale();
        assertThatThrownBy(() -> e.setDiscount(eur("18"), null, null, NOW)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> e.setDiscount(eur("0.001"), null, null, NOW)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> e.setDiscount(eur("9"), null, null, e.getEventDate()))
                .isInstanceOf(InvalidEventTransitionException.class);
    }
}
