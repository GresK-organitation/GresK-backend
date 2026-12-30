package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** No existe o es de otra promotora. */
public class CalendarAccountNotFoundException extends NotFoundException {

    public CalendarAccountNotFoundException(UUID accountId) {
        super("CALENDAR_ACCOUNT_NOT_FOUND", "No existe la cuenta de calendario " + accountId);
    }
}
