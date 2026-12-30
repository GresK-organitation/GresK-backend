package com.gresk.modules.agenda.domain.exception;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.shared.domain.exception.ConflictException;

/** Otra sincronización de la misma cuenta todavía no ha terminado. */
public class CalendarSyncInProgressException extends ConflictException {

    public CalendarSyncInProgressException(CalendarSyncAccountId accountId) {
        super("CALENDAR_SYNC_IN_PROGRESS", "La cuenta de calendario " + accountId + " ya se está sincronizando");
    }
}
