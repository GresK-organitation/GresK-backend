package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class AgendaEntryNotFoundException extends NotFoundException {
    public AgendaEntryNotFoundException(String id) {
        super("AGENDA_ENTRY_NOT_FOUND", "Agenda entry not found: " + id);
    }
}
