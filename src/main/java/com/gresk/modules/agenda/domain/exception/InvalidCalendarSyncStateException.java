package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidCalendarSyncStateException extends BusinessRuleException {
    public InvalidCalendarSyncStateException(String message) {
        super("INVALID_CALENDAR_SYNC_STATE", message);
    }
}
