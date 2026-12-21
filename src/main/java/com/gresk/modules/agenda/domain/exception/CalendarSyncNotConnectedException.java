package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class CalendarSyncNotConnectedException extends BusinessRuleException {
    public CalendarSyncNotConnectedException(String id) {
        super("CALENDAR_SYNC_NOT_CONNECTED", "Calendar sync account is not connected: " + id);
    }
}
