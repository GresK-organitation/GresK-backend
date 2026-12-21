package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class CalendarAccountAlreadyConnectedException extends ConflictException {
    public CalendarAccountAlreadyConnectedException(String promoterId, String provider) {
        super("CALENDAR_ACCOUNT_ALREADY_CONNECTED", "Promoter " + promoterId + " already has a connected " + provider + " calendar account");
    }
}
