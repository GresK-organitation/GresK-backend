package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class CalendarAccountNotFoundException extends NotFoundException {
    public CalendarAccountNotFoundException(String id) {
        super("CALENDAR_ACCOUNT_NOT_FOUND", "Calendar sync account not found: " + id);
    }
}
