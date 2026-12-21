package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La promotora no tiene Gmail conectado (o su conexión no permite enviar). */
public class GmailNotConnectedException extends ConflictException {
    public GmailNotConnectedException(String message) {
        super("GMAIL_NOT_CONNECTED", message);
    }
}
