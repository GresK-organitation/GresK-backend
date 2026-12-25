package com.gresk.modules.agenda.domain.model.valueobject;

import com.gresk.modules.agenda.domain.exception.InvalidAgendaDataException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecurrenceRuleTest {

    private static final Instant FAR = Instant.parse("2040-01-01T00:00:00Z");

    private static RecurrenceRule rule(RecurrenceFrequency frequency, int interval, Integer count, Instant until, Set<DayOfWeek> days, Integer monthDay) {
        return new RecurrenceRule(frequency, interval, count, until, days, monthDay);
    }

    private static List<String> all(RecurrenceRule rule, String start, String to) {
        Instant first = Instant.parse(start);
        return rule.occurrences(first, first, Instant.parse(to)).stream().map(Instant::toString).toList();
    }

    @Test
    @DisplayName("La hora de Madrid no cambia aunque cambie la hora oficial")
    void occurrences_alCambiarLaHora_sigueALaMismaHora() {
        assertThat(all(rule(RecurrenceFrequency.WEEKLY, 1, null, null, null, null), "2030-03-25T09:00:00Z", "2030-04-02T00:00:00Z"))
                .containsExactly("2030-03-25T09:00:00Z", "2030-04-01T08:00:00Z");
    }

    @Test
    @DisplayName("El día 31 vuelve a ser 31 después de un mes corto")
    void occurrences_mensualEn31_noSeQuedaEn28() {
        assertThat(all(rule(RecurrenceFrequency.MONTHLY, 1, 4, null, null, null), "2030-01-31T11:00:00Z", "2031-01-01T00:00:00Z"))
                .containsExactly("2030-01-31T11:00:00Z", "2030-02-28T11:00:00Z", "2030-03-31T10:00:00Z", "2030-04-30T10:00:00Z");
        assertThat(all(rule(RecurrenceFrequency.MONTHLY, 2, 3, null, null, 15), "2030-01-10T11:00:00Z", "2031-01-01T00:00:00Z"))
                .containsExactly("2030-01-10T11:00:00Z", "2030-03-15T11:00:00Z", "2030-05-15T10:00:00Z");
    }

    @Test
    @DisplayName("Varios días a la semana, con la primera aunque tenga segundos")
    void occurrences_porDiasDeLaSemana() {
        var rule = rule(RecurrenceFrequency.WEEKLY, 2, 4, null, Set.of(DayOfWeek.FRIDAY, DayOfWeek.MONDAY), null);
        assertThat(all(rule, "2030-01-07T09:00:30Z", "2031-01-01T00:00:00Z"))
                .containsExactly("2030-01-07T09:00:30Z", "2030-01-11T09:00:30Z", "2030-01-21T09:00:30Z", "2030-01-25T09:00:30Z");
    }

    @Test
    void occurrences_hasta_incluyeElFinal() {
        var rule = rule(RecurrenceFrequency.DAILY, 1, null, Instant.parse("2030-01-03T09:00:00Z"), null, null);
        assertThat(all(rule, "2030-01-01T09:00:00Z", "2031-01-01T00:00:00Z")).hasSize(3);
        assertThat(rule.occurrences(Instant.parse("2030-01-01T09:00:00Z"), Instant.parse("2030-01-02T00:00:00Z"), FAR)).hasSize(2);
    }

    @Test
    void remainingFrom_descuentaLoQueYaHaPasado() {
        Instant start = Instant.parse("2030-01-01T09:00:00Z");
        assertThat(rule(RecurrenceFrequency.DAILY, 1, 5, null, null, null).remainingFrom(start, start.plus(3, ChronoUnit.DAYS)).count()).isEqualTo(2);
        var endless = rule(RecurrenceFrequency.DAILY, 1, null, null, null, null);
        assertThat(endless.remainingFrom(start, FAR)).isSameAs(endless);
    }

    @Test
    void crear_conDatosImposibles_falla() {
        assertThatThrownBy(() -> rule(RecurrenceFrequency.DAILY, 0, null, null, null, null)).isInstanceOf(InvalidAgendaDataException.class);
        assertThatThrownBy(() -> rule(RecurrenceFrequency.DAILY, 1, 0, null, null, null)).isInstanceOf(InvalidAgendaDataException.class);
        assertThatThrownBy(() -> rule(RecurrenceFrequency.MONTHLY, 1, null, null, null, 32)).isInstanceOf(InvalidAgendaDataException.class);
    }

    @Test
    void periodo_enDiasDeMadrid_yComoMuchoUnAno() {
        AgendaPeriod day = AgendaPeriod.ofDays(LocalDate.parse("2030-07-01"), LocalDate.parse("2030-07-01"));
        assertThat(day).isEqualTo(new AgendaPeriod(Instant.parse("2030-06-30T22:00:00Z"), Instant.parse("2030-07-01T22:00:00Z")));
        assertThatThrownBy(() -> AgendaPeriod.ofDays(LocalDate.parse("2030-07-02"), LocalDate.parse("2030-07-01")))
                .isInstanceOf(InvalidAgendaDataException.class);
        assertThatThrownBy(() -> AgendaPeriod.ofDays(LocalDate.parse("2030-07-01"), LocalDate.parse("2032-07-01")))
                .isInstanceOf(InvalidAgendaDataException.class);
    }
}
