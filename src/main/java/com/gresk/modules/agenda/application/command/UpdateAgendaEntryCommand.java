package com.gresk.modules.agenda.application.command;

import com.gresk.modules.agenda.domain.exception.OccurrenceDateRequiredException;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.UpdateScope;

import java.time.Instant;
import java.util.UUID;

/** @param occurrence la repetición desde la que se cambia; no hace falta con {@code ALL} */
public record UpdateAgendaEntryCommand(UUID entryId, UUID promoterId, UpdateScope scope, Instant occurrence, EntryDetails details) {

    public UpdateAgendaEntryCommand {
        if (scope != UpdateScope.ALL && occurrence == null) throw new OccurrenceDateRequiredException();
    }
}
