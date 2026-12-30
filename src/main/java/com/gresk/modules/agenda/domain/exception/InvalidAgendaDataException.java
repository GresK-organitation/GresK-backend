package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato de la agenda que no puede ser. */
public class InvalidAgendaDataException extends ValidationException {

    public InvalidAgendaDataException(String message) {
        super("INVALID_AGENDA_DATA", message);
    }
}
