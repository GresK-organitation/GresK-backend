package com.gresk.modules.show.domain.model;

import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.modules.show.domain.model.valueobject.LogEntryType;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Una anotación de la bitácora. No se edita ni se borra: una corrección es otra anotación.
 *
 * @param actor        quién lo hizo: lo que escribió la promotora o, en los cambios de estado, su id ({@code system} si fue un job)
 * @param relatedParty con quién (una agencia, el ayuntamiento...); puede ser {@code null}
 */
public record ShowLogEntry(UUID id, ShowId showId, LogEntryType type, String actor, Instant occurredAt, String description,
                           String relatedParty, List<AssetId> attachments) {

    public static final String SYSTEM = "system";

    public ShowLogEntry {
        if (description == null || description.isBlank()) throw new InvalidShowDataException("La anotación necesita un texto.");
        attachments = attachments == null ? List.of() : List.copyOf(attachments);
    }

    public static ShowLogEntry record(ShowId showId, LogEntryType type, String actor, String description, String relatedParty,
                                      List<AssetId> attachments) {
        return new ShowLogEntry(UUID.randomUUID(), showId, type, actor, Instant.now(), description, relatedParty, attachments);
    }

    public static ShowLogEntry statusChange(ShowId showId, String actor, ShowStatus from, ShowStatus to) {
        return record(showId, LogEntryType.STATUS_CHANGE, actor, "Cambio de estado: " + from + " -> " + to, null, List.of());
    }
}
