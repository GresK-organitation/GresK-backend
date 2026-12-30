package com.gresk.modules.agenda.domain.model.valueobject;

import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;

/** Por qué falló la última sincronización. */
public enum SyncFailure {
    AUTHORIZATION_LOST,
    PROVIDER_FAILED,
    UNEXPECTED;

    public static SyncFailure of(RuntimeException error) {
        if (error instanceof CalendarAuthorizationLostException) return AUTHORIZATION_LOST;
        return error instanceof CalendarProviderFailedException ? PROVIDER_FAILED : UNEXPECTED;
    }
}
