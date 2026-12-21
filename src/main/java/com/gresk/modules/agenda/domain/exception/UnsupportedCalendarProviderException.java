package com.gresk.modules.agenda.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class UnsupportedCalendarProviderException extends BusinessRuleException {
    public UnsupportedCalendarProviderException(String provider) {
        super("UNSUPPORTED_CALENDAR_PROVIDER", "Unsupported calendar provider: " + provider);
    }
}
