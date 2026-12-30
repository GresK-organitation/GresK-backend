package com.gresk.modules.agenda.domain.exception;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.shared.domain.exception.BusinessRuleException;

/** La cuenta está desconectada o ha perdido el permiso. */
public class CalendarSyncNotConnectedException extends BusinessRuleException {

    public CalendarSyncNotConnectedException(CalendarSyncAccountId accountId) {
        super("CALENDAR_SYNC_NOT_CONNECTED", "La cuenta de calendario " + accountId + " no está conectada");
    }
}
