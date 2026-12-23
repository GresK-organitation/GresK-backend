package com.gresk.modules.agenda.application.command;

import com.gresk.modules.agenda.domain.exception.OccurrenceDateRequiredException;
import com.gresk.modules.agenda.domain.model.valueobject.UpdateScope;

import java.time.Instant;
import java.util.UUID;

/** @param occurrence la repetición desde la que se borra; no hace falta con {@code ALL} */
public record DeleteAgendaEntryCommand(UUID entryId, UUID promoterId, UpdateScope scope, Instant occurrence) {

    public DeleteAgendaEntryCommand {
        if (scope != UpdateScope.ALL && occurrence == null) throw new OccurrenceDateRequiredException();
    }
}
