package com.gresk.modules.agenda.domain.exception;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.exception.ConflictException;

/** Ya hay una cuenta conectada de ese proveedor: hay que desconectarla antes. */
public class CalendarAccountAlreadyConnectedException extends ConflictException {

    public CalendarAccountAlreadyConnectedException(CalendarProvider provider) {
        super("CALENDAR_ACCOUNT_ALREADY_CONNECTED", "Ya hay una cuenta conectada de " + provider);
    }
}
