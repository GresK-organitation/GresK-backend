package com.gresk.modules.agenda.domain.model;

import com.gresk.modules.agenda.domain.model.valueobject.ExternalEvent;

import java.time.Instant;
import java.util.Objects;

/**
 * Qué evento del calendario externo es cada entrada de la agenda.
 *
 * @param externalVersion la última que hemos visto: si vuelve igual, no hay nada que traer
 */
public record CalendarEventMapping(CalendarSyncAccountId accountId, AgendaEntryId entryId, String externalEventId, String externalVersion,
                                   Instant lastPushedAt, Instant lastPulledAt) {

    public CalendarEventMapping {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(entryId, "entryId");
        Objects.requireNonNull(externalEventId, "externalEventId");
    }

    public boolean isSameVersion(ExternalEvent event) {
        return event.version() != null && event.version().equals(externalVersion);
    }

    public CalendarEventMapping pulled(String version, Instant now) {
        return new CalendarEventMapping(accountId, entryId, externalEventId, version, lastPushedAt, now);
    }
}
