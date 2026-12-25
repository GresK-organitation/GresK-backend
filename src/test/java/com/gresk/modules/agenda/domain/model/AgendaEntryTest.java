package com.gresk.modules.agenda.domain.model;

import com.gresk.modules.agenda.domain.exception.InvalidAgendaEntryException;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.shared.domain.id.PromoterId;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgendaEntryTest {

    private static final PromoterId PROMOTER = PromoterId.of(UUID.randomUUID());
    private static final Instant START = Instant.parse("2030-01-07T09:00:00Z");
    private static final Instant THIRD = START.plus(2, ChronoUnit.DAYS);

    private static EntryDetails details(String title, Instant start, Instant end) {
        return new EntryDetails(title, "Nota", start, end, false, "#000000", null, null, 30);
    }

    private static AgendaEntry daily(EntryType type) {
        return AgendaEntry.create(PROMOTER, type, details("Diaria", START, null),
                new RecurrenceRule(RecurrenceFrequency.DAILY, 1, 5, null, null, null));
    }

    @Test
    void create_incompleta_diceQueFalta() {
        assertInvalid(() -> AgendaEntry.create(PROMOTER, EntryType.TASK, details(" ", null, null), null), "título");
        assertInvalid(() -> AgendaEntry.create(PROMOTER, EntryType.REMINDER, details("A", null, null), null), "cuándo");
        assertInvalid(() -> AgendaEntry.create(PROMOTER, EntryType.APPOINTMENT, details("A", START, START.minusSeconds(1)), null), "terminar");
        assertInvalid(() -> AgendaEntry.create(PROMOTER, EntryType.TASK, details("A", null, null),
                new RecurrenceRule(RecurrenceFrequency.DAILY, 1, null, null, null, null)), "cuándo");
        assertThat(AgendaEntry.create(PROMOTER, EntryType.TASK, details("Sin fecha", null, null), null).isRecurring()).isFalse();
    }

    @Test
    void complete_soloTareasYUnaVez() {
        AgendaEntry task = AgendaEntry.create(PROMOTER, EntryType.TASK, details("A", START, null), null);
        task.complete();
        assertThat(task.isCompleted()).isTrue();
        assertInvalid(task::complete, "ya está");
        assertInvalid(() -> daily(EntryType.REMINDER).complete(), "tareas");
    }

    @Test
    @DisplayName("Cambiar el título no repite el recordatorio; cambiar la hora, sí")
    void edit_soloVuelveAAvisarSiCambiaCuando() {
        AgendaEntry entry = AgendaEntry.create(PROMOTER, EntryType.REMINDER, details("A", START, null), null);
        entry.markReminderSent(START.plusSeconds(1));
        assertThat(entry.isReminderSent()).as("avisado de otra hora").isFalse();
        entry.markReminderSent(START);
        entry.edit(details("B", START, null));
        assertThat(entry.isReminderSent()).isTrue();
        entry.edit(details("B", THIRD, null));
        assertThat(entry.isReminderSent()).isFalse();
    }

    @Test
    void replaceOccurrence_sinPrincipio_seQuedaDondeEstaba() {
        AgendaEntry series = daily(EntryType.TASK);
        AgendaEntry replaced = series.replaceOccurrence(THIRD, details("Otra", null, null));
        assertThat(replaced.getSeriesId()).isEqualTo(series.getId());
        assertThat(replaced.getExceptionDate()).isEqualTo(THIRD);
        assertThat(replaced.getDetails().startAt()).isEqualTo(THIRD);
        assertThat(series.cancelOccurrence(THIRD).isCancelled()).isTrue();
        assertInvalid(() -> series.cancelOccurrence(START.minus(1, ChronoUnit.DAYS)), "no se repite en esa fecha");
        assertInvalid(() -> replaced.cancelOccurrence(THIRD), "no se repite");
    }

    @Test
    void splitAt_reparteLasRepeticiones() {
        AgendaEntry series = daily(EntryType.TASK);
        assertThat(series.startsAt(START)).isTrue();
        assertThat(series.startsAt(THIRD)).isFalse();
        AgendaEntry rest = series.splitAt(THIRD, details("Nueva", THIRD, null));
        AgendaPeriod year = new AgendaPeriod(START, START.plus(300, ChronoUnit.DAYS));
        assertThat(series.occurrences(year)).hasSize(2);
        assertThat(rest.occurrences(year)).hasSize(3).first().isEqualTo(THIRD);
    }

    private static void assertInvalid(ThrowingCallable action, String text) {
        assertThatThrownBy(action).isInstanceOf(InvalidAgendaEntryException.class).hasMessageContaining(text);
    }
}
