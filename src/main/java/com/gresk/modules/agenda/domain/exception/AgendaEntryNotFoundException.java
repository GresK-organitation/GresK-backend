package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** No existe o es de otra promotora. */
public class AgendaEntryNotFoundException extends NotFoundException {

    public AgendaEntryNotFoundException(UUID entryId) {
        super("AGENDA_ENTRY_NOT_FOUND", "No existe la entrada de agenda " + entryId);
    }
}
