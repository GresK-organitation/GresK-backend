package com.gresk.modules.agenda.domain.model.valueobject;

import java.time.Instant;

/**
 * Lo que se puede editar de una entrada. Solo el título es obligatorio; según el tipo, también el principio.
 *
 * @param color                 `#RRGGBB`
 * @param reminderMinutesBefore {@code null} si no quiere recordatorio
 */
public record EntryDetails(String title, String description, Instant startAt, Instant endAt, boolean allDay, String color, String label,
                           EntityReference linkedEntity, Integer reminderMinutesBefore) {

    /** Los de una cita que solo tiene título y horario. */
    public static EntryDetails of(String title, Instant startAt, Instant endAt, boolean allDay) {
        return new EntryDetails(title, null, startAt, endAt, allDay, null, null, null, null);
    }

    /** Lo mismo con otro título y otro horario. */
    public EntryDetails with(String newTitle, Instant newStart, Instant newEnd) {
        return new EntryDetails(newTitle, description, newStart, newEnd, allDay, color, label, linkedEntity, reminderMinutesBefore);
    }
}
