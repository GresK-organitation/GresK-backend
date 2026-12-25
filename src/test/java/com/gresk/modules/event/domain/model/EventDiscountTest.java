package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.IncompleteEventException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.PromoterId;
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
        Event event = Event.create("Concierto", PromoterId.of(UUID.randomUUID()));
        event.changeGenres(Set.of(MusicGenre.INDIE));
        event.changePrice(euros("18"));
        event.changeTotalCapacity(100);
        event.reschedule(NOW.plus(Duration.ofDays(20)));
        return event;
    }

    private static Event onSale() {
        Event e = draft();
        e.publish();
        return e;
    }

    private static Price euros(String amount) {
        return new Price(new BigDecimal(amount), "EUR");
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
        assertThat(e.getFlashDeal().percent()).isEqualTo(37);
        assertThat(e.getFlashDeal().endsAt()).isNull();
    }

    @Test
    void discountWithDuration_goesBackToOriginalPrice() {
        Event e = onSale();
        e.setDiscount(eur("14"), null, 24, NOW);

        assertThat(e.endDiscountIfExpired(NOW.plus(Duration.ofHours(23)))).isFalse();
        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("14");
        assertThat(e.endDiscountIfExpired(NOW.plus(Duration.ofHours(24)))).isTrue();
        assertThat(e.effectivePrice().amount()).isEqualByComparingTo("18");
        assertThat(e.getFlashDeal()).isNull();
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
        assertThat(e.getFlashDeal().applied()).isFalse();

        e.publish();
        Instant opening = NOW.plus(Duration.ofDays(2));
        assertThat(e.applyDiscountIfDue(opening)).isTrue();
        assertThat(e.getFlashDeal().endsAt()).isEqualTo(opening.plus(Duration.ofHours(24)));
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
        e.changePrice(euros("12"));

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

    @Test
    void changingTheBasePrice_keepsACheaperDiscount() {
        Event exact = onSale();
        exact.setDiscount(eur("9"), null, null, NOW);
        exact.changePrice(euros("36"));
        assertThat(exact.effectivePrice()).isEqualTo(euros("9"));
        assertThat(exact.getFlashDeal().percent()).isEqualTo(75);

        Event percent = onSale();
        percent.scheduleDiscount(FlashDeal.ofPercent(50, 24 * 30));
        percent.applyDiscountIfDue(NOW);
        percent.changePrice(euros("30"));
        assertThat(percent.effectivePrice()).isEqualTo(euros("15"));
    }

    @Test
    void percentDiscount_needsPercentAndHours_inRange() {
        assertThatThrownBy(() -> FlashDeal.ofPercent(null, 24)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> FlashDeal.ofPercent(20, null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> FlashDeal.ofPercent(100, 24)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> FlashDeal.ofPercent(20, 0)).isInstanceOf(ValidationException.class);
    }

    @Test
    void withoutPriceOrWhenClosed_thereIsNoDiscount() {
        Event noPrice = Event.create("Concierto", PromoterId.of(UUID.randomUUID()));
        assertThatThrownBy(() -> noPrice.setDiscount(eur("9"), null, null, NOW)).isInstanceOf(IncompleteEventException.class);
        Event cancelled = onSale();
        cancelled.cancel();
        assertThatThrownBy(() -> cancelled.setDiscount(eur("9"), null, null, NOW)).isInstanceOf(InvalidEventTransitionException.class);
    }
}
