package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.domain.exception.InvalidPeriodException;

import java.time.Instant;

/**
 * De cuándo a cuándo mira una clasificación; {@code to} queda fuera, para que dos periodos seguidos no cuenten lo mismo dos veces.
 *
 * <p>Las dos fechas se redondean hacia atrás a tramos de cinco minutos, lo que dura la caché: quien pregunta por «los últimos 30 días»
 * manda la hora exacta, y sin redondear cada petición sería distinta y la caché no serviría nunca.
 */
public record Period(Instant from, Instant to) {

    private static final long STEP_SECONDS = 300;

    public Period {
        from = round(from);
        to = round(to);
        if (!from.isBefore(to)) throw new InvalidPeriodException();
    }

    private static Instant round(Instant instant) {
        return Instant.ofEpochSecond(Math.floorDiv(instant.getEpochSecond(), STEP_SECONDS) * STEP_SECONDS);
    }
}
