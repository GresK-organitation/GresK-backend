package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La entrada no puede quedar así; el mensaje dice por qué. */
public class InvalidAgendaEntryException extends BusinessRuleException {

    public InvalidAgendaEntryException(String message) {
        super("INVALID_AGENDA_ENTRY", message);
    }
}
