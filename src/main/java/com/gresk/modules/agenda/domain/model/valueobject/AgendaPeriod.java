package com.gresk.modules.agenda.domain.model.valueobject;

import com.gresk.modules.agenda.domain.exception.InvalidAgendaDataException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Un trozo de agenda.
 *
 * @param to excluido
 */
public record AgendaPeriod(Instant from, Instant to) {

    private static final long MAX_DAYS = 400;

    public AgendaPeriod {
        if (!from.isBefore(to)) throw new InvalidAgendaDataException("La fecha final no puede ser anterior a la inicial");
        if (Duration.between(from, to).toDays() > MAX_DAYS) throw new InvalidAgendaDataException("Pide como mucho un año de agenda");
    }

    /** El día entero de Madrid en que cae. */
    public static AgendaPeriod dayOf(Instant moment) {
        LocalDate day = RecurrenceRule.dayOf(moment);
        return ofDays(day, day);
    }

    /** Días enteros de Madrid, los dos incluidos. */
    public static AgendaPeriod ofDays(LocalDate first, LocalDate last) {
        return new AgendaPeriod(first.atStartOfDay(RecurrenceRule.ZONE).toInstant(), last.plusDays(1).atStartOfDay(RecurrenceRule.ZONE).toInstant());
    }
}
