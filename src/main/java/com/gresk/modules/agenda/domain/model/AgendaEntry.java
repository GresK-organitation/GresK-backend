package com.gresk.modules.agenda.domain.model;

import com.gresk.modules.agenda.domain.exception.InvalidAgendaEntryException;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Una tarea, una cita o un recordatorio de una promotora.
 *
 * <p>Una entrada con {@link RecurrenceRule} es una <b>serie</b>. Cambiar o borrar una sola de sus repeticiones crea otra entrada que la
 * sustituye: apunta a la serie con {@code seriesId} y a la repetición con {@code exceptionDate}.
 */
@Getter
public final class AgendaEntry {

    private final AgendaEntryId id;
    private final PromoterId promoterId;
    private final EntryType type;
    private final AgendaEntryId seriesId;
    private final Instant exceptionDate;
    private final Instant createdAt;
    private EntryDetails details;
    private RecurrenceRule recurrenceRule;
    private boolean completed;
    private final boolean cancelled;
    private boolean reminderSent;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private AgendaEntry(AgendaEntryId id, PromoterId promoterId, EntryType type, AgendaEntryId seriesId, Instant exceptionDate,
                        Instant createdAt, EntryDetails details, RecurrenceRule recurrenceRule, boolean completed, boolean cancelled,
                        boolean reminderSent) {
        this.id = id;
        this.promoterId = promoterId;
        this.type = type;
        this.seriesId = seriesId;
        this.exceptionDate = exceptionDate;
        this.createdAt = createdAt;
        this.details = details;
        this.recurrenceRule = recurrenceRule;
        this.completed = completed;
        this.cancelled = cancelled;
        this.reminderSent = reminderSent;
    }

    public static AgendaEntry create(PromoterId promoterId, EntryType type, EntryDetails details, RecurrenceRule recurrenceRule) {
        validate(type, details, recurrenceRule);
        return blank(promoterId, type).details(details).recurrenceRule(recurrenceRule).build();
    }

    /** Una tarea que deja otro módulo, con el id que ha elegido. */
    public static AgendaEntry task(AgendaEntryId id, PromoterId promoterId, EntryDetails details) {
        validate(EntryType.TASK, details, null);
        return blank(promoterId, EntryType.TASK).id(id).details(details).build();
    }

    /** Cambia todos los datos. Si cambia cuándo hay que avisar, se vuelve a avisar. */
    public void edit(EntryDetails changed) {
        validate(type, changed, recurrenceRule);
        if (!Objects.equals(changed.startAt(), details.startAt())
                || !Objects.equals(changed.reminderMinutesBefore(), details.reminderMinutesBefore())) {
            reminderSent = false;
        }
        details = changed;
    }

    /** Solo una tarea, y una sola vez. En una serie las completa todas. */
    public void complete() {
        if (type != EntryType.TASK) throw new InvalidAgendaEntryException("Solo se pueden completar las tareas");
        if (completed) throw new InvalidAgendaEntryException("Esta tarea ya está completada");
        completed = true;
    }

    /** Apunta que ya se avisó, salvo que mientras tanto la hayan cambiado de hora. */
    public void markReminderSent(Instant notifiedStart) {
        if (Objects.equals(details.startAt(), notifiedStart)) reminderSent = true;
    }

    public boolean isRecurring() {
        return recurrenceRule != null;
    }

    /** Las repeticiones de esta serie en el periodo, sin mirar cuáles se han cambiado o borrado. */
    public List<Instant> occurrences(AgendaPeriod period) {
        return series().occurrences(details.startAt(), period.from(), period.to());
    }

    /** La entrada que sustituye a una repetición. Sin principio propio, ocurre cuando le tocaba. */
    public AgendaEntry replaceOccurrence(Instant occurrence, EntryDetails changed) {
        requireOccurrence(occurrence);
        EntryDetails dated = changed.startAt() != null ? changed : changed.with(changed.title(), occurrence, changed.endAt());
        validate(type, dated, null);
        return blank(promoterId, type).seriesId(id).exceptionDate(occurrence).details(dated).build();
    }

    /** La entrada que borra una repetición. */
    public AgendaEntry cancelOccurrence(Instant occurrence) {
        requireOccurrence(occurrence);
        return blank(promoterId, type).seriesId(id).exceptionDate(occurrence).cancelled(true)
                .details(EntryDetails.of(details.title(), occurrence, null, false)).build();
    }

    /** Si desde ahí no queda nada antes: cambiar «esta y las siguientes» es cambiar la serie entera. */
    public boolean startsAt(Instant occurrence) {
        series();
        return occurrences(details.startAt(), occurrence).isEmpty();
    }

    /** Termina esta serie antes de esa repetición y devuelve otra que sigue desde ahí con los datos nuevos. */
    public AgendaEntry splitAt(Instant occurrence, EntryDetails changed) {
        requireOccurrence(occurrence);
        AgendaEntry rest = create(promoterId, type, changed, series().remainingFrom(details.startAt(), occurrence));
        endBefore(occurrence);
        return rest;
    }

    public void endBefore(Instant occurrence) {
        recurrenceRule = series().endingBefore(occurrence);
    }

    private List<Instant> occurrences(Instant from, Instant to) {
        return series().occurrences(details.startAt(), from, to);
    }

    /** Se compara por día: la hora de una repetición pudo guardarse con otro cambio de hora. */
    private void requireOccurrence(Instant occurrence) {
        if (occurrences(AgendaPeriod.dayOf(occurrence)).isEmpty()) {
            throw new InvalidAgendaEntryException("Esta entrada no se repite en esa fecha");
        }
    }

    private RecurrenceRule series() {
        if (recurrenceRule == null) throw new InvalidAgendaEntryException("Esta entrada no se repite");
        return recurrenceRule;
    }

    private static Reconstitution blank(PromoterId promoterId, EntryType type) {
        return reconstitute().id(AgendaEntryId.generate()).promoterId(promoterId).type(type).createdAt(Instant.now());
    }

    private static void validate(EntryType type, EntryDetails details, RecurrenceRule rule) {
        if (details.title() == null || details.title().isBlank()) throw new InvalidAgendaEntryException("Ponle un título a la entrada");
        if (details.startAt() == null && (type != EntryType.TASK || rule != null)) throw new InvalidAgendaEntryException("Indica cuándo empieza");
        if (type == EntryType.APPOINTMENT && details.endAt() != null && details.endAt().isBefore(details.startAt())) {
            throw new InvalidAgendaEntryException("La cita tiene que terminar después de empezar");
        }
    }
}
