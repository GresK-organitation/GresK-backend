package com.gresk.modules.agenda.domain.exception;

import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Google o Microsoft no han respondido, o han respondido con un error. El mensaje nunca lleva lo que contestaron. */
public class CalendarProviderFailedException extends DomainException {

    public CalendarProviderFailedException(CalendarProvider provider, String reason) {
        super(ErrorCategory.EXTERNAL_SERVICE, "CALENDAR_PROVIDER_FAILED", "Ha fallado " + provider + ": " + reason);
    }
}
