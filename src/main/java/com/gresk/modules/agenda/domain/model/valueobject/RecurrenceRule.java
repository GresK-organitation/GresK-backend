package com.gresk.modules.agenda.domain.model.valueobject;

import com.gresk.modules.agenda.domain.exception.InvalidAgendaDataException;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Cada cuánto se repite una entrada. Sigue la hora de Madrid: una reunión de las 10:00 sigue siendo a las 10:00 cuando cambia la hora.
 *
 * @param count      cuántas veces en total; {@code null} si no tiene tope
 * @param until      último momento en que puede caer una repetición, incluido; {@code null} si no tiene
 * @param byDay      solo para {@code WEEKLY}: los días de la semana. Vacío, el del principio
 * @param byMonthDay solo para {@code MONTHLY}: el día del mes a partir de la segunda vez; en un mes más corto, el último
 */
public record RecurrenceRule(RecurrenceFrequency frequency, int interval, Integer count, Instant until, Set<DayOfWeek> byDay,
                             Integer byMonthDay) {

    public static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    public RecurrenceRule {
        Objects.requireNonNull(frequency, "frequency");
        if (interval < 1) throw new InvalidAgendaDataException("El intervalo de repetición tiene que ser al menos 1");
        if (count != null && count < 1) throw new InvalidAgendaDataException("Tiene que repetirse al menos una vez");
        if (byMonthDay != null && (byMonthDay < 1 || byMonthDay > 31)) throw new InvalidAgendaDataException("El día del mes va del 1 al 31");
        byDay = byDay == null ? Set.of() : Set.copyOf(byDay);
    }

    /** El día de Madrid en que cae: una serie no se repite dos veces el mismo. */
    public static LocalDate dayOf(Instant occurrence) {
        return occurrence.atZone(ZONE).toLocalDate();
    }

    /** Cuándo ocurre una serie que empieza en {@code start}, dentro de {@code [from, to)} y por orden. */
    public List<Instant> occurrences(Instant start, Instant from, Instant to) {
        Instant end = until != null && until.isBefore(to) ? until.plusNanos(1) : to;
        return all(start).limit(count == null ? Long.MAX_VALUE : count)
                .takeWhile(occurrence -> occurrence.isBefore(end))
                .filter(occurrence -> !occurrence.isBefore(from))
                .toList();
    }

    /** La misma regla para una serie que sigue en {@code from}: si tiene tope, descuenta lo que ya ha ocurrido. */
    public RecurrenceRule remainingFrom(Instant start, Instant from) {
        if (count == null) return this;
        int done = occurrences(start, start, from).size();
        return new RecurrenceRule(frequency, interval, Math.max(1, count - done), until, byDay, byMonthDay);
    }

    /** La misma regla, que termina justo antes de ese momento. */
    public RecurrenceRule endingBefore(Instant occurrence) {
        return new RecurrenceRule(frequency, interval, null, occurrence.minusSeconds(1), byDay, byMonthDay);
    }

    /** Todas, sin fin. Se cuenta siempre desde el principio para que un 31 no se quede en 28 después de febrero. */
    private Stream<Instant> all(Instant start) {
        ZonedDateTime first = start.atZone(ZONE);
        Stream<Long> steps = Stream.iterate(0L, step -> step + interval);
        return switch (frequency) {
            case DAILY -> steps.map(first::plusDays).map(ZonedDateTime::toInstant);
            case WEEKLY -> byDay.isEmpty()
                    ? steps.map(first::plusWeeks).map(ZonedDateTime::toInstant)
                    : steps.flatMap(week -> daysOf(first.plusWeeks(week))).map(ZonedDateTime::toInstant).filter(day -> !day.isBefore(start));
            case MONTHLY -> steps.map(months -> months == 0 || byMonthDay == null
                    ? first.plusMonths(months)
                    : onMonthDay(first.plusMonths(months))).map(ZonedDateTime::toInstant);
        };
    }

    private Stream<ZonedDateTime> daysOf(ZonedDateTime anyDayOfTheWeek) {
        ZonedDateTime monday = anyDayOfTheWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return byDay.stream().sorted().map(day -> monday.plusDays(day.getValue() - 1L));
    }

    private ZonedDateTime onMonthDay(ZonedDateTime month) {
        return month.withDayOfMonth(Math.min(byMonthDay, month.toLocalDate().lengthOfMonth()));
    }
}
