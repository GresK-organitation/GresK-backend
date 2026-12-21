package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidAgendaEntryException extends BusinessRuleException {
    public InvalidAgendaEntryException(String message) {
        super("INVALID_AGENDA_ENTRY", message);
    }
}
