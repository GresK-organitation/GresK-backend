package com.gresk.modules.event.domain.model;

import com.gresk.shared.domain.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;

/**
 * Rebaja de un evento, preparada o activa.
 *
 * @param price          precio exacto; {@code null} si se calcula con el porcentaje
 * @param percent        de 1 a 99; con precio exacto es solo informativo
 * @param hoursThreshold horas antes del evento en que empieza; {@code null} = en cuanto haya venta
 * @param durationHours  cuánto dura una vez activa; {@code null} = hasta que se quite
 * @param applied        si ya está activa
 * @param endsAt         cuándo termina; {@code null} si no está activa o no tiene duración
 */
public record FlashDeal(BigDecimal price, int percent, Integer hoursThreshold, Integer durationHours, boolean applied, Instant endsAt) {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public FlashDeal {
        require(percent >= 1 && percent <= 99, "El descuento tiene que estar entre el 1 % y el 99 %");
        require(hoursThreshold == null || hoursThreshold >= 1, "El descuento tiene que empezar al menos 1 hora antes del evento");
        require(durationHours == null || durationHours >= 1, "El descuento tiene que durar al menos 1 hora");
    }

    /** Un porcentaje de rebaja en las últimas horas antes del evento. */
    public static FlashDeal ofPercent(Integer percent, Integer hoursThreshold) {
        require(percent != null && hoursThreshold != null, "Indica el porcentaje de descuento y cuántas horas antes empieza");
        return new FlashDeal(null, percent, hoursThreshold, null, false, null);
    }

    /** Un precio exacto, que tiene que ser menor que el original. */
    public static FlashDeal toPrice(BigDecimal amount, Price original, Integer hoursThreshold, Integer durationHours) {
        BigDecimal target = amount.setScale(2, RoundingMode.HALF_EVEN);
        require(target.signum() > 0 && target.compareTo(original.amount()) < 0,
                "El precio rebajado tiene que ser mayor que 0 y menor que el original");
        return new FlashDeal(target, percentOff(target, original), hoursThreshold, durationHours, false, null);
    }

    boolean isDue(Instant eventDate, Instant now) {
        return !applied && (hoursThreshold == null || !now.isBefore(eventDate.minus(Duration.ofHours(hoursThreshold))));
    }

    boolean isExpired(Instant now) {
        return applied && endsAt != null && !now.isBefore(endsAt);
    }

    boolean isCheaperThan(Price original) {
        return price == null || price.compareTo(original.amount()) < 0;
    }

    FlashDeal appliedAt(Instant now) {
        return new FlashDeal(price, percent, hoursThreshold, durationHours, true,
                durationHours != null ? now.plus(Duration.ofHours(durationHours)) : null);
    }

    FlashDeal repricedFor(Price original) {
        return price == null ? this
                : new FlashDeal(price, percentOff(price, original), hoursThreshold, durationHours, applied, endsAt);
    }

    Price priceOff(Price original) {
        BigDecimal amount = price != null ? price
                : original.amount().multiply(HUNDRED.subtract(BigDecimal.valueOf(percent))).divide(HUNDRED, 2, RoundingMode.HALF_EVEN);
        return new Price(amount, original.currency());
    }

    private static int percentOff(BigDecimal target, Price original) {
        int percent = BigDecimal.ONE.subtract(target.divide(original.amount(), 4, RoundingMode.HALF_UP))
                .movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.clamp(percent, 1, 99);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new ValidationException("INVALID_DISCOUNT", message);
    }
}
