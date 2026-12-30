package com.gresk.modules.email.domain.model.valueobject;

import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;

/** Por qué falló la última sincronización. */
public enum GmailSyncFailure {
    AUTHORIZATION_LOST,
    GMAIL_UNAVAILABLE,
    /** Se leyó el buzón, pero algún mensaje no se pudo guardar. Se vuelve a pedir en la siguiente. */
    MESSAGES_PENDING,
    UNEXPECTED;

    public static GmailSyncFailure of(RuntimeException error) {
        if (error instanceof GmailNotConnectedException) return AUTHORIZATION_LOST;
        return error instanceof GmailUnavailableException ? GMAIL_UNAVAILABLE : UNEXPECTED;
    }
}
