package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ForbiddenAgendaOperationException extends ForbiddenException {
    public ForbiddenAgendaOperationException(String message) {
        super("AGENDA_FORBIDDEN", message);
    }
}
